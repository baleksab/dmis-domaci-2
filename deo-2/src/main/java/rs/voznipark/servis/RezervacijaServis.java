package rs.voznipark.servis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.voznipark.dto.RezervacijaDto;
import rs.voznipark.dto.RezervacijaZahtev;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VracanjeZahtev;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NeispravanZahtevException;
import rs.voznipark.izuzeci.NijePronadjenoException;
import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.Servis;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.repozitorijum.RezervacijaRepozitorijum;
import rs.voznipark.repozitorijum.ServisRepozitorijum;
import rs.voznipark.repozitorijum.Specifikacije;
import rs.voznipark.repozitorijum.VoziloRepozitorijum;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

@Service
@Transactional(readOnly = true)
public class RezervacijaServis {

    private final VoziloRepozitorijum voziloRepozitorijum;
    private final RezervacijaRepozitorijum rezervacijaRepozitorijum;
    private final ServisRepozitorijum servisRepozitorijum;
    private final Zakljucavanje zakljucavanje;

    public RezervacijaServis(final VoziloRepozitorijum voziloRepozitorijum,
                             final RezervacijaRepozitorijum rezervacijaRepozitorijum,
                             final ServisRepozitorijum servisRepozitorijum,
                             @Value("${app.zakljucavanje}") final Zakljucavanje zakljucavanje) {
        this.voziloRepozitorijum = voziloRepozitorijum;
        this.rezervacijaRepozitorijum = rezervacijaRepozitorijum;
        this.servisRepozitorijum = servisRepozitorijum;
        this.zakljucavanje = zakljucavanje;
    }

    public StranaDto<RezervacijaDto> lista(final StatusRezervacije status, final Long voziloId,
                                           final int strana, final int velicina) {
        final var rezultat = rezervacijaRepozitorijum.findAll(Specifikacije.rezervacije(status, voziloId),
                PageRequest.of(strana, velicina, Sort.by("id")));
        return StranaDto.od(rezultat.map(RezervacijaDto::od));
    }

    public RezervacijaDto nadji(final long id) {
        return RezervacijaDto.od(ucitaj(id));
    }

    @Transactional
    public RezervacijaDto rezervisi(final RezervacijaZahtev zahtev) {
        proveriTermin(zahtev);
        final var vozilo = (zakljucavanje == Zakljucavanje.PESIMISTICKO
                ? voziloRepozitorijum.nadjiZaIzmenu(zahtev.voziloId())
                : voziloRepozitorijum.nadjiSaPovecanjemVerzije(zahtev.voziloId()))
                .orElseThrow(() -> new NijePronadjenoException("Vozilo " + zahtev.voziloId() + " ne postoji"));
        if (vozilo.getStatus() != StatusVozila.DOSTUPNO) {
            throw new KonfliktException("Vozilo " + vozilo.getId() + " nije dostupno, status je " + vozilo.getStatus());
        }
        if (rezervacijaRepozitorijum.countByKorisnikAndStatus(zahtev.korisnik(), StatusRezervacije.AKTIVNA)
                >= Pravila.NAJVISE_AKTIVNIH_REZERVACIJA) {
            throw new KonfliktException("Korisnik " + zahtev.korisnik() + " vec ima "
                    + Pravila.NAJVISE_AKTIVNIH_REZERVACIJA + " aktivne rezervacije");
        }
        if (rezervacijaRepozitorijum.postojiPreklapanje(vozilo.getId(), zahtev.datumOd(), zahtev.datumDo())) {
            throw new KonfliktException("Vozilo " + vozilo.getId() + " je vec rezervisano u terminu "
                    + zahtev.datumOd() + " - " + zahtev.datumDo());
        }
        final var dana = ChronoUnit.DAYS.between(zahtev.datumOd(), zahtev.datumDo());
        final var cena = vozilo.getDnevnaCena().multiply(BigDecimal.valueOf(dana));
        final var rezervacija = new Rezervacija(vozilo, zahtev.korisnik(), zahtev.datumOd(), zahtev.datumDo(), cena);
        return RezervacijaDto.od(rezervacijaRepozitorijum.save(rezervacija));
    }

    @Transactional
    public RezervacijaDto otkazi(final long id) {
        final var rezervacija = ucitajAktivnu(id);
        rezervacija.setStatus(StatusRezervacije.OTKAZANA);
        return RezervacijaDto.od(rezervacija);
    }

    @Transactional
    public VoziloDto vrati(final long id, final VracanjeZahtev zahtev) {
        final var rezervacija = ucitajAktivnu(id);
        final var vozilo = rezervacija.getVozilo();
        if (zahtev.kilometraza() < vozilo.getKilometraza()) {
            throw new NeispravanZahtevException("Kilometraza ne moze biti manja od trenutne (" + vozilo.getKilometraza() + ")");
        }
        rezervacija.setStatus(StatusRezervacije.ZAVRSENA);
        vozilo.setKilometraza(zahtev.kilometraza());
        final var predjeno = zahtev.kilometraza() - vozilo.getKilometrazaPoslednjegServisa();
        if (predjeno >= Pravila.PRAG_ZA_SERVIS_KM) {
            vozilo.setStatus(StatusVozila.NA_SERVISU);
            servisRepozitorijum.save(new Servis(vozilo, zahtev.kilometraza(), "Automatski servis posle " + predjeno + " km"));
        }
        return VoziloDto.od(vozilo);
    }

    private Rezervacija ucitaj(final long id) {
        return rezervacijaRepozitorijum.nadjiSaVozilom(id)
                .orElseThrow(() -> new NijePronadjenoException("Rezervacija " + id + " ne postoji"));
    }

    private Rezervacija ucitajAktivnu(final long id) {
        final var rezervacija = ucitaj(id);
        if (rezervacija.getStatus() != StatusRezervacije.AKTIVNA) {
            throw new KonfliktException("Rezervacija " + id + " nije aktivna, status je " + rezervacija.getStatus());
        }
        return rezervacija;
    }

    private static void proveriTermin(final RezervacijaZahtev zahtev) {
        if (!zahtev.datumOd().isBefore(zahtev.datumDo())) {
            throw new NeispravanZahtevException("Datum do mora biti posle datuma od");
        }
        if (ChronoUnit.DAYS.between(zahtev.datumOd(), zahtev.datumDo()) > Pravila.NAJDUZI_TERMIN_DANA) {
            throw new NeispravanZahtevException("Termin moze trajati najvise " + Pravila.NAJDUZI_TERMIN_DANA + " dana");
        }
    }
}

package rs.voznipark.servis;

import rs.voznipark.baza.Transakcija;
import rs.voznipark.dao.RezervacijaDao;
import rs.voznipark.dao.ServisDao;
import rs.voznipark.dao.VoziloDao;
import rs.voznipark.dto.RezervacijaDto;
import rs.voznipark.dto.RezervacijaZahtev;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VracanjeZahtev;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NeispravanZahtevException;
import rs.voznipark.izuzeci.NijePronadjenoException;
import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.model.StatusVozila;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public final class RezervacijaServis {

    private final Transakcija transakcija;
    private final VoziloDao voziloDao;
    private final RezervacijaDao rezervacijaDao;
    private final ServisDao servisDao;
    private final Zakljucavanje zakljucavanje;

    public RezervacijaServis(final Transakcija transakcija, final VoziloDao voziloDao,
                             final RezervacijaDao rezervacijaDao, final ServisDao servisDao,
                             final Zakljucavanje zakljucavanje) {
        this.transakcija = transakcija;
        this.voziloDao = voziloDao;
        this.rezervacijaDao = rezervacijaDao;
        this.servisDao = servisDao;
        this.zakljucavanje = zakljucavanje;
    }

    public StranaDto<RezervacijaDto> lista(final StatusRezervacije status, final Long voziloId,
                                           final int strana, final int velicina) {
        Provera.stranica(strana, velicina);
        return transakcija.citaj(konekcija -> {
            final var rezervacije = rezervacijaDao.lista(konekcija, status, voziloId, strana, velicina).stream()
                    .map(RezervacijaDto::od)
                    .toList();
            final var ukupno = rezervacijaDao.broj(konekcija, status, voziloId);
            return StranaDto.od(rezervacije, strana, velicina, ukupno);
        });
    }

    public RezervacijaDto nadji(final long id) {
        return transakcija.citaj(konekcija -> RezervacijaDto.od(ucitaj(konekcija, id)));
    }

    public RezervacijaDto rezervisi(final RezervacijaZahtev zahtev) {
        proveri(zahtev);
        return transakcija.izvrsi(konekcija -> {
            final var vozilo = (zakljucavanje == Zakljucavanje.PESIMISTICKO
                    ? voziloDao.nadjiZaIzmenu(konekcija, zahtev.voziloId())
                    : voziloDao.nadji(konekcija, zahtev.voziloId()))
                    .orElseThrow(() -> new NijePronadjenoException("Vozilo " + zahtev.voziloId() + " ne postoji"));
            if (vozilo.status() != StatusVozila.DOSTUPNO) {
                throw new KonfliktException("Vozilo " + vozilo.id() + " nije dostupno, status je " + vozilo.status());
            }
            if (rezervacijaDao.brojAktivnih(konekcija, zahtev.korisnik()) >= Pravila.NAJVISE_AKTIVNIH_REZERVACIJA) {
                throw new KonfliktException("Korisnik " + zahtev.korisnik() + " vec ima "
                        + Pravila.NAJVISE_AKTIVNIH_REZERVACIJA + " aktivne rezervacije");
            }
            if (rezervacijaDao.postojiPreklapanje(konekcija, vozilo.id(), zahtev.datumOd(), zahtev.datumDo())) {
                throw new KonfliktException("Vozilo " + vozilo.id() + " je vec rezervisano u terminu "
                        + zahtev.datumOd() + " - " + zahtev.datumDo());
            }
            if (zakljucavanje == Zakljucavanje.OPTIMISTICKO
                    && !voziloDao.povecajVerziju(konekcija, vozilo.id(), vozilo.version())) {
                throw new KonfliktException("Vozilo " + vozilo.id() + " je u medjuvremenu izmenjeno, pokusajte ponovo");
            }
            final var dana = ChronoUnit.DAYS.between(zahtev.datumOd(), zahtev.datumDo());
            final var cena = vozilo.dnevnaCena().multiply(BigDecimal.valueOf(dana));
            final var nova = new Rezervacija(null, vozilo.id(), vozilo.registracija(), zahtev.korisnik(),
                    zahtev.datumOd(), zahtev.datumDo(), StatusRezervacije.AKTIVNA, cena, LocalDateTime.now());
            final var id = rezervacijaDao.dodaj(konekcija, nova);
            return RezervacijaDto.od(ucitaj(konekcija, id));
        });
    }

    public RezervacijaDto otkazi(final long id) {
        return transakcija.izvrsi(konekcija -> {
            final var rezervacija = ucitajAktivnu(konekcija, id);
            rezervacijaDao.promeniStatus(konekcija, rezervacija.id(), StatusRezervacije.OTKAZANA);
            return RezervacijaDto.od(ucitaj(konekcija, id));
        });
    }

    public VoziloDto vrati(final long id, final VracanjeZahtev zahtev) {
        Provera.obavezno(zahtev, "telo zahteva");
        Provera.obavezno(zahtev.kilometraza(), "kilometraza");
        return transakcija.izvrsi(konekcija -> {
            final var rezervacija = ucitajAktivnu(konekcija, id);
            final var vozilo = voziloDao.nadji(konekcija, rezervacija.voziloId()).orElseThrow();
            if (zahtev.kilometraza() < vozilo.kilometraza()) {
                throw new NeispravanZahtevException("Kilometraza ne moze biti manja od trenutne (" + vozilo.kilometraza() + ")");
            }
            rezervacijaDao.promeniStatus(konekcija, id, StatusRezervacije.ZAVRSENA);
            final var predjeno = zahtev.kilometraza() - vozilo.kilometrazaPoslednjegServisa();
            if (predjeno >= Pravila.PRAG_ZA_SERVIS_KM) {
                voziloDao.upisiKilometrazu(konekcija, vozilo.id(), zahtev.kilometraza(), StatusVozila.NA_SERVISU);
                servisDao.dodaj(konekcija, vozilo.id(), zahtev.kilometraza(),
                        "Automatski servis posle " + predjeno + " km");
            } else {
                voziloDao.upisiKilometrazu(konekcija, vozilo.id(), zahtev.kilometraza(), vozilo.status());
            }
            return VoziloDto.od(voziloDao.nadji(konekcija, vozilo.id()).orElseThrow());
        });
    }

    private Rezervacija ucitaj(final Connection konekcija, final long id) throws SQLException {
        return rezervacijaDao.nadji(konekcija, id)
                .orElseThrow(() -> new NijePronadjenoException("Rezervacija " + id + " ne postoji"));
    }

    private Rezervacija ucitajAktivnu(final Connection konekcija, final long id) throws SQLException {
        final var rezervacija = ucitaj(konekcija, id);
        if (rezervacija.status() != StatusRezervacije.AKTIVNA) {
            throw new KonfliktException("Rezervacija " + id + " nije aktivna, status je " + rezervacija.status());
        }
        return rezervacija;
    }

    private static void proveri(final RezervacijaZahtev zahtev) {
        Provera.obavezno(zahtev, "telo zahteva");
        Provera.obavezno(zahtev.voziloId(), "voziloId");
        Provera.obavezno(zahtev.korisnik(), "korisnik");
        Provera.obavezno(zahtev.datumOd(), "datumOd");
        Provera.obavezno(zahtev.datumDo(), "datumDo");
        Provera.uslov(zahtev.korisnik().length() <= 50, "Korisnik moze imati najvise 50 karaktera");
        Provera.uslov(!zahtev.datumOd().isBefore(LocalDate.now()), "Rezervacija ne moze pocinjati u proslosti");
        Provera.uslov(zahtev.datumOd().isBefore(zahtev.datumDo()), "Datum do mora biti posle datuma od");
        Provera.uslov(ChronoUnit.DAYS.between(zahtev.datumOd(), zahtev.datumDo()) <= Pravila.NAJDUZI_TERMIN_DANA,
                "Termin moze trajati najvise " + Pravila.NAJDUZI_TERMIN_DANA + " dana");
    }
}

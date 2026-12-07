package rs.voznipark.servis;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.voznipark.dto.ServisDto;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VoziloZahtev;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NeispravanZahtevException;
import rs.voznipark.izuzeci.NijePronadjenoException;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.model.Vozilo;
import rs.voznipark.repozitorijum.RezervacijaRepozitorijum;
import rs.voznipark.repozitorijum.ServisRepozitorijum;
import rs.voznipark.repozitorijum.Specifikacije;
import rs.voznipark.repozitorijum.VoziloRepozitorijum;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class VoziloServis {

    private final VoziloRepozitorijum voziloRepozitorijum;
    private final RezervacijaRepozitorijum rezervacijaRepozitorijum;
    private final ServisRepozitorijum servisRepozitorijum;

    public VoziloServis(final VoziloRepozitorijum voziloRepozitorijum,
                        final RezervacijaRepozitorijum rezervacijaRepozitorijum,
                        final ServisRepozitorijum servisRepozitorijum) {
        this.voziloRepozitorijum = voziloRepozitorijum;
        this.rezervacijaRepozitorijum = rezervacijaRepozitorijum;
        this.servisRepozitorijum = servisRepozitorijum;
    }

    public StranaDto<VoziloDto> lista(final StatusVozila status, final Kategorija kategorija,
                                      final int strana, final int velicina) {
        final var rezultat = voziloRepozitorijum.findAll(Specifikacije.vozila(status, kategorija),
                PageRequest.of(strana, velicina, Sort.by("id")));
        return StranaDto.od(rezultat.map(VoziloDto::od));
    }

    public VoziloDto nadji(final long id) {
        return VoziloDto.od(ucitaj(id));
    }

    @Transactional
    public VoziloDto dodaj(final VoziloZahtev zahtev) {
        if (zahtev.kilometraza() == null) {
            throw new NeispravanZahtevException("Polje 'kilometraza' je obavezno");
        }
        proveriGodinu(zahtev);
        if (voziloRepozitorijum.count() >= Pravila.KAPACITET_VOZNOG_PARKA) {
            throw new KonfliktException("Vozni park je popunjen, najvise " + Pravila.KAPACITET_VOZNOG_PARKA + " vozila");
        }
        proveriRegistraciju(zahtev.registracija(), 0L);
        final var vozilo = new Vozilo();
        popuni(vozilo, zahtev);
        vozilo.setStatus(zahtev.status() == null ? StatusVozila.DOSTUPNO : zahtev.status());
        vozilo.setKilometraza(zahtev.kilometraza());
        vozilo.setKilometrazaPoslednjegServisa(zahtev.kilometraza());
        return VoziloDto.od(voziloRepozitorijum.save(vozilo));
    }

    @Transactional
    public VoziloDto izmeni(final long id, final VoziloZahtev zahtev) {
        proveriGodinu(zahtev);
        final var vozilo = ucitaj(id);
        proveriRegistraciju(zahtev.registracija(), id);
        popuni(vozilo, zahtev);
        if (zahtev.status() != null) {
            vozilo.setStatus(zahtev.status());
        }
        return VoziloDto.od(vozilo);
    }

    @Transactional
    public void obrisi(final long id) {
        final var vozilo = ucitaj(id);
        if (rezervacijaRepozitorijum.existsByVoziloId(id)) {
            throw new KonfliktException("Vozilo " + id + " ima rezervacije i ne moze se obrisati");
        }
        voziloRepozitorijum.delete(vozilo);
    }

    public List<ServisDto> servisi(final long id) {
        ucitaj(id);
        return servisRepozitorijum.findByVoziloIdOrderById(id).stream().map(ServisDto::od).toList();
    }

    @Transactional
    public VoziloDto zavrsiServis(final long id) {
        final var vozilo = ucitaj(id);
        if (vozilo.getStatus() != StatusVozila.NA_SERVISU) {
            throw new KonfliktException("Vozilo " + id + " nije na servisu");
        }
        servisRepozitorijum.findByVoziloIdAndDatumZavrsetkaIsNull(id)
                .forEach(servis -> servis.setDatumZavrsetka(LocalDate.now()));
        vozilo.setStatus(StatusVozila.DOSTUPNO);
        vozilo.setKilometrazaPoslednjegServisa(vozilo.getKilometraza());
        return VoziloDto.od(vozilo);
    }

    private Vozilo ucitaj(final long id) {
        return voziloRepozitorijum.findById(id)
                .orElseThrow(() -> new NijePronadjenoException("Vozilo " + id + " ne postoji"));
    }

    private void proveriRegistraciju(final String registracija, final long id) {
        if (voziloRepozitorijum.existsByRegistracijaAndIdNot(registracija, id)) {
            throw new KonfliktException("Vozilo sa registracijom " + registracija + " vec postoji");
        }
    }

    private static void proveriGodinu(final VoziloZahtev zahtev) {
        if (zahtev.godinaProizvodnje() > Year.now().getValue() + 1) {
            throw new NeispravanZahtevException("Godina proizvodnje nije ispravna");
        }
    }

    private static void popuni(final Vozilo vozilo, final VoziloZahtev zahtev) {
        vozilo.setRegistracija(zahtev.registracija());
        vozilo.setMarka(zahtev.marka());
        vozilo.setModel(zahtev.model());
        vozilo.setKategorija(zahtev.kategorija());
        vozilo.setGodinaProizvodnje(zahtev.godinaProizvodnje());
        vozilo.setDnevnaCena(zahtev.dnevnaCena());
    }
}

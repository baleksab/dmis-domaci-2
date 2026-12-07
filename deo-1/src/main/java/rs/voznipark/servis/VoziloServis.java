package rs.voznipark.servis;

import rs.voznipark.baza.Transakcija;
import rs.voznipark.dao.ServisDao;
import rs.voznipark.dao.VoziloDao;
import rs.voznipark.dto.ServisDto;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VoziloZahtev;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NijePronadjenoException;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.model.Vozilo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;

public final class VoziloServis {

    private final Transakcija transakcija;
    private final VoziloDao voziloDao;
    private final ServisDao servisDao;

    public VoziloServis(final Transakcija transakcija, final VoziloDao voziloDao, final ServisDao servisDao) {
        this.transakcija = transakcija;
        this.voziloDao = voziloDao;
        this.servisDao = servisDao;
    }

    public StranaDto<VoziloDto> lista(final StatusVozila status, final Kategorija kategorija,
                                      final int strana, final int velicina) {
        Provera.stranica(strana, velicina);
        return transakcija.citaj(konekcija -> {
            final var vozila = voziloDao.lista(konekcija, status, kategorija, strana, velicina).stream()
                    .map(VoziloDto::od)
                    .toList();
            final var ukupno = voziloDao.broj(konekcija, status, kategorija);
            return StranaDto.od(vozila, strana, velicina, ukupno);
        });
    }

    public VoziloDto nadji(final long id) {
        return transakcija.citaj(konekcija -> VoziloDto.od(ucitaj(konekcija, id)));
    }

    public VoziloDto dodaj(final VoziloZahtev zahtev) {
        proveri(zahtev);
        Provera.obavezno(zahtev.kilometraza(), "kilometraza");
        Provera.uslov(zahtev.kilometraza() >= 0, "Kilometraza ne sme biti negativna");
        return transakcija.izvrsi(konekcija -> {
            if (voziloDao.broj(konekcija, null, null) >= Pravila.KAPACITET_VOZNOG_PARKA) {
                throw new KonfliktException("Vozni park je popunjen, najvise " + Pravila.KAPACITET_VOZNOG_PARKA + " vozila");
            }
            proveriRegistraciju(konekcija, zahtev.registracija(), 0);
            final var status = zahtev.status() == null ? StatusVozila.DOSTUPNO : zahtev.status();
            final var novo = new Vozilo(null, zahtev.registracija(), zahtev.marka(), zahtev.model(),
                    zahtev.kategorija(), status, zahtev.godinaProizvodnje(), zahtev.kilometraza(),
                    zahtev.kilometraza(), zahtev.dnevnaCena(), 0);
            final var id = voziloDao.dodaj(konekcija, novo);
            return VoziloDto.od(ucitaj(konekcija, id));
        });
    }

    public VoziloDto izmeni(final long id, final VoziloZahtev zahtev) {
        proveri(zahtev);
        return transakcija.izvrsi(konekcija -> {
            final var postojece = ucitaj(konekcija, id);
            proveriRegistraciju(konekcija, zahtev.registracija(), id);
            final var status = zahtev.status() == null ? postojece.status() : zahtev.status();
            final var izmenjeno = new Vozilo(id, zahtev.registracija(), zahtev.marka(), zahtev.model(),
                    zahtev.kategorija(), status, zahtev.godinaProizvodnje(), postojece.kilometraza(),
                    postojece.kilometrazaPoslednjegServisa(), zahtev.dnevnaCena(), postojece.version());
            voziloDao.izmeni(konekcija, izmenjeno);
            return VoziloDto.od(ucitaj(konekcija, id));
        });
    }

    public void obrisi(final long id) {
        transakcija.izvrsi(konekcija -> {
            ucitaj(konekcija, id);
            if (voziloDao.imaRezervacije(konekcija, id)) {
                throw new KonfliktException("Vozilo " + id + " ima rezervacije i ne moze se obrisati");
            }
            voziloDao.obrisi(konekcija, id);
            return null;
        });
    }

    public List<ServisDto> servisi(final long id) {
        return transakcija.citaj(konekcija -> {
            ucitaj(konekcija, id);
            return servisDao.lista(konekcija, id).stream().map(ServisDto::od).toList();
        });
    }

    public VoziloDto zavrsiServis(final long id) {
        return transakcija.izvrsi(konekcija -> {
            final var vozilo = ucitaj(konekcija, id);
            if (vozilo.status() != StatusVozila.NA_SERVISU) {
                throw new KonfliktException("Vozilo " + id + " nije na servisu");
            }
            servisDao.zavrsi(konekcija, id);
            voziloDao.zavrsiServis(konekcija, id);
            return VoziloDto.od(ucitaj(konekcija, id));
        });
    }

    private Vozilo ucitaj(final Connection konekcija, final long id) throws SQLException {
        return voziloDao.nadji(konekcija, id)
                .orElseThrow(() -> new NijePronadjenoException("Vozilo " + id + " ne postoji"));
    }

    private void proveriRegistraciju(final Connection konekcija, final String registracija, final long id)
            throws SQLException {
        if (voziloDao.postojiRegistracija(konekcija, registracija, id)) {
            throw new KonfliktException("Vozilo sa registracijom " + registracija + " vec postoji");
        }
    }

    private static void proveri(final VoziloZahtev zahtev) {
        Provera.obavezno(zahtev, "telo zahteva");
        Provera.obavezno(zahtev.registracija(), "registracija");
        Provera.obavezno(zahtev.marka(), "marka");
        Provera.obavezno(zahtev.model(), "model");
        Provera.obavezno(zahtev.kategorija(), "kategorija");
        Provera.obavezno(zahtev.godinaProizvodnje(), "godinaProizvodnje");
        Provera.obavezno(zahtev.dnevnaCena(), "dnevnaCena");
        Provera.uslov(zahtev.registracija().length() <= 20, "Registracija moze imati najvise 20 karaktera");
        Provera.uslov(zahtev.godinaProizvodnje() >= 1990 && zahtev.godinaProizvodnje() <= Year.now().getValue() + 1,
                "Godina proizvodnje nije ispravna");
        Provera.uslov(zahtev.dnevnaCena().compareTo(BigDecimal.ZERO) > 0, "Dnevna cena mora biti pozitivna");
    }
}

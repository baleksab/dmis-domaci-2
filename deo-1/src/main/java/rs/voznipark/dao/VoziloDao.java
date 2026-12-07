package rs.voznipark.dao;

import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.model.Vozilo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class VoziloDao {

    private static final String KOLONE = "id, registracija, marka, model, kategorija, status, godina_proizvodnje, "
            + "kilometraza, kilometraza_poslednjeg_servisa, dnevna_cena, version";

    public Optional<Vozilo> nadji(final Connection konekcija, final long id) throws SQLException {
        return nadji(konekcija, "SELECT " + KOLONE + " FROM vozilo WHERE id = ?", id);
    }

    public Optional<Vozilo> nadjiZaIzmenu(final Connection konekcija, final long id) throws SQLException {
        return nadji(konekcija, "SELECT " + KOLONE + " FROM vozilo WHERE id = ? FOR UPDATE", id);
    }

    public boolean povecajVerziju(final Connection konekcija, final long id, final long version) throws SQLException {
        try (final var upit = konekcija.prepareStatement(
                "UPDATE vozilo SET version = version + 1 WHERE id = ? AND version = ?")) {
            upit.setLong(1, id);
            upit.setLong(2, version);
            return upit.executeUpdate() == 1;
        }
    }

    private Optional<Vozilo> nadji(final Connection konekcija, final String sql, final long id) throws SQLException {
        try (final var upit = konekcija.prepareStatement(sql)) {
            upit.setLong(1, id);
            try (final var rezultat = upit.executeQuery()) {
                return rezultat.next() ? Optional.of(mapiraj(rezultat)) : Optional.empty();
            }
        }
    }

    public List<Vozilo> lista(final Connection konekcija, final StatusVozila status, final Kategorija kategorija,
                              final int strana, final int velicina) throws SQLException {
        final var filter = filter(status, kategorija);
        final var sql ="SELECT " + KOLONE + " FROM vozilo" + filter.where() + " ORDER BY id LIMIT ? OFFSET ?";
        try (final var upit = konekcija.prepareStatement(sql)) {
            final var sledeci = filter.postavi(upit);
            upit.setInt(sledeci, velicina);
            upit.setLong(sledeci + 1, (long) strana * velicina);
            try (final var rezultat = upit.executeQuery()) {
                final var vozila = new ArrayList<Vozilo>();
                while (rezultat.next()) {
                    vozila.add(mapiraj(rezultat));
                }
                return vozila;
            }
        }
    }

    public long broj(final Connection konekcija, final StatusVozila status, final Kategorija kategorija)
            throws SQLException {
        final var filter = filter(status, kategorija);
        try (final var upit = konekcija.prepareStatement("SELECT COUNT(*) FROM vozilo" + filter.where())) {
            filter.postavi(upit);
            try (final var rezultat = upit.executeQuery()) {
                rezultat.next();
                return rezultat.getLong(1);
            }
        }
    }

    public boolean postojiRegistracija(final Connection konekcija, final String registracija, final long izuzevId)
            throws SQLException {
        try (final var upit = konekcija.prepareStatement(
                "SELECT 1 FROM vozilo WHERE registracija = ? AND id <> ?")) {
            upit.setString(1, registracija);
            upit.setLong(2, izuzevId);
            try (final var rezultat = upit.executeQuery()) {
                return rezultat.next();
            }
        }
    }

    public boolean imaRezervacije(final Connection konekcija, final long id) throws SQLException {
        try (final var upit = konekcija.prepareStatement("SELECT 1 FROM rezervacija WHERE vozilo_id = ? LIMIT 1")) {
            upit.setLong(1, id);
            try (final var rezultat = upit.executeQuery()) {
                return rezultat.next();
            }
        }
    }

    public long dodaj(final Connection konekcija, final Vozilo vozilo) throws SQLException {
        final var sql = "INSERT INTO vozilo (registracija, marka, model, kategorija, status, godina_proizvodnje, "
                + "kilometraza, kilometraza_poslednjeg_servisa, dnevna_cena) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (final var upit = konekcija.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            upit.setString(1, vozilo.registracija());
            upit.setString(2, vozilo.marka());
            upit.setString(3, vozilo.model());
            upit.setString(4, vozilo.kategorija().name());
            upit.setString(5, vozilo.status().name());
            upit.setInt(6, vozilo.godinaProizvodnje());
            upit.setInt(7, vozilo.kilometraza());
            upit.setInt(8, vozilo.kilometrazaPoslednjegServisa());
            upit.setBigDecimal(9, vozilo.dnevnaCena());
            upit.executeUpdate();
            try (final var kljucevi = upit.getGeneratedKeys()) {
                kljucevi.next();
                return kljucevi.getLong(1);
            }
        }
    }

    public void izmeni(final Connection konekcija, final Vozilo vozilo) throws SQLException {
        final var sql = "UPDATE vozilo SET registracija = ?, marka = ?, model = ?, kategorija = ?, status = ?, "
                + "godina_proizvodnje = ?, dnevna_cena = ?, version = version + 1 WHERE id = ?";
        try (final var upit = konekcija.prepareStatement(sql)) {
            upit.setString(1, vozilo.registracija());
            upit.setString(2, vozilo.marka());
            upit.setString(3, vozilo.model());
            upit.setString(4, vozilo.kategorija().name());
            upit.setString(5, vozilo.status().name());
            upit.setInt(6, vozilo.godinaProizvodnje());
            upit.setBigDecimal(7, vozilo.dnevnaCena());
            upit.setLong(8, vozilo.id());
            upit.executeUpdate();
        }
    }

    public void upisiKilometrazu(final Connection konekcija, final long id, final int kilometraza,
                                 final StatusVozila status) throws SQLException {
        try (final var upit = konekcija.prepareStatement(
                "UPDATE vozilo SET kilometraza = ?, status = ?, version = version + 1 WHERE id = ?")) {
            upit.setInt(1, kilometraza);
            upit.setString(2, status.name());
            upit.setLong(3, id);
            upit.executeUpdate();
        }
    }

    public void zavrsiServis(final Connection konekcija, final long id) throws SQLException {
        try (final var upit = konekcija.prepareStatement("UPDATE vozilo SET status = ?, "
                + "kilometraza_poslednjeg_servisa = kilometraza, version = version + 1 WHERE id = ?")) {
            upit.setString(1, StatusVozila.DOSTUPNO.name());
            upit.setLong(2, id);
            upit.executeUpdate();
        }
    }

    public void obrisi(final Connection konekcija, final long id) throws SQLException {
        try (final var upit = konekcija.prepareStatement("DELETE FROM vozilo WHERE id = ?")) {
            upit.setLong(1, id);
            upit.executeUpdate();
        }
    }

    private static Vozilo mapiraj(final ResultSet rezultat) throws SQLException {
        return new Vozilo(
                rezultat.getLong("id"),
                rezultat.getString("registracija"),
                rezultat.getString("marka"),
                rezultat.getString("model"),
                Kategorija.valueOf(rezultat.getString("kategorija")),
                StatusVozila.valueOf(rezultat.getString("status")),
                rezultat.getInt("godina_proizvodnje"),
                rezultat.getInt("kilometraza"),
                rezultat.getInt("kilometraza_poslednjeg_servisa"),
                rezultat.getBigDecimal("dnevna_cena"),
                rezultat.getLong("version"));
    }

    private static Filter filter(final StatusVozila status, final Kategorija kategorija) {
        return new Filter()
                .dodaj("status = ?", status)
                .dodaj("kategorija = ?", kategorija);
    }
}

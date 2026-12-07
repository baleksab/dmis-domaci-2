package rs.voznipark.dao;

import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.StatusRezervacije;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class RezervacijaDao {

    private static final String UPIT = "SELECT r.id, r.vozilo_id, v.registracija, r.korisnik, r.datum_od, r.datum_do, "
            + "r.status, r.ukupna_cena, r.kreirana FROM rezervacija r JOIN vozilo v ON v.id = r.vozilo_id";

    public Optional<Rezervacija> nadji(final Connection konekcija, final long id) throws SQLException {
        try (final var upit = konekcija.prepareStatement(UPIT + " WHERE r.id = ?")) {
            upit.setLong(1, id);
            try (final var rezultat = upit.executeQuery()) {
                return rezultat.next() ? Optional.of(mapiraj(rezultat)) : Optional.empty();
            }
        }
    }

    public List<Rezervacija> lista(final Connection konekcija, final StatusRezervacije status, final Long voziloId,
                                   final int strana, final int velicina) throws SQLException {
        final var filter = filter(status, voziloId);
        try (final var upit = konekcija.prepareStatement(UPIT + filter.where() + " ORDER BY r.id LIMIT ? OFFSET ?")) {
            final var sledeci = filter.postavi(upit);
            upit.setInt(sledeci, velicina);
            upit.setLong(sledeci + 1, (long) strana * velicina);
            try (final var rezultat = upit.executeQuery()) {
                final var rezervacije = new ArrayList<Rezervacija>();
                while (rezultat.next()) {
                    rezervacije.add(mapiraj(rezultat));
                }
                return rezervacije;
            }
        }
    }

    public long broj(final Connection konekcija, final StatusRezervacije status, final Long voziloId)
            throws SQLException {
        final var filter = filter(status, voziloId);
        try (final var upit = konekcija.prepareStatement("SELECT COUNT(*) FROM rezervacija r" + filter.where())) {
            filter.postavi(upit);
            try (final var rezultat = upit.executeQuery()) {
                rezultat.next();
                return rezultat.getLong(1);
            }
        }
    }

    public boolean postojiPreklapanje(final Connection konekcija, final long voziloId, final LocalDate datumOd,
                                      final LocalDate datumDo) throws SQLException {
        final var sql = "SELECT 1 FROM rezervacija WHERE vozilo_id = ? AND status = ? AND datum_od < ? AND ? < datum_do";
        try (final var upit = konekcija.prepareStatement(sql)) {
            upit.setLong(1, voziloId);
            upit.setString(2, StatusRezervacije.AKTIVNA.name());
            upit.setObject(3, datumDo);
            upit.setObject(4, datumOd);
            try (final var rezultat = upit.executeQuery()) {
                return rezultat.next();
            }
        }
    }

    public long brojAktivnih(final Connection konekcija, final String korisnik) throws SQLException {
        try (final var upit = konekcija.prepareStatement(
                "SELECT COUNT(*) FROM rezervacija WHERE korisnik = ? AND status = ?")) {
            upit.setString(1, korisnik);
            upit.setString(2, StatusRezervacije.AKTIVNA.name());
            try (final var rezultat = upit.executeQuery()) {
                rezultat.next();
                return rezultat.getLong(1);
            }
        }
    }

    public long dodaj(final Connection konekcija, final Rezervacija rezervacija) throws SQLException {
        final var sql = "INSERT INTO rezervacija (vozilo_id, korisnik, datum_od, datum_do, status, ukupna_cena, kreirana) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (final var upit = konekcija.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            upit.setLong(1, rezervacija.voziloId());
            upit.setString(2, rezervacija.korisnik());
            upit.setObject(3, rezervacija.datumOd());
            upit.setObject(4, rezervacija.datumDo());
            upit.setString(5, rezervacija.status().name());
            upit.setBigDecimal(6, rezervacija.ukupnaCena());
            upit.setObject(7, rezervacija.kreirana());
            upit.executeUpdate();
            try (final var kljucevi = upit.getGeneratedKeys()) {
                kljucevi.next();
                return kljucevi.getLong(1);
            }
        }
    }

    public void promeniStatus(final Connection konekcija, final long id, final StatusRezervacije status)
            throws SQLException {
        try (final var upit = konekcija.prepareStatement("UPDATE rezervacija SET status = ? WHERE id = ?")) {
            upit.setString(1, status.name());
            upit.setLong(2, id);
            upit.executeUpdate();
        }
    }

    private static Filter filter(final StatusRezervacije status, final Long voziloId) {
        return new Filter()
                .dodaj("r.status = ?", status)
                .dodaj("r.vozilo_id = ?", voziloId);
    }

    private static Rezervacija mapiraj(final ResultSet rezultat) throws SQLException {
        return new Rezervacija(
                rezultat.getLong("id"),
                rezultat.getLong("vozilo_id"),
                rezultat.getString("registracija"),
                rezultat.getString("korisnik"),
                rezultat.getObject("datum_od", LocalDate.class),
                rezultat.getObject("datum_do", LocalDate.class),
                StatusRezervacije.valueOf(rezultat.getString("status")),
                rezultat.getBigDecimal("ukupna_cena"),
                rezultat.getObject("kreirana", LocalDateTime.class));
    }
}

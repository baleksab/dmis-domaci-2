package rs.voznipark.dao;

import rs.voznipark.model.Servis;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ServisDao {

    public List<Servis> lista(final Connection konekcija, final long voziloId) throws SQLException {
        final var sql = "SELECT id, vozilo_id, kilometraza, datum_pocetka, datum_zavrsetka, opis FROM servis "
                + "WHERE vozilo_id = ? ORDER BY id";
        try (final var upit = konekcija.prepareStatement(sql)) {
            upit.setLong(1, voziloId);
            try (final var rezultat = upit.executeQuery()) {
                final var servisi = new ArrayList<Servis>();
                while (rezultat.next()) {
                    servisi.add(new Servis(
                            rezultat.getLong("id"),
                            rezultat.getLong("vozilo_id"),
                            rezultat.getInt("kilometraza"),
                            rezultat.getObject("datum_pocetka", LocalDate.class),
                            rezultat.getObject("datum_zavrsetka", LocalDate.class),
                            rezultat.getString("opis")));
                }
                return servisi;
            }
        }
    }

    public void dodaj(final Connection konekcija, final long voziloId, final int kilometraza, final String opis)
            throws SQLException {
        try (final var upit = konekcija.prepareStatement(
                "INSERT INTO servis (vozilo_id, kilometraza, datum_pocetka, opis) VALUES (?, ?, ?, ?)")) {
            upit.setLong(1, voziloId);
            upit.setInt(2, kilometraza);
            upit.setObject(3, LocalDate.now());
            upit.setString(4, opis);
            upit.executeUpdate();
        }
    }

    public void zavrsi(final Connection konekcija, final long voziloId) throws SQLException {
        try (final var upit = konekcija.prepareStatement(
                "UPDATE servis SET datum_zavrsetka = ? WHERE vozilo_id = ? AND datum_zavrsetka IS NULL")) {
            upit.setObject(1, LocalDate.now());
            upit.setLong(2, voziloId);
            upit.executeUpdate();
        }
    }
}

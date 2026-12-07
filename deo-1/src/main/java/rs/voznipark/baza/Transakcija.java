package rs.voznipark.baza;

import rs.voznipark.izuzeci.BazaException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class Transakcija {

    private final DataSource dataSource;

    public Transakcija(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> T izvrsi(final Posao<T> posao) {
        return izvrsi(posao, false);
    }

    public <T> T citaj(final Posao<T> posao) {
        return izvrsi(posao, true);
    }

    private <T> T izvrsi(final Posao<T> posao, final boolean samoCitanje) {
        try (final var konekcija = dataSource.getConnection()) {
            konekcija.setAutoCommit(false);
            konekcija.setReadOnly(samoCitanje);
            try {
                final var rezultat = posao.izvrsi(konekcija);
                konekcija.commit();
                return rezultat;
            } catch (final SQLException | RuntimeException e) {
                konekcija.rollback();
                throw e;
            }
        } catch (final SQLException e) {
            throw new BazaException(e);
        }
    }

    @FunctionalInterface
    public interface Posao<T> {
        T izvrsi(Connection konekcija) throws SQLException;
    }
}

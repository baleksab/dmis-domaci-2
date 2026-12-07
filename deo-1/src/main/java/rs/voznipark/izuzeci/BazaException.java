package rs.voznipark.izuzeci;

import java.sql.SQLException;

public class BazaException extends RuntimeException {

    public BazaException(final SQLException uzrok) {
        super(uzrok.getMessage(), uzrok);
    }
}

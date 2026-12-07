package rs.voznipark.izuzeci;

public class KonfliktException extends RuntimeException {

    public KonfliktException(final String poruka) {
        super(poruka);
    }
}

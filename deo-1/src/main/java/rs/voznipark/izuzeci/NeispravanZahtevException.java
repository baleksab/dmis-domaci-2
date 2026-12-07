package rs.voznipark.izuzeci;

public class NeispravanZahtevException extends RuntimeException {

    public NeispravanZahtevException(final String poruka) {
        super(poruka);
    }
}

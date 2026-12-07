package rs.voznipark.izuzeci;

public class NijePronadjenoException extends RuntimeException {

    public NijePronadjenoException(final String poruka) {
        super(poruka);
    }
}

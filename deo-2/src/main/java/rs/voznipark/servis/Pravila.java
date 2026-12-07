package rs.voznipark.servis;

public final class Pravila {

    public static final String INDEKS = "395/2026";
    public static final int C = 5;
    public static final int PRAG_ZA_SERVIS_KM = 5_000 + C * 1_000;
    public static final int NAJDUZI_TERMIN_DANA = 3 + C % 4;
    public static final int KAPACITET_VOZNOG_PARKA = 10 + C;
    public static final int NAJVISE_AKTIVNIH_REZERVACIJA = 2;

    private Pravila() {
    }
}

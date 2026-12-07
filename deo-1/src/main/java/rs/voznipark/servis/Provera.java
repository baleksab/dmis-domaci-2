package rs.voznipark.servis;

import rs.voznipark.izuzeci.NeispravanZahtevException;

final class Provera {

    private Provera() {
    }

    static void obavezno(final Object vrednost, final String polje) {
        if (vrednost == null || vrednost instanceof String tekst && tekst.isBlank()) {
            throw new NeispravanZahtevException("Polje '" + polje + "' je obavezno");
        }
    }

    static void uslov(final boolean ispunjen, final String poruka) {
        if (!ispunjen) {
            throw new NeispravanZahtevException(poruka);
        }
    }

    static void stranica(final int strana, final int velicina) {
        uslov(strana >= 0, "Parametar 'page' ne sme biti negativan");
        uslov(velicina >= 1 && velicina <= 100, "Parametar 'size' mora biti izmedju 1 i 100");
    }
}

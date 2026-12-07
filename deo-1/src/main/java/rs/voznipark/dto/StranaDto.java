package rs.voznipark.dto;

import java.util.List;

public record StranaDto<T>(List<T> sadrzaj, int strana, int velicina, long ukupno, int ukupnoStrana) {

    public static <T> StranaDto<T> od(final List<T> sadrzaj, final int strana, final int velicina, final long ukupno) {
        final var ukupnoStrana = (int) ((ukupno + velicina - 1) / velicina);
        return new StranaDto<>(sadrzaj, strana, velicina, ukupno, ukupnoStrana);
    }
}

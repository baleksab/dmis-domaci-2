package rs.voznipark.model;

import java.time.LocalDate;

public record Servis(
        Long id,
        long voziloId,
        int kilometraza,
        LocalDate datumPocetka,
        LocalDate datumZavrsetka,
        String opis) {
}

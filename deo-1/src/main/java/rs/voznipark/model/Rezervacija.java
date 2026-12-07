package rs.voznipark.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Rezervacija(
        Long id,
        long voziloId,
        String registracija,
        String korisnik,
        LocalDate datumOd,
        LocalDate datumDo,
        StatusRezervacije status,
        BigDecimal ukupnaCena,
        LocalDateTime kreirana) {
}

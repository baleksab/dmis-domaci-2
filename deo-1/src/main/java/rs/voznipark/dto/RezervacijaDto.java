package rs.voznipark.dto;

import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.StatusRezervacije;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RezervacijaDto(
        Long id,
        long voziloId,
        String registracija,
        String korisnik,
        LocalDate datumOd,
        LocalDate datumDo,
        StatusRezervacije status,
        BigDecimal ukupnaCena,
        LocalDateTime kreirana) {

    public static RezervacijaDto od(final Rezervacija rezervacija) {
        return new RezervacijaDto(
                rezervacija.id(),
                rezervacija.voziloId(),
                rezervacija.registracija(),
                rezervacija.korisnik(),
                rezervacija.datumOd(),
                rezervacija.datumDo(),
                rezervacija.status(),
                rezervacija.ukupnaCena(),
                rezervacija.kreirana());
    }
}

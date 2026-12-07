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
                rezervacija.getId(),
                rezervacija.getVozilo().getId(),
                rezervacija.getVozilo().getRegistracija(),
                rezervacija.getKorisnik(),
                rezervacija.getDatumOd(),
                rezervacija.getDatumDo(),
                rezervacija.getStatus(),
                rezervacija.getUkupnaCena(),
                rezervacija.getKreirana());
    }
}

package rs.voznipark.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RezervacijaZahtev(
        @NotNull Long voziloId,
        @NotBlank @Size(max = 50) String korisnik,
        @NotNull @FutureOrPresent LocalDate datumOd,
        @NotNull LocalDate datumDo) {
}

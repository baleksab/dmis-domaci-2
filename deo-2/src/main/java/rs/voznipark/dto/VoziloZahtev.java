package rs.voznipark.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;

import java.math.BigDecimal;

public record VoziloZahtev(
        @NotBlank @Size(max = 20) String registracija,
        @NotBlank @Size(max = 50) String marka,
        @NotBlank @Size(max = 50) String model,
        @NotNull Kategorija kategorija,
        StatusVozila status,
        @NotNull @Min(1990) Integer godinaProizvodnje,
        @PositiveOrZero Integer kilometraza,
        @NotNull @Positive BigDecimal dnevnaCena) {
}

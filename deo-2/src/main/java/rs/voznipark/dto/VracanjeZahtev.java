package rs.voznipark.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record VracanjeZahtev(@NotNull @PositiveOrZero Integer kilometraza) {
}

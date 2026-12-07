package rs.voznipark.dto;

import java.time.LocalDate;

public record RezervacijaZahtev(Long voziloId, String korisnik, LocalDate datumOd, LocalDate datumDo) {
}

package rs.voznipark.dto;

import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;

import java.math.BigDecimal;

public record VoziloZahtev(
        String registracija,
        String marka,
        String model,
        Kategorija kategorija,
        StatusVozila status,
        Integer godinaProizvodnje,
        Integer kilometraza,
        BigDecimal dnevnaCena) {
}

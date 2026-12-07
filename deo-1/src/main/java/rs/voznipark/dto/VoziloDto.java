package rs.voznipark.dto;

import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.model.Vozilo;

import java.math.BigDecimal;

public record VoziloDto(
        Long id,
        String registracija,
        String marka,
        String model,
        Kategorija kategorija,
        StatusVozila status,
        int godinaProizvodnje,
        int kilometraza,
        int kilometrazaPoslednjegServisa,
        BigDecimal dnevnaCena) {

    public static VoziloDto od(final Vozilo vozilo) {
        return new VoziloDto(
                vozilo.id(),
                vozilo.registracija(),
                vozilo.marka(),
                vozilo.model(),
                vozilo.kategorija(),
                vozilo.status(),
                vozilo.godinaProizvodnje(),
                vozilo.kilometraza(),
                vozilo.kilometrazaPoslednjegServisa(),
                vozilo.dnevnaCena());
    }
}

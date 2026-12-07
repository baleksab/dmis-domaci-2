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
                vozilo.getId(),
                vozilo.getRegistracija(),
                vozilo.getMarka(),
                vozilo.getModel(),
                vozilo.getKategorija(),
                vozilo.getStatus(),
                vozilo.getGodinaProizvodnje(),
                vozilo.getKilometraza(),
                vozilo.getKilometrazaPoslednjegServisa(),
                vozilo.getDnevnaCena());
    }
}

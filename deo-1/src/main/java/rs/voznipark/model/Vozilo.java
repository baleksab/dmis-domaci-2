package rs.voznipark.model;

import java.math.BigDecimal;

public record Vozilo(
        Long id,
        String registracija,
        String marka,
        String model,
        Kategorija kategorija,
        StatusVozila status,
        int godinaProizvodnje,
        int kilometraza,
        int kilometrazaPoslednjegServisa,
        BigDecimal dnevnaCena,
        long version) {
}

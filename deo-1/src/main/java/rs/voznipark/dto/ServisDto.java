package rs.voznipark.dto;

import rs.voznipark.model.Servis;

import java.time.LocalDate;

public record ServisDto(Long id, long voziloId, int kilometraza, LocalDate datumPocetka, LocalDate datumZavrsetka,
                        String opis) {

    public static ServisDto od(final Servis servis) {
        return new ServisDto(servis.id(), servis.voziloId(), servis.kilometraza(), servis.datumPocetka(),
                servis.datumZavrsetka(), servis.opis());
    }
}

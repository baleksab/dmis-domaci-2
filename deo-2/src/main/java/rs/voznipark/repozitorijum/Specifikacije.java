package rs.voznipark.repozitorijum;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.model.Vozilo;

import java.util.ArrayList;

public final class Specifikacije {

    private Specifikacije() {
    }

    public static Specification<Vozilo> vozila(final StatusVozila status, final Kategorija kategorija) {
        return (koren, upit, cb) -> {
            final var uslovi = new ArrayList<Predicate>();
            if (status != null) {
                uslovi.add(cb.equal(koren.get("status"), status));
            }
            if (kategorija != null) {
                uslovi.add(cb.equal(koren.get("kategorija"), kategorija));
            }
            return cb.and(uslovi.toArray(Predicate[]::new));
        };
    }

    public static Specification<Rezervacija> rezervacije(final StatusRezervacije status, final Long voziloId) {
        return (koren, upit, cb) -> {
            final var uslovi = new ArrayList<Predicate>();
            if (status != null) {
                uslovi.add(cb.equal(koren.get("status"), status));
            }
            if (voziloId != null) {
                uslovi.add(cb.equal(koren.get("vozilo").get("id"), voziloId));
            }
            return cb.and(uslovi.toArray(Predicate[]::new));
        };
    }
}

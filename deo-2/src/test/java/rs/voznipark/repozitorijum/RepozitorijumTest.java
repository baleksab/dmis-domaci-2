package rs.voznipark.repozitorijum;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import rs.voznipark.TestBaza;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.model.StatusVozila;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestBaza.class)
class RepozitorijumTest {

    @Autowired
    private VoziloRepozitorijum voziloRepozitorijum;

    @Autowired
    private RezervacijaRepozitorijum rezervacijaRepozitorijum;

    @Test
    void filtriraVozilaPoStatusuIKategoriji() {
        final var strana = voziloRepozitorijum.findAll(
                Specifikacije.vozila(StatusVozila.DOSTUPNO, Kategorija.SUV), PageRequest.of(0, 10, Sort.by("id")));

        assertThat(strana.getTotalElements()).isEqualTo(3);
        assertThat(strana.getContent()).allMatch(v -> v.getKategorija() == Kategorija.SUV
                && v.getStatus() == StatusVozila.DOSTUPNO);
    }

    @Test
    void proveravaJedinstvenuRegistraciju() {
        assertThat(voziloRepozitorijum.existsByRegistracijaAndIdNot("BG-395-01", 0L)).isTrue();
        assertThat(voziloRepozitorijum.existsByRegistracijaAndIdNot("BG-395-01", 1L)).isFalse();
    }

    @Test
    void pronalaziPreklapanjeTermina() {
        final var vozilo = voziloRepozitorijum.findById(3L).orElseThrow();
        rezervacijaRepozitorijum.save(new Rezervacija(vozilo, "korisnik395_test",
                LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 12), new BigDecimal("9600.00")));

        assertThat(rezervacijaRepozitorijum.postojiPreklapanje(3L, LocalDate.of(2027, 5, 11), LocalDate.of(2027, 5, 13)))
                .isTrue();
        assertThat(rezervacijaRepozitorijum.postojiPreklapanje(3L, LocalDate.of(2027, 5, 12), LocalDate.of(2027, 5, 14)))
                .isFalse();
        assertThat(rezervacijaRepozitorijum.postojiPreklapanje(4L, LocalDate.of(2027, 5, 11), LocalDate.of(2027, 5, 13)))
                .isFalse();
    }

    @Test
    void brojiAktivneRezervacijeKorisnika() {
        assertThat(rezervacijaRepozitorijum.countByKorisnikAndStatus("korisnik395_1", StatusRezervacije.AKTIVNA))
                .isEqualTo(2);
    }

    @Test
    void listaRezervacijaUcitavaVoziloUIstomUpitu() {
        final var strana = rezervacijaRepozitorijum.findAll(
                Specifikacije.rezervacije(StatusRezervacije.AKTIVNA, null), PageRequest.of(0, 10));

        assertThat(strana.getContent()).isNotEmpty();
        assertThat(strana.getContent()).allMatch(r -> Hibernate.isInitialized(r.getVozilo()));
    }
}

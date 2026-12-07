package rs.voznipark.servis;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import rs.voznipark.TestBaza;
import rs.voznipark.dto.RezervacijaZahtev;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.repozitorijum.RezervacijaRepozitorijum;
import rs.voznipark.repozitorijum.Specifikacije;

import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestBaza.class)
abstract class KonkurentnostOsnova {

    private static final int BROJ_ZAHTEVA = 50;

    @Autowired
    private RezervacijaServis rezervacijaServis;

    @Autowired
    private RezervacijaRepozitorijum rezervacijaRepozitorijum;

    abstract long voziloId();

    @Test
    void istovremeneRezervacijeIstogTerminaDajuTacnoJednu() throws Exception {
        final var datumOd = LocalDate.now().plusDays(60);
        final var start = new CountDownLatch(1);
        final var uspesno = new AtomicInteger();
        final var odbijeno = new AtomicInteger();
        try (final var izvrsilac = Executors.newFixedThreadPool(BROJ_ZAHTEVA)) {
            final var zadaci = IntStream.rangeClosed(1, BROJ_ZAHTEVA).mapToObj(i -> izvrsilac.submit(() -> {
                start.await();
                try {
                    rezervacijaServis.rezervisi(new RezervacijaZahtev(voziloId(), "korisnik395_it_" + i,
                            datumOd, datumOd.plusDays(2)));
                    uspesno.incrementAndGet();
                } catch (final KonfliktException | OptimisticLockingFailureException
                               | PessimisticLockingFailureException e) {
                    odbijeno.incrementAndGet();
                }
                return null;
            })).toList();
            start.countDown();
            for (final var zadatak : zadaci) {
                zadatak.get();
            }
        }

        assertThat(uspesno.get()).isEqualTo(1);
        assertThat(odbijeno.get()).isEqualTo(BROJ_ZAHTEVA - 1);
        assertThat(rezervacijaRepozitorijum.count(Specifikacije.rezervacije(StatusRezervacije.AKTIVNA, voziloId())))
                .isEqualTo(1);
    }
}

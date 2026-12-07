package rs.voznipark.klijent;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class KlijentOpterecenja {

    private static final ObjectMapper JSON = new ObjectMapper();

    private KlijentOpterecenja() {
    }

    public static void main(final String[] args) throws InterruptedException, ExecutionException, IOException {
        final var adresa = args.length > 0 ? args[0] : "http://localhost:8080";
        final var voziloId = args.length > 1 ? Long.parseLong(args[1]) : 1L;
        final var datumOd = args.length > 2 ? LocalDate.parse(args[2]) : LocalDate.now().plusDays(30);
        final var brojZahteva = args.length > 3 ? Integer.parseInt(args[3]) : 50;
        final var oznaka = args.length > 4 ? args[4] : "test";
        final var datumDo = datumOd.plusDays(2);

        System.out.println("Test konkurentnosti, indeks 395/2026, " + LocalDateTime.now());
        System.out.println("Servis: " + adresa + ", oznaka: " + oznaka);
        System.out.println("Vozilo " + voziloId + ", termin " + datumOd + " - " + datumDo + ", zahteva: " + brojZahteva);

        final var klijent = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        final var start = new CountDownLatch(1);
        final var odgovori = new ArrayList<Future<Odgovor>>();
        final long trajanje;
        try (final var izvrsilac = Executors.newFixedThreadPool(brojZahteva)) {
            for (var i = 1; i <= brojZahteva; i++) {
                final var korisnik = "korisnik395_" + oznaka + "_" + i;
                final var telo = "{\"voziloId\":%d,\"korisnik\":\"%s\",\"datumOd\":\"%s\",\"datumDo\":\"%s\"}"
                        .formatted(voziloId, korisnik, datumOd, datumDo);
                final var zahtev = HttpRequest.newBuilder(URI.create(adresa + "/api/rezervacije"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(telo))
                        .build();
                odgovori.add(izvrsilac.submit(() -> {
                    start.await();
                    final var odgovor = klijent.send(zahtev, HttpResponse.BodyHandlers.ofString());
                    return new Odgovor(korisnik, odgovor.statusCode(), odgovor.body());
                }));
            }
            final var pocetak = System.nanoTime();
            start.countDown();
            for (final var odgovor : odgovori) {
                odgovor.get();
            }
            trajanje = (System.nanoTime() - pocetak) / 1_000_000;
        }

        var uspesno = 0;
        var odbijeno = 0;
        var ostalo = 0;
        for (final var buduci : odgovori) {
            final var odgovor = buduci.get();
            System.out.println(odgovor.korisnik() + " -> " + odgovor.status() + " " + opis(odgovor));
            switch (odgovor.status()) {
                case 201 -> uspesno++;
                case 409 -> odbijeno++;
                default -> ostalo++;
            }
        }

        final var stanje = klijent.send(HttpRequest.newBuilder(URI.create(adresa
                        + "/api/rezervacije?status=AKTIVNA&size=100&voziloId=" + voziloId)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        var uTerminu = 0;
        for (final var rezervacija : JSON.readTree(stanje.body()).get("sadrzaj")) {
            final var odDatum = LocalDate.parse(rezervacija.get("datumOd").asText());
            final var doDatum = LocalDate.parse(rezervacija.get("datumDo").asText());
            if (odDatum.isBefore(datumDo) && datumOd.isBefore(doDatum)) {
                uTerminu++;
                System.out.println("U bazi: rezervacija " + rezervacija.get("id").asLong() + ", korisnik "
                        + rezervacija.get("korisnik").asText());
            }
        }

        System.out.println("----------------------------------------");
        System.out.println("Oznaka: " + oznaka);
        System.out.println("Uspesnih (201): " + uspesno);
        System.out.println("Odbijenih (409): " + odbijeno);
        System.out.println("Ostalih: " + ostalo);
        System.out.println("Trajanje: " + trajanje + " ms");
        System.out.println("Aktivnih rezervacija u terminu (baza): " + uTerminu);
        System.out.println(uTerminu > 1 ? "GRESKA: dvostruka rezervacija istog vozila!" : "ISPRAVNO: najvise jedna rezervacija");
    }

    private static String opis(final Odgovor odgovor) {
        try {
            final var cvor = JSON.readTree(odgovor.telo());
            return cvor.has("detail") ? cvor.get("detail").asText() : "rezervacija " + cvor.path("id").asText();
        } catch (final IOException e) {
            return odgovor.telo();
        }
    }

    private record Odgovor(String korisnik, int status, String telo) {
    }
}

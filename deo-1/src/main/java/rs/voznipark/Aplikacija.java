package rs.voznipark;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import rs.voznipark.baza.Transakcija;
import rs.voznipark.dao.RezervacijaDao;
import rs.voznipark.dao.ServisDao;
import rs.voznipark.dao.VoziloDao;
import rs.voznipark.rest.JacksonKonfiguracija;
import rs.voznipark.rest.MaperIzuzetaka;
import rs.voznipark.rest.RezervacijaResurs;
import rs.voznipark.rest.VoziloResurs;
import rs.voznipark.servis.RezervacijaServis;
import rs.voznipark.servis.VoziloServis;
import rs.voznipark.servis.Zakljucavanje;

import java.net.URI;

public final class Aplikacija {

    private Aplikacija() {
    }

    public static void main(final String[] args) throws InterruptedException {
        final var hikari = new HikariConfig();
        hikari.setJdbcUrl(podesavanje("DB_URL", "jdbc:mysql://localhost:3306/vozni_park"));
        hikari.setUsername(podesavanje("DB_USER", "voznipark"));
        hikari.setPassword(podesavanje("DB_PASSWORD", "voznipark395"));
        hikari.setMaximumPoolSize(20);
        final var dataSource = new HikariDataSource(hikari);

        final var transakcija = new Transakcija(dataSource);
        final var voziloDao = new VoziloDao();
        final var rezervacijaDao = new RezervacijaDao();
        final var servisDao = new ServisDao();
        final var voziloServis = new VoziloServis(transakcija, voziloDao, servisDao);
        final var zakljucavanje = Zakljucavanje.valueOf(podesavanje("ZAKLJUCAVANJE", "PESIMISTICKO"));
        final var rezervacijaServis = new RezervacijaServis(transakcija, voziloDao, rezervacijaDao, servisDao,
                zakljucavanje);

        final var konfiguracija = new ResourceConfig()
                .register(JacksonFeature.withoutExceptionMappers())
                .register(JacksonKonfiguracija.class)
                .register(MaperIzuzetaka.class)
                .register(new VoziloResurs(voziloServis))
                .register(new RezervacijaResurs(rezervacijaServis));

        final var adresa = URI.create("http://0.0.0.0:" + podesavanje("PORT", "8080") + "/");
        final var server = GrizzlyHttpServerFactory.createHttpServer(adresa, konfiguracija);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdownNow();
            dataSource.close();
        }));
        System.out.println("Deo 1 pokrenut na " + adresa + ", zakljucavanje: " + zakljucavanje);
        Thread.currentThread().join();
    }

    static String podesavanje(final String kljuc, final String podrazumevano) {
        final var sistemsko = System.getProperty(kljuc);
        if (sistemsko != null) {
            return sistemsko;
        }
        final var okruzenje = System.getenv(kljuc);
        return okruzenje != null ? okruzenje : podrazumevano;
    }
}

package rs.voznipark.servis;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.zakljucavanje=PESIMISTICKO")
class PesimistickoZakljucavanjeTest extends KonkurentnostOsnova {

    @Override
    long voziloId() {
        return 4;
    }
}

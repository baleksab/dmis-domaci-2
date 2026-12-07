package rs.voznipark.servis;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.zakljucavanje=OPTIMISTICKO")
class OptimistickoZakljucavanjeTest extends KonkurentnostOsnova {

    @Override
    long voziloId() {
        return 5;
    }
}

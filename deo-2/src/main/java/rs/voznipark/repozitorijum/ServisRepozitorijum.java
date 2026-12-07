package rs.voznipark.repozitorijum;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.voznipark.model.Servis;

import java.util.List;

public interface ServisRepozitorijum extends JpaRepository<Servis, Long> {

    List<Servis> findByVoziloIdOrderById(Long voziloId);

    List<Servis> findByVoziloIdAndDatumZavrsetkaIsNull(Long voziloId);
}

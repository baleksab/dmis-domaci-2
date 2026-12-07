package rs.voznipark.repozitorijum;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import rs.voznipark.model.Vozilo;

import java.util.Optional;

public interface VoziloRepozitorijum extends JpaRepository<Vozilo, Long>, JpaSpecificationExecutor<Vozilo> {

    boolean existsByRegistracijaAndIdNot(String registracija, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vozilo v where v.id = :id")
    Optional<Vozilo> nadjiZaIzmenu(Long id);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("select v from Vozilo v where v.id = :id")
    Optional<Vozilo> nadjiSaPovecanjemVerzije(Long id);
}

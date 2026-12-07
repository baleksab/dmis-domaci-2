package rs.voznipark.repozitorijum;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import rs.voznipark.model.Rezervacija;
import rs.voznipark.model.StatusRezervacije;

import java.time.LocalDate;
import java.util.Optional;

public interface RezervacijaRepozitorijum extends JpaRepository<Rezervacija, Long>,
        JpaSpecificationExecutor<Rezervacija> {

    @Override
    @EntityGraph(attributePaths = "vozilo")
    Page<Rezervacija> findAll(Specification<Rezervacija> specifikacija, Pageable pageable);

    @Query("select r from Rezervacija r join fetch r.vozilo where r.id = :id")
    Optional<Rezervacija> nadjiSaVozilom(Long id);

    long countByKorisnikAndStatus(String korisnik, StatusRezervacije status);

    boolean existsByVoziloId(Long voziloId);

    @Query("""
            select count(r) > 0 from Rezervacija r
            where r.vozilo.id = :voziloId
              and r.status = rs.voznipark.model.StatusRezervacije.AKTIVNA
              and r.datumOd < :datumDo
              and :datumOd < r.datumDo
            """)
    boolean postojiPreklapanje(Long voziloId, LocalDate datumOd, LocalDate datumDo);
}

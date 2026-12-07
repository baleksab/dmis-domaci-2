package rs.voznipark.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rezervacija")
public class Rezervacija {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vozilo_id", nullable = false)
    private Vozilo vozilo;

    @Column(nullable = false, length = 50)
    private String korisnik;

    @Column(nullable = false)
    private LocalDate datumOd;

    @Column(nullable = false)
    private LocalDate datumDo;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatusRezervacije status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal ukupnaCena;

    @Column(nullable = false)
    private LocalDateTime kreirana;

    protected Rezervacija() {
    }

    public Rezervacija(final Vozilo vozilo, final String korisnik, final LocalDate datumOd, final LocalDate datumDo,
                       final BigDecimal ukupnaCena) {
        this.vozilo = vozilo;
        this.korisnik = korisnik;
        this.datumOd = datumOd;
        this.datumDo = datumDo;
        this.ukupnaCena = ukupnaCena;
        this.status = StatusRezervacije.AKTIVNA;
        this.kreirana = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Vozilo getVozilo() {
        return vozilo;
    }

    public String getKorisnik() {
        return korisnik;
    }

    public LocalDate getDatumOd() {
        return datumOd;
    }

    public LocalDate getDatumDo() {
        return datumDo;
    }

    public StatusRezervacije getStatus() {
        return status;
    }

    public void setStatus(final StatusRezervacije status) {
        this.status = status;
    }

    public BigDecimal getUkupnaCena() {
        return ukupnaCena;
    }

    public LocalDateTime getKreirana() {
        return kreirana;
    }
}

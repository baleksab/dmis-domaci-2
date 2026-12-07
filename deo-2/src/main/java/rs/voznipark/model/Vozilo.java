package rs.voznipark.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "vozilo")
public class Vozilo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, unique = true)
    private String registracija;

    @Column(nullable = false, length = 50)
    private String marka;

    @Column(nullable = false, length = 50)
    private String model;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Kategorija kategorija;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatusVozila status;

    @Column(nullable = false)
    private Integer godinaProizvodnje;

    @Column(nullable = false)
    private Integer kilometraza;

    @Column(nullable = false)
    private Integer kilometrazaPoslednjegServisa;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dnevnaCena;

    @Version
    @Column(nullable = false)
    private Long version;

    public Long getId() {
        return id;
    }

    public String getRegistracija() {
        return registracija;
    }

    public void setRegistracija(final String registracija) {
        this.registracija = registracija;
    }

    public String getMarka() {
        return marka;
    }

    public void setMarka(final String marka) {
        this.marka = marka;
    }

    public String getModel() {
        return model;
    }

    public void setModel(final String model) {
        this.model = model;
    }

    public Kategorija getKategorija() {
        return kategorija;
    }

    public void setKategorija(final Kategorija kategorija) {
        this.kategorija = kategorija;
    }

    public StatusVozila getStatus() {
        return status;
    }

    public void setStatus(final StatusVozila status) {
        this.status = status;
    }

    public Integer getGodinaProizvodnje() {
        return godinaProizvodnje;
    }

    public void setGodinaProizvodnje(final Integer godinaProizvodnje) {
        this.godinaProizvodnje = godinaProizvodnje;
    }

    public Integer getKilometraza() {
        return kilometraza;
    }

    public void setKilometraza(final Integer kilometraza) {
        this.kilometraza = kilometraza;
    }

    public Integer getKilometrazaPoslednjegServisa() {
        return kilometrazaPoslednjegServisa;
    }

    public void setKilometrazaPoslednjegServisa(final Integer kilometrazaPoslednjegServisa) {
        this.kilometrazaPoslednjegServisa = kilometrazaPoslednjegServisa;
    }

    public BigDecimal getDnevnaCena() {
        return dnevnaCena;
    }

    public void setDnevnaCena(final BigDecimal dnevnaCena) {
        this.dnevnaCena = dnevnaCena;
    }

    public Long getVersion() {
        return version;
    }
}

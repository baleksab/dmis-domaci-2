package rs.voznipark.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "servis")
public class Servis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vozilo_id", nullable = false)
    private Vozilo vozilo;

    @Column(nullable = false)
    private Integer kilometraza;

    @Column(nullable = false)
    private LocalDate datumPocetka;

    private LocalDate datumZavrsetka;

    @Column(nullable = false)
    private String opis;

    protected Servis() {
    }

    public Servis(final Vozilo vozilo, final Integer kilometraza, final String opis) {
        this.vozilo = vozilo;
        this.kilometraza = kilometraza;
        this.opis = opis;
        this.datumPocetka = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public Vozilo getVozilo() {
        return vozilo;
    }

    public Integer getKilometraza() {
        return kilometraza;
    }

    public LocalDate getDatumPocetka() {
        return datumPocetka;
    }

    public LocalDate getDatumZavrsetka() {
        return datumZavrsetka;
    }

    public void setDatumZavrsetka(final LocalDate datumZavrsetka) {
        this.datumZavrsetka = datumZavrsetka;
    }

    public String getOpis() {
        return opis;
    }
}

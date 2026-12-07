package rs.voznipark.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.voznipark.dto.ServisDto;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VoziloZahtev;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.servis.VoziloServis;

import java.util.List;

@RestController
@RequestMapping("/api/vozila")
@Tag(name = "Vozila", description = "CRUD vozila i servisi")
public class VoziloKontroler {

    private final VoziloServis voziloServis;

    public VoziloKontroler(final VoziloServis voziloServis) {
        this.voziloServis = voziloServis;
    }

    @GetMapping
    @Operation(summary = "Stranicena lista vozila sa filterom po statusu i kategoriji")
    public StranaDto<VoziloDto> lista(@RequestParam(defaultValue = "0") @Min(0) final int page,
                                      @RequestParam(defaultValue = "10") @Min(1) @Max(100) final int size,
                                      @RequestParam(required = false) final StatusVozila status,
                                      @RequestParam(required = false) final Kategorija kategorija) {
        return voziloServis.lista(status, kategorija, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Jedno vozilo")
    public VoziloDto nadji(@PathVariable final long id) {
        return voziloServis.nadji(id);
    }

    @PostMapping
    @Operation(summary = "Novo vozilo, najvise 15 u voznom parku")
    public ResponseEntity<VoziloDto> dodaj(@Valid @RequestBody final VoziloZahtev zahtev) {
        final var vozilo = voziloServis.dodaj(zahtev);
        final var lokacija = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(vozilo.id()).toUri();
        return ResponseEntity.created(lokacija).body(vozilo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Izmena vozila, kilometraza se menja samo vracanjem")
    public VoziloDto izmeni(@PathVariable final long id, @Valid @RequestBody final VoziloZahtev zahtev) {
        return voziloServis.izmeni(id, zahtev);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Brisanje vozila bez rezervacija")
    public ResponseEntity<Void> obrisi(@PathVariable final long id) {
        voziloServis.obrisi(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/servisi")
    @Operation(summary = "Istorija servisa vozila")
    public List<ServisDto> servisi(@PathVariable final long id) {
        return voziloServis.servisi(id);
    }

    @PostMapping("/{id}/servis/zavrsetak")
    @Operation(summary = "Zavrsetak servisa, vozilo ponovo dostupno")
    public VoziloDto zavrsiServis(@PathVariable final long id) {
        return voziloServis.zavrsiServis(id);
    }
}

package rs.voznipark.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.voznipark.dto.RezervacijaDto;
import rs.voznipark.dto.RezervacijaZahtev;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VracanjeZahtev;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.servis.RezervacijaServis;

@RestController
@RequestMapping("/api/rezervacije")
@Tag(name = "Rezervacije", description = "Rezervacija, otkazivanje i vracanje vozila")
public class RezervacijaKontroler {

    private final RezervacijaServis rezervacijaServis;

    public RezervacijaKontroler(final RezervacijaServis rezervacijaServis) {
        this.rezervacijaServis = rezervacijaServis;
    }

    @GetMapping
    @Operation(summary = "Stranicena lista rezervacija sa filterom po statusu i vozilu")
    public StranaDto<RezervacijaDto> lista(@RequestParam(defaultValue = "0") @Min(0) final int page,
                                           @RequestParam(defaultValue = "10") @Min(1) @Max(100) final int size,
                                           @RequestParam(required = false) final StatusRezervacije status,
                                           @RequestParam(required = false) final Long voziloId) {
        return rezervacijaServis.lista(status, voziloId, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Jedna rezervacija")
    public RezervacijaDto nadji(@PathVariable final long id) {
        return rezervacijaServis.nadji(id);
    }

    @PostMapping
    @Operation(summary = "Rezervacija vozila za termin, bez preklapanja, najvise 4 dana")
    public ResponseEntity<RezervacijaDto> rezervisi(@Valid @RequestBody final RezervacijaZahtev zahtev) {
        final var rezervacija = rezervacijaServis.rezervisi(zahtev);
        final var lokacija = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(rezervacija.id()).toUri();
        return ResponseEntity.created(lokacija).body(rezervacija);
    }

    @PostMapping("/{id}/otkazivanje")
    @Operation(summary = "Otkazivanje aktivne rezervacije")
    public RezervacijaDto otkazi(@PathVariable final long id) {
        return rezervacijaServis.otkazi(id);
    }

    @PostMapping("/{id}/vracanje")
    @Operation(summary = "Vracanje vozila sa upisom kilometraze, automatski servis posle 10000 km")
    public VoziloDto vrati(@PathVariable final long id, @Valid @RequestBody final VracanjeZahtev zahtev) {
        return rezervacijaServis.vrati(id, zahtev);
    }
}

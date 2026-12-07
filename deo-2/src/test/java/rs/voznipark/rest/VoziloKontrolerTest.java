package rs.voznipark.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NijePronadjenoException;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.servis.VoziloServis;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VoziloKontroler.class)
class VoziloKontrolerTest {

    private static final VoziloDto VOZILO = new VoziloDto(1L, "BG-395-01", "Skoda", "Fabia 395", Kategorija.MALO,
            StatusVozila.DOSTUPNO, 2021, 41200, 40000, new BigDecimal("3500.00"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VoziloServis voziloServis;

    @Test
    void vracaStranicuVozila() throws Exception {
        when(voziloServis.lista(StatusVozila.DOSTUPNO, null, 0, 5))
                .thenReturn(new StranaDto<>(List.of(VOZILO), 0, 5, 1, 1));

        mockMvc.perform(get("/api/vozila?page=0&size=5&status=DOSTUPNO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sadrzaj[0].registracija").value("BG-395-01"))
                .andExpect(jsonPath("$.ukupno").value(1));
    }

    @Test
    void nepostojeceVoziloVraca404KaoProblemDetail() throws Exception {
        when(voziloServis.nadji(99)).thenThrow(new NijePronadjenoException("Vozilo 99 ne postoji"));

        mockMvc.perform(get("/api/vozila/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Vozilo 99 ne postoji"))
                .andExpect(jsonPath("$.instance").value("/api/vozila/99"));
    }

    @Test
    void neispravanFilterVraca400() throws Exception {
        mockMvc.perform(get("/api/vozila?status=NEPOSTOJECI"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void neispravnoTeloVraca400BezPozivaServisa() throws Exception {
        mockMvc.perform(post("/api/vozila")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"registracija\":\"BG-395-12\",\"kategorija\":\"SUV\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(voziloServis);
    }

    @Test
    void istaRegistracijaVraca409() throws Exception {
        when(voziloServis.dodaj(any())).thenThrow(new KonfliktException("Vozilo sa registracijom BG-395-01 vec postoji"));

        mockMvc.perform(post("/api/vozila")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"registracija":"BG-395-01","marka":"Skoda","model":"Fabia 395","kategorija":"MALO",
                                 "godinaProizvodnje":2021,"kilometraza":1000,"dnevnaCena":3500.00}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}

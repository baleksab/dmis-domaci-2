package rs.voznipark.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import rs.voznipark.dto.ServisDto;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VoziloZahtev;
import rs.voznipark.model.Kategorija;
import rs.voznipark.model.StatusVozila;
import rs.voznipark.servis.VoziloServis;

import java.util.List;

@Path("/api/vozila")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class VoziloResurs {

    private final VoziloServis voziloServis;

    public VoziloResurs(final VoziloServis voziloServis) {
        this.voziloServis = voziloServis;
    }

    @GET
    public StranaDto<VoziloDto> lista(@QueryParam("page") @DefaultValue("0") final int page,
                                      @QueryParam("size") @DefaultValue("10") final int size,
                                      @QueryParam("status") final StatusVozila status,
                                      @QueryParam("kategorija") final Kategorija kategorija) {
        return voziloServis.lista(status, kategorija, page, size);
    }

    @GET
    @Path("/{id}")
    public VoziloDto nadji(@PathParam("id") final long id) {
        return voziloServis.nadji(id);
    }

    @POST
    public Response dodaj(final VoziloZahtev zahtev, @Context final UriInfo uriInfo) {
        final var vozilo = voziloServis.dodaj(zahtev);
        final var lokacija = uriInfo.getAbsolutePathBuilder().path(String.valueOf(vozilo.id())).build();
        return Response.created(lokacija).entity(vozilo).build();
    }

    @PUT
    @Path("/{id}")
    public VoziloDto izmeni(@PathParam("id") final long id, final VoziloZahtev zahtev) {
        return voziloServis.izmeni(id, zahtev);
    }

    @DELETE
    @Path("/{id}")
    public Response obrisi(@PathParam("id") final long id) {
        voziloServis.obrisi(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/servisi")
    public List<ServisDto> servisi(@PathParam("id") final long id) {
        return voziloServis.servisi(id);
    }

    @POST
    @Path("/{id}/servis/zavrsetak")
    public VoziloDto zavrsiServis(@PathParam("id") final long id) {
        return voziloServis.zavrsiServis(id);
    }
}

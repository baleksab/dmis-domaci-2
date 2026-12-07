package rs.voznipark.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import rs.voznipark.dto.RezervacijaDto;
import rs.voznipark.dto.RezervacijaZahtev;
import rs.voznipark.dto.StranaDto;
import rs.voznipark.dto.VoziloDto;
import rs.voznipark.dto.VracanjeZahtev;
import rs.voznipark.model.StatusRezervacije;
import rs.voznipark.servis.RezervacijaServis;

@Path("/api/rezervacije")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class RezervacijaResurs {

    private final RezervacijaServis rezervacijaServis;

    public RezervacijaResurs(final RezervacijaServis rezervacijaServis) {
        this.rezervacijaServis = rezervacijaServis;
    }

    @GET
    public StranaDto<RezervacijaDto> lista(@QueryParam("page") @DefaultValue("0") final int page,
                                           @QueryParam("size") @DefaultValue("10") final int size,
                                           @QueryParam("status") final StatusRezervacije status,
                                           @QueryParam("voziloId") final Long voziloId) {
        return rezervacijaServis.lista(status, voziloId, page, size);
    }

    @GET
    @Path("/{id}")
    public RezervacijaDto nadji(@PathParam("id") final long id) {
        return rezervacijaServis.nadji(id);
    }

    @POST
    public Response rezervisi(final RezervacijaZahtev zahtev, @Context final UriInfo uriInfo) {
        final var rezervacija = rezervacijaServis.rezervisi(zahtev);
        final var lokacija = uriInfo.getAbsolutePathBuilder().path(String.valueOf(rezervacija.id())).build();
        return Response.created(lokacija).entity(rezervacija).build();
    }

    @POST
    @Path("/{id}/otkazivanje")
    public RezervacijaDto otkazi(@PathParam("id") final long id) {
        return rezervacijaServis.otkazi(id);
    }

    @POST
    @Path("/{id}/vracanje")
    public VoziloDto vrati(@PathParam("id") final long id, final VracanjeZahtev zahtev) {
        return rezervacijaServis.vrati(id, zahtev);
    }
}

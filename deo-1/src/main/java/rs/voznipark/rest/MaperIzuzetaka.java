package rs.voznipark.rest;

import com.fasterxml.jackson.core.JacksonException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.glassfish.jersey.server.ParamException;
import rs.voznipark.dto.GreskaDto;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NeispravanZahtevException;
import rs.voznipark.izuzeci.NijePronadjenoException;

@Provider
public final class MaperIzuzetaka implements ExceptionMapper<Exception> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(final Exception izuzetak) {
        final var status = status(izuzetak);
        if (status == Response.Status.INTERNAL_SERVER_ERROR) {
            izuzetak.printStackTrace();
        }
        final var poruka = status == Response.Status.INTERNAL_SERVER_ERROR ? "Interna greska servera" : poruka(izuzetak);
        final var greska = new GreskaDto("about:blank", status.getReasonPhrase(), status.getStatusCode(), poruka,
                "/" + uriInfo.getPath());
        return Response.status(status)
                .type("application/problem+json")
                .entity(greska)
                .build();
    }

    private static Response.Status status(final Exception izuzetak) {
        if (izuzetak instanceof NijePronadjenoException) {
            return Response.Status.NOT_FOUND;
        }
        if (izuzetak instanceof KonfliktException) {
            return Response.Status.CONFLICT;
        }
        if (izuzetak instanceof NeispravanZahtevException || izuzetak instanceof ParamException
                || izuzetak instanceof JacksonException) {
            return Response.Status.BAD_REQUEST;
        }
        if (izuzetak instanceof WebApplicationException web) {
            final var status = Response.Status.fromStatusCode(web.getResponse().getStatus());
            return status == null ? Response.Status.INTERNAL_SERVER_ERROR : status;
        }
        return Response.Status.INTERNAL_SERVER_ERROR;
    }

    private static String poruka(final Exception izuzetak) {
        if (izuzetak instanceof ParamException parametar) {
            return "Neispravan parametar '" + parametar.getParameterName() + "'";
        }
        if (izuzetak instanceof JacksonException) {
            return "Neispravan JSON u telu zahteva";
        }
        return izuzetak.getMessage();
    }
}

package rs.voznipark.rest;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import rs.voznipark.izuzeci.KonfliktException;
import rs.voznipark.izuzeci.NeispravanZahtevException;
import rs.voznipark.izuzeci.NijePronadjenoException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalniHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NijePronadjenoException.class)
    ProblemDetail nijePronadjeno(final NijePronadjenoException izuzetak) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, izuzetak.getMessage());
    }

    @ExceptionHandler(KonfliktException.class)
    ProblemDetail konflikt(final KonfliktException izuzetak) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, izuzetak.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, PessimisticLockingFailureException.class})
    ProblemDetail zakljucavanje(final RuntimeException izuzetak) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Vozilo je u medjuvremenu izmenjeno, pokusajte ponovo");
    }

    @ExceptionHandler(NeispravanZahtevException.class)
    ProblemDetail neispravanZahtev(final NeispravanZahtevException izuzetak) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, izuzetak.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(final MethodArgumentNotValidException izuzetak,
                                                                  final HttpHeaders zaglavlja,
                                                                  final HttpStatusCode status,
                                                                  final WebRequest zahtev) {
        final var detalj = izuzetak.getBindingResult().getFieldErrors().stream()
                .map(greska -> "Polje '" + greska.getField() + "' " + greska.getDefaultMessage())
                .collect(Collectors.joining(", "));
        izuzetak.getBody().setDetail(detalj);
        return handleExceptionInternal(izuzetak, izuzetak.getBody(), zaglavlja, status, zahtev);
    }
}

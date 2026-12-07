package rs.voznipark.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record StranaDto<T>(List<T> sadrzaj, int strana, int velicina, long ukupno, int ukupnoStrana) {

    public static <T> StranaDto<T> od(final Page<T> strana) {
        return new StranaDto<>(strana.getContent(), strana.getNumber(), strana.getSize(), strana.getTotalElements(),
                strana.getTotalPages());
    }
}

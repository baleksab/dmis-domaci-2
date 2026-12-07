package rs.voznipark.dto;

public record GreskaDto(String type, String title, int status, String detail, String instance) {
}

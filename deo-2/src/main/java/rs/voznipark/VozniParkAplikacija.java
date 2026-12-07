package rs.voznipark;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Vozni park 395/2026", version = "1.0",
        description = "Deo 2: Spring Boot + JPA"))
public class VozniParkAplikacija {

    public static void main(final String[] args) {
        SpringApplication.run(VozniParkAplikacija.class, args);
    }
}

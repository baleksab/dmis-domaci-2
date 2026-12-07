package rs.voznipark;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class TestBaza {

    @Bean
    @ServiceConnection
    MySQLContainer<?> mysql() {
        return new MySQLContainer<>("mysql:8.4")
                .withDatabaseName("vozni_park")
                .withCopyFileToContainer(MountableFile.forHostPath("../baza/01-sema.sql"),
                        "/docker-entrypoint-initdb.d/01-sema.sql")
                .withCopyFileToContainer(MountableFile.forHostPath("../baza/02-podaci.sql"),
                        "/docker-entrypoint-initdb.d/02-podaci.sql");
    }
}

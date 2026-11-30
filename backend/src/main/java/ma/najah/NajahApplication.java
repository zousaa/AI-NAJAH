package ma.najah;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du monolithe modulaire Najah AI Hub.
 * Chaque sous-package direct de {@code ma.najah} est un module Spring Modulith.
 */
@SpringBootApplication
public class NajahApplication {

    public static void main(String[] args) {
        SpringApplication.run(NajahApplication.class, args);
    }
}

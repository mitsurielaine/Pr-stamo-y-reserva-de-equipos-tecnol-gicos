package ec.upse.prestamos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Expone un Clock inyectable. En produccion es el reloj del sistema; en pruebas
 * se puede sustituir por un reloj fijo para que las reglas temporales
 * (prestamo vencido) sean deterministas.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}

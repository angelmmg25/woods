package cl.woods.usuarios;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootApplication
public class WoodsUsuariosApplication {
    private static final Logger log = LoggerFactory.getLogger(WoodsUsuariosApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(WoodsUsuariosApplication.class, args);
    }

    @Bean
    @ConditionalOnProperty(name = "woods.diagnostico", havingValue = "true")
    ApplicationRunner diagnosticoDeBase(JdbcClient db) {
        return args -> {
            String ruta = db.sql("SELECT DATABASE_PATH()").query(String.class).optional().orElse("(en memoria)");
            long cuentas = db.sql("SELECT COUNT(*) FROM usuarios").query(Long.class).single();
            log.info("Woods Usuarios | base H2: {} | cuentas: {}", ruta, cuentas);
            if (cuentas == 0) log.warn("Esta base no contiene cuentas anteriores.");
        };
    }
}

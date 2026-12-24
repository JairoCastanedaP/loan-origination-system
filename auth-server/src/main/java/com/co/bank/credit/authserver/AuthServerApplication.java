package com.co.bank.credit.authserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Proveedor de identidad OAuth2 / OpenID Connect hecho con Spring Authorization Server.
 * <p>
 * Es el segundo proveedor de la demo, junto a Keycloak: emite tokens JWT firmados que la API de originación valida
 * con las claves públicas que este servidor publica en {@code /oauth2/jwks}. Casi todo es configuración de Spring
 * Boot (clientes registrados en application.properties); el código solo agrega los roles y la audiencia al token.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AuthServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServerApplication.class, args);
    }
}

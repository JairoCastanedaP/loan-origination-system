package com.co.bank.credit.authserver;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class AuthServerConfig {

    /**
     * Agrega al token de acceso lo que la API necesita: para quién es ({@code aud}) y qué roles tiene
     * ({@code roles}). Spring Authorization Server ya pone el emisor, el sujeto (el client id), las fechas y la firma.
     */
    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> rolesAndAudience(TokenProperties properties) {
        return context -> {
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                return;
            }
            String clientId = context.getRegisteredClient().getClientId();
            context.getClaims()
                    .audience(List.of(properties.audience()))
                    .claim("roles", properties.rolesOf(clientId));
        };
    }

    /**
     * Endpoints del estándar: emisión de tokens ({@code /oauth2/token}), claves públicas ({@code /oauth2/jwks}),
     * descubrimiento OpenID ({@code /.well-known/openid-configuration}), introspección y revocación. El propio
     * configurador decide cuáles son públicos y cuáles exigen autenticar al cliente.
     */
    @Bean
    @Order(1)
    SecurityFilterChain authorizationServer(HttpSecurity http) throws Exception {
        return http
                .oauth2AuthorizationServer(server -> {
                    http.securityMatcher(server.getEndpointsMatcher());
                    server.oidc(Customizer.withDefaults());
                })
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .build();
    }

    /** Fuera de los endpoints de OAuth2 solo la sonda de salud es pública; todo lo demás se niega. */
    @Bean
    @Order(2)
    SecurityFilterChain everythingElse(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/health").permitAll()
                        .anyRequest().denyAll())
                .build();
    }
}

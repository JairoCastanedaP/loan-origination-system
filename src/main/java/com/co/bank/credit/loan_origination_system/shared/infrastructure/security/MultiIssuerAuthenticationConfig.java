package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * La API acepta tokens de varios proveedores de identidad a la vez.
 * <p>
 * Con cada petición, Spring Security lee el claim {@code iss} del token (sin confiar todavía en él) y elige el
 * validador de ese emisor. Ese validador:
 * <ol>
 *   <li>verifica la firma con las claves públicas del proveedor (JWKS), que se descargan una vez y se guardan en
 *       caché; si el token trae una clave nueva (el proveedor rotó sus claves), se vuelven a descargar;</li>
 *   <li>verifica que no haya expirado, que el emisor sea exactamente el configurado y que el token sea para esta API
 *       (claim {@code aud});</li>
 *   <li>traduce sus roles con {@link ProviderJwtAuthenticationConverter}.</li>
 * </ol>
 * Un token de un emisor que no está en la lista se rechaza con 401 sin descargar nada.
 */
@Configuration
@EnableConfigurationProperties(SecurityProperties.class)
public class MultiIssuerAuthenticationConfig {

    private static final Logger log = LoggerFactory.getLogger(MultiIssuerAuthenticationConfig.class);

    @Bean
    AuthenticationManagerResolver<HttpServletRequest> trustedIssuersResolver(SecurityProperties properties) {
        Map<String, AuthenticationManager> byIssuer = new HashMap<>();
        properties.providers().forEach((name, provider) -> {
            byIssuer.put(provider.issuer(), authenticationManager(name, provider, properties.audience()));
            log.info("Trusted identity provider '{}': issuer {}", name, provider.issuer());
        });
        return new JwtIssuerAuthenticationManagerResolver(byIssuer::get);
    }

    private static AuthenticationManager authenticationManager(String name, SecurityProperties.Provider provider,
                                                               String audience) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(provider.jwkSetUri().toString()).build();
        decoder.setJwtValidator(validator(provider.issuer(), audience));
        JwtAuthenticationProvider authenticationProvider = new JwtAuthenticationProvider(decoder);
        authenticationProvider.setJwtAuthenticationConverter(new ProviderJwtAuthenticationConverter(name, provider));
        return authenticationProvider::authenticate;
    }

    static OAuth2TokenValidator<Jwt> validator(String issuer, String audience) {
        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<Collection<String>>(JwtClaimNames.AUD,
                aud -> aud != null && aud.contains(audience));
        return new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer), audienceValidator);
    }
}

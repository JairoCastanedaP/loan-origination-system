package com.co.bank.credit.loan_origination_system.api;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Un proveedor de identidad de mentira para las pruebas: tiene su propia clave RSA, publica la parte pública como
 * JWKS y firma tokens con la forma de claims que se le indique. Así se prueba la validación real (firma, emisor,
 * audiencia, expiración) sin levantar Keycloak.
 */
final class TestIdentityProvider {

    private final String issuer;
    private final RSAKey key;

    TestIdentityProvider(String issuer) {
        this.issuer = issuer;
        try {
            this.key = new RSAKeyGenerator(2048).keyID(UUID.randomUUID().toString()).generate();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    String issuer() {
        return issuer;
    }

    /** JWKS con la clave pública, como lo publica un proveedor real. */
    String jwks() {
        return new JWKSet(key.toPublicJWK()).toString();
    }

    String token(Consumer<JWTClaimsSet.Builder> claims) {
        Instant now = Instant.now();
        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .audience("loan-origination-api")
                .subject(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(Duration.ofMinutes(5))));
        claims.accept(builder);
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
                    builder.build());
            jwt.sign(new RSASSASigner(key));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Token con los roles en {@code realm_access.roles}, como Keycloak. */
    String keycloakToken(String username, String... roles) {
        return token(c -> c.claim("preferred_username", username)
                .claim("realm_access", Map.of("roles", java.util.List.of(roles))));
    }

    /** Token con los roles en {@code roles} y el usuario en {@code sub}, como Spring Authorization Server. */
    String authServerToken(String username, String... roles) {
        return token(c -> c.subject(username).claim("roles", java.util.List.of(roles)));
    }
}

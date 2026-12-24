package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.ApiPaths;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import static com.co.bank.credit.loan_origination_system.shared.infrastructure.security.Roles.ADMIN;
import static com.co.bank.credit.loan_origination_system.shared.infrastructure.security.Roles.ANALYST;
import static com.co.bank.credit.loan_origination_system.shared.infrastructure.security.Roles.COMMITTEE;
import static com.co.bank.credit.loan_origination_system.shared.infrastructure.security.Roles.CUSTOMER;

/**
 * Seguridad del adaptador REST: la API es un <b>resource server</b> OAuth2.
 * <p>
 * No maneja usuarios ni contraseñas. Solo confía en tokens JWT firmados por un proveedor de identidad conocido
 * ({@link MultiIssuerAuthenticationConfig}) y decide con sus roles qué puede hacer cada quien. Sin sesión ni cookies:
 * cada petición trae su token ({@code Authorization: Bearer ...}), por eso no aplica la protección CSRF.
 * <p>
 * La matriz de permisos está en un solo lugar, en el mismo orden en que se lee la API. Las reglas de negocio sobre
 * quién decide qué (RN-07b: el comité decide lo que está en comité) no van aquí, sino en el dominio.
 */
@Configuration
public class SecurityConfig {

    private static final String LOANS = ApiPaths.LOAN_APPLICATIONS;
    private static final String LOAN = LOANS + "/{id}";

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http,
                                    AuthenticationManagerResolver<HttpServletRequest> trustedIssuersResolver,
                                    SecurityErrorHandlers errorHandlers) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Público: sondas de salud, documentación de la API y la página de error
                        .requestMatchers("/livez", "/readyz", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/actuator/**").hasRole(ADMIN)

                        // Catálogo y administración
                        .requestMatchers(HttpMethod.POST, ApiPaths.CREDIT_PRODUCTS).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, ApiPaths.CREDIT_PRODUCTS + "/**").authenticated()
                        .requestMatchers(HttpMethod.GET, ApiPaths.STATISTICS).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, LOANS + "/expirations").hasRole(ADMIN)

                        // El cliente: se registra, arma y radica su solicitud, paga, subsana, cancela y responde
                        .requestMatchers(HttpMethod.POST, ApiPaths.CUSTOMERS).hasRole(CUSTOMER)
                        .requestMatchers(HttpMethod.POST, LOANS, LOAN + "/requirements", LOAN + "/submission",
                                LOAN + "/study-fee-payment", LOAN + "/remediation", LOAN + "/cancellation")
                        .hasRole(CUSTOMER)
                        .requestMatchers(HttpMethod.POST, ApiPaths.SURVEYS).hasRole(CUSTOMER)

                        // El analista: estudia, observa, escala y desembolsa
                        .requestMatchers(HttpMethod.POST, LOAN + "/risk-assessment", LOAN + "/observations",
                                LOAN + "/review-resumption", LOAN + "/committee-escalation", LOAN + "/disbursement")
                        .hasRole(ANALYST)

                        // Decidir: analista o comité; el dominio verifica que la atribución alcance (RN-07b)
                        .requestMatchers(HttpMethod.POST, LOAN + "/approval", LOAN + "/rejection")
                        .hasAnyRole(ANALYST, COMMITTEE)

                        // Consultas: cualquier rol de la API
                        .requestMatchers(HttpMethod.GET, ApiPaths.CUSTOMERS, ApiPaths.CUSTOMERS + "/**",
                                LOANS + "/**").hasAnyRole(CUSTOMER, ANALYST, COMMITTEE, ADMIN)

                        // Todo lo demás se niega: una ruta nueva nace cerrada hasta que se agregue aquí
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationManagerResolver(trustedIssuersResolver)
                        .authenticationEntryPoint(errorHandlers)
                        .accessDeniedHandler(errorHandlers))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(errorHandlers)
                        .accessDeniedHandler(errorHandlers))
                .build();
    }
}

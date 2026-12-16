package com.airline.common.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Spring Security con el mismo comportamiento que el original: no hay inicio de sesión (todas las rutas
 * son públicas), pero se añaden las cabeceras de seguridad (lo que hacía helmet) y CORS queda cerrado.
 * Cuando llegues a autenticación, aquí se cambia `permitAll()` por reglas por ruta.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // API sin cookies ni sesión: no hay nada que un ataque CSRF pueda aprovechar.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(Customizer.withDefaults())
                .headers(headers -> headers.httpStrictTransportSecurity(hsts -> hsts
                        .requestMatcher(request -> true)
                        .maxAgeInSeconds(31_536_000)
                        .includeSubDomains(true)))
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll());
        return http.build();
    }

    /** Sin orígenes configurados no se concede acceso a ninguno (el navegador llega por el proxy del frontend). */
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${airline.cors-origins:}") String origins) {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        List<String> allowed = Arrays.stream(origins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
        if (!allowed.isEmpty()) {
            CorsConfiguration cors = new CorsConfiguration();
            cors.setAllowedOrigins(allowed);
            cors.setAllowedMethods(List.of("GET", "POST"));
            cors.setAllowedHeaders(List.of("*"));
            source.registerCorsConfiguration("/**", cors);
        }
        return source;
    }

    /** Sin usuarios; declararlo evita que Spring Security genere uno con contraseña aleatoria. */
    @Bean
    UserDetailsService userDetailsService() {
        return new InMemoryUserDetailsManager();
    }
}

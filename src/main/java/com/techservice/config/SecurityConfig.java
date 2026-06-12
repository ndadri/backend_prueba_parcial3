package com.techservice.config;

import com.techservice.security.JwtFilter;
import com.techservice.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * SecurityConfig — Configuración de doble canal de seguridad.
 *
 * Arquitectura dual:
 *  ┌─────────────────────────────────────────────────────────────────┐
 *  │  /api/**  → Stateless JWT (sin sesión HTTP)                    │
 *  │             Filtro JwtFilter valida Bearer token               │
 *  │             Roles: CLIENTE_EMPRESA                             │
 *  ├─────────────────────────────────────────────────────────────────┤
 *  │  /ws/**   → Spring Web Services (SOAP)                         │
 *  │             Seguridad gestionada por WebServiceConfig          │
 *  │             (SoapJaasCallbackHandler)                          │
 *  │             Roles: TECNICO                                      │
 *  └─────────────────────────────────────────────────────────────────┘
 *
 *  ÚNICO UsuarioService compartido por ambos canales.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter      jwtFilter;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    // ── Cadena de filtros HTTP ─────────────────────────────────────────────────

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. CSRF innecesario para APIs stateless
            .csrf(AbstractHttpConfigurer::disable)

            // 2. CORS configurado para Angular
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // 3. Reglas de autorización por ruta
            .authorizeHttpRequests(auth -> auth
                // Autenticación pública
                .requestMatchers("/auth/**").permitAll()
                // SOAP: la seguridad la gestiona el interceptor WS-Security, aquí permitimos pasar
                .requestMatchers("/ws/**").permitAll()
                // Swagger / Actuator (opcional)
                .requestMatchers("/actuator/**").permitAll()
                // Rutas REST protegidas
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN_RECEPCIONISTA")
                .requestMatchers("/api/clientes/**").hasRole("ADMIN_RECEPCIONISTA")
                .requestMatchers("/api/tecnicos/**").hasRole("ADMIN_RECEPCIONISTA")
                .requestMatchers("/api/equipos/**").hasAnyRole("CLIENTE_EMPRESA", "ADMIN_RECEPCIONISTA")
                .requestMatchers("/api/ordenes/**").hasAnyRole("CLIENTE_EMPRESA", "ADMIN_RECEPCIONISTA")
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )

            // 4. Sesión stateless (JWT no usa sesión HTTP)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 5. Proveedor de autenticación DAO (usa UsuarioService + BCrypt)
            .authenticationProvider(authenticationProvider())

            // 6. Filtro JWT antes del filtro estándar de usuario/contraseña
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Beans de autenticación ─────────────────────────────────────────────────

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(usuarioService);  // Compartido
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }


    // ── CORS para Angular ──────────────────────────────────────────────────────

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

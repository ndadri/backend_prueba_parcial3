package com.techservice.controller;

import com.techservice.security.JwtUtil;
import com.techservice.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController — POST /auth/login
 *
 * SRP: responsabilidad única de autenticar y emitir tokens JWT.
 *
 * Flujo:
 *  1. Recibe {username, password} en el body JSON.
 *  2. Delega la autenticación al AuthenticationManager
 *     (que usa UsuarioService internamente).
 *  3. Si el rol es CLIENTE_EMPRESA, genera y retorna el JWT.
 *  4. Si el rol es TECNICO, rechaza (los técnicos usan SOAP).
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioService        usuarioService;
    private final JwtUtil               jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Autenticar con Spring Security (usa UsuarioService + BCrypt)
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(), request.password()));

        } catch (BadCredentialsException ex) {
            log.warn("Intento de login fallido para usuario: {}", request.username());
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas"));
        }

        UserDetails userDetails = usuarioService.loadUserByUsername(request.username());

        // Verificar que el rol sea CLIENTE_EMPRESA o ADMIN_RECEPCIONISTA (TECNICO usa SOAP)
        boolean esAutorizadoRest = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE_EMPRESA")
                        || a.getAuthority().equals("ROLE_ADMIN_RECEPCIONISTA"));

        if (!esAutorizadoRest) {
            log.warn("Usuario '{}' intentó login REST sin un rol permitido", request.username());
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Acceso REST no permitido para su rol. Use el canal SOAP."));
        }

        String token = jwtUtil.generarToken(userDetails);
        log.info("Login exitoso para cliente: {}", request.username());

        return ResponseEntity.ok(Map.of(
                "token",    token,
                "username", userDetails.getUsername(),
                "rol",      jwtUtil.extraerRol(token)
        ));
    }

    // ── DTO de request (Record Java 16+) ──────────────────────────────────────
    public record LoginRequest(String username, String password) {}
}

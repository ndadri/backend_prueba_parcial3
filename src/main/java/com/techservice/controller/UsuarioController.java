package com.techservice.controller;

import com.techservice.entity.Usuario;
import com.techservice.service.UsuarioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * UsuarioController — Endpoint REST para administrar usuarios.
 *
 * Solo accesible para el rol ADMIN_RECEPCIONISTA.
 */
@Slf4j
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    /**
     * Crea un nuevo usuario en el sistema.
     *
     * @param request DTO con los datos del usuario a crear
     * @return el usuario creado sin exponer su contraseña cifrada
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> crearUsuario(@Valid @RequestBody CrearUsuarioRequest request) {
        log.info("Creación de usuario solicitada por admin — username={}, rol={}", 
                request.username(), request.rol());

        try {
            Usuario usuario = usuarioService.crearUsuario(
                    request.username(),
                    request.password(),
                    request.rol()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "id",       usuario.getId(),
                    "username", usuario.getUsername(),
                    "rol",      usuario.getRol()
            ));
        } catch (IllegalArgumentException ex) {
            log.warn("Error al crear usuario: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "error", ex.getMessage()
            ));
        }
    }

    // ── DTO Request ───────────────────────────────────────────────────────────
    public record CrearUsuarioRequest(
            @NotBlank String username,
            @NotBlank String password,
            @NotBlank String rol          // CLIENTE_EMPRESA | TECNICO | ADMIN_RECEPCIONISTA
    ) {}
}

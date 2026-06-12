package com.techservice.controller;

import com.techservice.entity.Equipo;
import com.techservice.service.EquipoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * EquipoController — GET /api/equipos/cliente/{id}
 *
 * SRP: expone solo las operaciones REST sobre equipos industriales.
 * Acceso restringido a rol CLIENTE_EMPRESA mediante JWT.
 */
@Slf4j
@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
public class EquipoController {

    private final EquipoService equipoService;

    /**
     * Retorna todos los equipos pertenecientes al cliente especificado.
     * El JWT debe pertenecer a un usuario con rol CLIENTE_EMPRESA.
     *
     * @param id ID del cliente empresa
     * @return lista de equipos del cliente
     */
    @GetMapping("/cliente/{id}")
    @PreAuthorize("hasRole('CLIENTE_EMPRESA') or hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> obtenerEquiposPorCliente(@PathVariable Long id) {
        log.debug("Consultando equipos para cliente ID={}", id);
        List<Equipo> equipos = equipoService.obtenerEquiposPorCliente(id);

        if (equipos.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "mensaje",  "No se encontraron equipos para el cliente ID=" + id,
                    "equipos",  List.of()
            ));
        }

        return ResponseEntity.ok(equipos.stream().map(e -> Map.of(
                "id",           e.getId(),
                "nombre",       e.getNombre(),
                "modelo",       e.getModelo(),
                "numeroSerie",  e.getNumeroSerie(),
                "ubicacion",    e.getUbicacion()
        )).toList());
    }

    /**
     * Retorna todos los equipos registrados en el sistema.
     * Solo accesible por el rol ADMIN_RECEPCIONISTA.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> obtenerTodosLosEquipos() {
        log.info("Consultando todos los equipos (Admin)");
        List<Equipo> equipos = equipoService.obtenerTodos();
        return ResponseEntity.ok(equipos.stream().map(e -> Map.of(
                "id",           e.getId(),
                "nombre",       e.getNombre(),
                "modelo",       e.getModelo(),
                "numeroSerie",  e.getNumeroSerie(),
                "ubicacion",    e.getUbicacion(),
                "clienteId",    e.getClienteEmpresa().getId(),
                "clienteNombre",e.getClienteEmpresa().getRazonSocial()
        )).toList());
    }

    /**
     * Crea un nuevo equipo industrial asignado a un cliente.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> crearEquipo(@Valid @RequestBody CrearEquipoRequest request) {
        log.info("Creación de equipo solicitada — nombre={}, clienteId={}", 
                request.nombre(), request.clienteId());

        Equipo equipo = equipoService.crearEquipo(
                request.nombre(),
                request.modelo(),
                request.numeroSerie(),
                request.ubicacion(),
                request.clienteId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id",          equipo.getId(),
                "nombre",      equipo.getNombre(),
                "modelo",      equipo.getModelo(),
                "numeroSerie", equipo.getNumeroSerie(),
                "ubicacion",   equipo.getUbicacion(),
                "clienteId",   equipo.getClienteEmpresa().getId()
        ));
    }

    /**
     * Edita un equipo industrial existente.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> editarEquipo(@PathVariable Long id, @Valid @RequestBody CrearEquipoRequest request) {
        log.info("Edición de equipo solicitada — id={}, nombre={}", id, request.nombre());

        Equipo equipo = equipoService.editarEquipo(
                id,
                request.nombre(),
                request.modelo(),
                request.numeroSerie(),
                request.ubicacion(),
                request.clienteId()
        );

        return ResponseEntity.ok(Map.of(
                "id",          equipo.getId(),
                "nombre",      equipo.getNombre(),
                "modelo",      equipo.getModelo(),
                "numeroSerie", equipo.getNumeroSerie(),
                "ubicacion",   equipo.getUbicacion(),
                "clienteId",   equipo.getClienteEmpresa().getId()
        ));
    }

    // ── DTO Request ───────────────────────────────────────────────────────────
    public record CrearEquipoRequest(
            @NotBlank String nombre,
            @NotBlank String modelo,
            @NotBlank String numeroSerie,
            @NotBlank String ubicacion,
            @NotNull  Long   clienteId
    ) {}
}

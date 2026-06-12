package com.techservice.controller;

import com.techservice.entity.OrdenTrabajo;
import com.techservice.service.OrdenTrabajoService;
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
 * OrdenController — POST /api/ordenes
 *
 * SRP: gestiona exclusivamente el canal REST para órdenes de trabajo.
 * La operación "completar orden" se expone únicamente vía SOAP (OrdenEndpoint).
 */
@Slf4j
@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenTrabajoService ordenService;

    /**
     * Crea una nueva orden de trabajo (mantenimiento preventivo o correctivo).
     * Solo accesible por clientes empresariales autenticados con JWT.
     *
     * @param request DTO con los datos de la nueva orden
     * @return orden creada con su ID y estado inicial
     */
    @PostMapping
    @PreAuthorize("hasRole('CLIENTE_EMPRESA') or hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> crearOrden(@Valid @RequestBody CrearOrdenRequest request) {
        log.info("Nueva orden solicitada — tipo={}, equipo={}", request.tipo(), request.equipoId());

        OrdenTrabajo orden = ordenService.crearOrden(
                request.equipoId(),
                request.tecnicoId(),
                request.tipo(),
                request.descripcion(),
                request.prioridad()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(mapearOrden(orden));
    }

    /**
     * Retorna todas las órdenes de trabajo del sistema.
     * Solo accesible por el rol ADMIN_RECEPCIONISTA.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> obtenerTodasLasOrdenes() {
        log.info("Consultando todas las órdenes de trabajo (Admin)");
        List<OrdenTrabajo> ordenes = ordenService.obtenerTodas();
        return ResponseEntity.ok(ordenes.stream().map(this::mapearOrden).toList());
    }

    /**
     * Retorna todas las órdenes pertenecientes a un cliente específico.
     * Accesible por CLIENTE_EMPRESA o ADMIN_RECEPCIONISTA.
     */
    @GetMapping("/cliente/{clienteId}")
    @PreAuthorize("hasRole('CLIENTE_EMPRESA') or hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> obtenerOrdenesPorCliente(@PathVariable Long clienteId) {
        log.info("Consultando órdenes para cliente ID={}", clienteId);
        List<OrdenTrabajo> ordenes = ordenService.obtenerPorCliente(clienteId);
        return ResponseEntity.ok(ordenes.stream().map(this::mapearOrden).toList());
    }

    private Map<String, Object> mapearOrden(OrdenTrabajo orden) {
        return Map.of(
                "id",             orden.getId(),
                "tipo",           orden.getTipo(),
                "descripcion",    orden.getDescripcion(),
                "prioridad",      orden.getPrioridad(),
                "estado",         orden.getEstado(),
                "fechaSolicitud", orden.getFechaSolicitud() != null ? orden.getFechaSolicitud().toString() : "",
                "equipoId",       orden.getEquipo().getId(),
                "tecnicoId",      orden.getTecnico() != null ? orden.getTecnico().getId() : ""
        );
    }

    // ── DTO Request ───────────────────────────────────────────────────────────
    public record CrearOrdenRequest(
            @NotNull  Long   equipoId,
                      Long   tecnicoId,    // Opcional — puede asignarse después
            @NotBlank String tipo,         // PREVENTIVO | CORRECTIVO
            @NotBlank String descripcion,
            @NotBlank String prioridad     // ALTA | MEDIA | BAJA
    ) {}
}

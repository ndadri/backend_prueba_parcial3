package com.techservice.service;

import com.techservice.entity.Equipo;
import com.techservice.entity.OrdenTrabajo;
import com.techservice.entity.Tecnico;
import com.techservice.repository.EquipoRepository;
import com.techservice.repository.OrdenTrabajoRepository;
import com.techservice.repository.TecnicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Órdenes de Trabajo.
 * SRP: gestiona exclusivamente el ciclo de vida de las órdenes.
 *
 * Operaciones:
 * - crearOrden() → usado por POST /ordenes (REST, CLIENTE_EMPRESA)
 * - completarOrden() → usado por completarOrdenRequest (SOAP, TECNICO)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrdenTrabajoService {

    private final OrdenTrabajoRepository ordenRepository;
    private final EquipoRepository equipoRepository;
    private final TecnicoRepository tecnicoRepository;

    // ─── Canal REST ───────────────────────────────────────────────────────────

    /**
     * Crea una nueva orden de trabajo.
     * Solo accesible por usuarios con rol CLIENTE_EMPRESA.
     */
    @Transactional
    public OrdenTrabajo crearOrden(Long equipoId, Long tecnicoId,
            String tipo, String descripcion, String prioridad) {
        Equipo equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new RuntimeException("Equipo no encontrado: " + equipoId));

        OrdenTrabajo orden = new OrdenTrabajo();
        orden.setEquipo(equipo);
        orden.setTipo(tipo);
        orden.setDescripcion(descripcion);
        orden.setPrioridad(prioridad);
        orden.setEstado("PENDIENTE");

        if (tecnicoId != null) {
            Tecnico tecnico = tecnicoRepository.findById(tecnicoId)
                    .orElseThrow(() -> new RuntimeException("Técnico no encontrado: " + tecnicoId));
            orden.setTecnico(tecnico);
        }

        OrdenTrabajo guardada = ordenRepository.save(orden);
        log.info("Orden #{} creada para equipo '{}'", guardada.getId(), equipo.getNombre());
        return guardada;
    }

    // ─── Canal SOAP ───────────────────────────────────────────────────────────

    /**
     * Marca una orden como COMPLETADA.
     * Solo accesible por usuarios con rol TECNICO vía SOAP/JAAS.
     */
    @Transactional
    public OrdenTrabajo completarOrden(Long ordenId) {
        OrdenTrabajo orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada: " + ordenId));

        if ("COMPLETADA".equals(orden.getEstado())) {
            throw new IllegalStateException("La orden #" + ordenId + " ya está completada.");
        }

        orden.setEstado("COMPLETADA");
        OrdenTrabajo actualizada = ordenRepository.save(orden);
        log.info("Orden #{} marcada como COMPLETADA", ordenId);
        return actualizada;
    }

    @Transactional(readOnly = true)
    public List<OrdenTrabajo> obtenerPorCliente(Long clienteId) {
        return ordenRepository.findByEquipoClienteEmpresaId(clienteId);
    }

    /**
     * Retorna todas las órdenes de trabajo del sistema.
     */
    @Transactional(readOnly = true)
    public List<OrdenTrabajo> obtenerTodas() {
        return ordenRepository.findAll();
    }
}

package com.techservice.service;

import com.techservice.entity.Equipo;
import com.techservice.repository.EquipoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Equipos Industriales.
 * SRP: gestiona únicamente las operaciones sobre equipos.
 */
import com.techservice.entity.ClienteEmpresa;
import com.techservice.repository.ClienteEmpresaRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final ClienteEmpresaRepository clienteEmpresaRepository;

    /**
     * Retorna todos los equipos pertenecientes al cliente.
     * Consumido por GET /equipos/cliente/{id} (canal REST, JWT).
     */
    public List<Equipo> obtenerEquiposPorCliente(Long clienteId) {
        log.debug("Buscando equipos para clienteId={}", clienteId);
        return equipoRepository.findByClienteEmpresaId(clienteId);
    }

    public Equipo obtenerPorId(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipo no encontrado: " + id));
    }

    /**
     * Retorna todos los equipos registrados en el sistema.
     */
    public List<Equipo> obtenerTodos() {
        return equipoRepository.findAll();
    }

    /**
     * Crea y guarda un nuevo equipo industrial asociado a un cliente.
     */
    @Transactional
    public Equipo crearEquipo(String nombre, String modelo, String numeroSerie, String ubicacion, Long clienteId) {
        ClienteEmpresa cliente = clienteEmpresaRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado: " + clienteId));

        Equipo equipo = new Equipo();
        equipo.setNombre(nombre);
        equipo.setModelo(modelo);
        equipo.setNumeroSerie(numeroSerie);
        equipo.setUbicacion(ubicacion);
        equipo.setClienteEmpresa(cliente);
        return equipoRepository.save(equipo);
    }

    /**
     * Edita y guarda un equipo industrial existente.
     */
    @Transactional
    public Equipo editarEquipo(Long id, String nombre, String modelo, String numeroSerie, String ubicacion, Long clienteId) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipo no encontrado: " + id));
        ClienteEmpresa cliente = clienteEmpresaRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado: " + clienteId));

        equipo.setNombre(nombre);
        equipo.setModelo(modelo);
        equipo.setNumeroSerie(numeroSerie);
        equipo.setUbicacion(ubicacion);
        equipo.setClienteEmpresa(cliente);
        return equipoRepository.save(equipo);
    }
}

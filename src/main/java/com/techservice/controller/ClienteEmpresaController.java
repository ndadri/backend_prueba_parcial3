package com.techservice.controller;

import com.techservice.entity.ClienteEmpresa;
import com.techservice.repository.ClienteEmpresaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ClienteEmpresaController — Endpoint REST para consultar clientes de la empresa.
 *
 * Solo accesible para el rol ADMIN_RECEPCIONISTA.
 */
@Slf4j
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteEmpresaController {

    private final ClienteEmpresaRepository clienteRepository;

    /**
     * Retorna todos los clientes registrados.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> obtenerTodos() {
        log.info("Consultando todos los clientes (Admin)");
        List<ClienteEmpresa> clientes = clienteRepository.findAll();
        return ResponseEntity.ok(clientes);
    }
}

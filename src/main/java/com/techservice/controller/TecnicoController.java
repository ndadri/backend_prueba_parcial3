package com.techservice.controller;

import com.techservice.entity.Tecnico;
import com.techservice.repository.TecnicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * TecnicoController — Endpoint REST para consultar los técnicos de campo.
 *
 * Solo accesible para el rol ADMIN_RECEPCIONISTA.
 */
@Slf4j
@RestController
@RequestMapping("/api/tecnicos")
@RequiredArgsConstructor
public class TecnicoController {

    private final TecnicoRepository tecnicoRepository;

    /**
     * Retorna todos los técnicos registrados.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN_RECEPCIONISTA')")
    public ResponseEntity<?> obtenerTodos() {
        log.info("Consultando todos los técnicos (Admin)");
        List<Tecnico> tecnicos = tecnicoRepository.findAll();
        return ResponseEntity.ok(tecnicos);
    }
}

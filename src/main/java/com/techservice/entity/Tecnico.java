package com.techservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Técnico de campo. Autenticado vía SOAP/JAAS con rol TECNICO.
 */
@Entity
@Table(name = "tecnico")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String especialidad;

    @Column(name = "nivel_certificacion", nullable = false, length = 50)
    private String nivelCertificacion;  // JUNIOR | SENIOR | MASTER

    @Column(nullable = false)
    private Boolean disponible = true;
}

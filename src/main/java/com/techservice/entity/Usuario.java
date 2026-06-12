package com.techservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Entidad Usuario — base compartida para autenticación REST (JWT) y SOAP (JAAS).
 * El UsuarioService usa esta entidad para validar credenciales en ambos canales.
 */
@Entity
@Table(name = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;  // Hash BCrypt almacenado en BD

    @Column(nullable = false, length = 50)
    private String rol;       // CLIENTE_EMPRESA | TECNICO
}

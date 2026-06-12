package com.techservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Cliente Empresarial. Autenticado vía REST (JWT) con rol CLIENTE_EMPRESA.
 */
@Entity
@Table(name = "cliente_empresa")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteEmpresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "razon_social", nullable = false, length = 200)
    private String razonSocial;

    @Column(nullable = false, unique = true, length = 20)
    private String ruc;

    @Column(nullable = false, length = 150)
    private String contacto;

    @Column(nullable = false, unique = true, length = 200)
    private String email;

    @Column(name = "sector_industrial", nullable = false, length = 100)
    private String sectorIndustrial;

    @OneToMany(mappedBy = "clienteEmpresa", fetch = FetchType.LAZY)
    private List<Equipo> equipos;
}

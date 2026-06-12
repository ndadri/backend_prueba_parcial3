package com.techservice.repository;

import com.techservice.entity.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Long> {
    List<OrdenTrabajo> findByEquipoClienteEmpresaId(Long clienteId);
    List<OrdenTrabajo> findByTecnicoId(Long tecnicoId);
    List<OrdenTrabajo> findByEstado(String estado);
}

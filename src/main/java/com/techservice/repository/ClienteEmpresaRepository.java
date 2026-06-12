package com.techservice.repository;

import com.techservice.entity.ClienteEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteEmpresaRepository extends JpaRepository<ClienteEmpresa, Long> {
    Optional<ClienteEmpresa> findByRuc(String ruc);
    Optional<ClienteEmpresa> findByEmail(String email);
}

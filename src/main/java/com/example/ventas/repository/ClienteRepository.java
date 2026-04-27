package com.example.ventas.repository;

import com.example.ventas.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByNroDocumento(String nroDocumento);
    boolean existsByEmail(String email);
}

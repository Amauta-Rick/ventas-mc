package com.example.ventas.service;

import com.example.ventas.dto.ClienteRequest;
import com.example.ventas.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClienteService {
    Page<Cliente> findAll(Pageable pageable);
    Cliente findById(Long id);
    Cliente save(ClienteRequest request);
    Cliente update(Long id, ClienteRequest request);
    void delete(Long id);
}

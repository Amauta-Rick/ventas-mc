package com.example.ventas.service.impl;

import com.example.ventas.dto.ClienteRequest;
import com.example.ventas.entity.Cliente;
import com.example.ventas.exception.ResourceNotFoundException;
import com.example.ventas.repository.ClienteRepository;
import com.example.ventas.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Cliente> findAll(Pageable pageable) {
        return clienteRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente findById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));
    }

    @Override
    @Transactional
    public Cliente save(ClienteRequest request) {
        if (clienteRepository.existsByNroDocumento(request.getNroDocumento())) {
            throw new IllegalArgumentException("Ya existe un cliente con el documento: " + request.getNroDocumento());
        }
        if (clienteRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Ya existe un cliente con el email: " + request.getEmail());
        }
        Cliente cliente = Cliente.builder()
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .nroDocumento(request.getNroDocumento())
                .email(request.getEmail())
                .build();
        return clienteRepository.save(cliente);
    }

    @Override
    @Transactional
    public Cliente update(Long id, ClienteRequest request) {
        Cliente cliente = findById(id);
        cliente.setNombres(request.getNombres());
        cliente.setApellidos(request.getApellidos());
        cliente.setNroDocumento(request.getNroDocumento());
        cliente.setEmail(request.getEmail());
        return clienteRepository.save(cliente);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Cliente cliente = findById(id);
        clienteRepository.delete(cliente);
    }
}

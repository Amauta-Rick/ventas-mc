package com.example.ventas.service.impl;

import com.example.ventas.dto.ProductoRequest;
import com.example.ventas.entity.Cliente;
import com.example.ventas.entity.Producto;
import com.example.ventas.exception.ResourceNotFoundException;
import com.example.ventas.repository.ProductoRepository;
import com.example.ventas.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Override
    @Transactional
    public Producto save(ProductoRequest request) {
        Producto producto = Producto.builder()
                .descripcion(request.getDescripcion())
                .cantidad(request.getCantidad())
                .estado(request.getEstado())
                .build();
        return productoRepository.save(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public Producto findById(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
    }
}

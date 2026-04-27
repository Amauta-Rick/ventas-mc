package com.example.ventas.service;

import com.example.ventas.dto.ProductoRequest;
import com.example.ventas.entity.Cliente;
import com.example.ventas.entity.Producto;

public interface ProductoService {
    Producto save(ProductoRequest request);
    Producto findById(Integer id);
}

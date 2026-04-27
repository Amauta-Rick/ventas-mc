package com.example.ventas.service;

import com.example.ventas.dto.DetalleVentaRequest;
import com.example.ventas.entity.DetalleVenta;

public interface DetalleVentaService {
    DetalleVenta save(DetalleVentaRequest request);
}

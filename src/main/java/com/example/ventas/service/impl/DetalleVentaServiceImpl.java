package com.example.ventas.service.impl;

import com.example.ventas.dto.DetalleVentaRequest;
import com.example.ventas.entity.DetalleVenta;
import com.example.ventas.entity.Producto;
import com.example.ventas.entity.Venta;
import com.example.ventas.exception.ResourceNotFoundException;
import com.example.ventas.repository.DetalleVentaRepository;
import com.example.ventas.repository.ProductoRepository;
import com.example.ventas.repository.VentaRepository;
import com.example.ventas.service.DetalleVentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DetalleVentaServiceImpl implements DetalleVentaService {

    private final DetalleVentaRepository detalleVentaRepository;
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;

    @Override
    @Transactional
    public DetalleVenta save(DetalleVentaRequest request) {
        Venta venta = ventaRepository.findById(request.getIdVenta())
                .orElseThrow(() -> new ResourceNotFoundException("Venta", "id", request.getIdVenta()));
        Producto producto = productoRepository.findById(request.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", request.getIdProducto()));

        DetalleVenta detalle = DetalleVenta.builder()
                .cantidad(request.getCantidad())
                .precio(request.getPrecio())
                .subTotal(request.getCantidad() * request.getPrecio())
                .venta(venta)
                .producto(producto)
                .build();

        return detalleVentaRepository.save(detalle);
    }
}

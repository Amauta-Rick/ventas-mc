package com.example.ventas.controller;

import com.example.ventas.dto.DetalleVentaRequest;
import com.example.ventas.entity.DetalleVenta;
import com.example.ventas.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/detalles")
@RequiredArgsConstructor
@Tag(name = "Detalle Ventas", description = "API para la gestión de detalles de venta")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;

    @PostMapping
    @Operation(summary = "Registrar detalle de venta")
    public ResponseEntity<DetalleVenta> create(@Valid @RequestBody DetalleVentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(detalleVentaService.save(request));
    }
}

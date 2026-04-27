package com.example.ventas.controller;

import com.example.ventas.dto.BoletaResponseDTO;
import com.example.ventas.dto.VentaRequest;
import com.example.ventas.entity.Venta;
import com.example.ventas.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
@Tag(name = "Ventas", description = "API para la gestión de ventas y boletas")
public class VentaController {

    private final VentaService ventaService;

    @PostMapping
    @Operation(summary = "Registrar nueva venta")
    public ResponseEntity<Venta> create(@Valid @RequestBody VentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.save(request));
    }

    @GetMapping("/boleta/{idCliente}")
    @Operation(summary = "Obtener boleta de venta de un cliente (Usa stored procedure)")
    public ResponseEntity<BoletaResponseDTO.BoletaDTO> getBoleta(@PathVariable Long idCliente) {
        return ResponseEntity.ok(ventaService.getBoletaByCliente(idCliente));
    }
}

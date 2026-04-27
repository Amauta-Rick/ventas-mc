package com.example.ventas.service;

import com.example.ventas.dto.VentaRequest;
import com.example.ventas.dto.BoletaResponseDTO;
import com.example.ventas.entity.Venta;

public interface VentaService {
    Venta save(VentaRequest request);
    BoletaResponseDTO.BoletaDTO getBoletaByCliente(Long idCliente);
}

package com.example.ventas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

// ===================== Cliente DTOs =====================

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class ClienteRequestDTO {
    private String nombres;
    private String apellidos;
    private String nroDocumento;
    private String email;
}

// ===================== Boleta DTOs =====================

public class BoletaResponseDTO {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class BoletaDTO {
        private Long idCliente;
        private String nombres;
        private String apellidos;
        private String nroDocumento;
        private String email;
        private List<VentaDTO> ventas;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class VentaDTO {
        private Long idVenta;
        private Date fecha;
        private String serie;
        private String numero;
        private Double total;
        private List<DetalleDTO> detalles;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DetalleDTO {
        private Long idDetalle;
        private String descripcionProducto;
        private Integer cantidad;
        private Double precio;
        private Double subTotal;
    }
}

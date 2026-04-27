package com.example.ventas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class VentaRequest {

    @NotNull(message = "La fecha es obligatoria")
    private Date fecha;

    @NotNull(message = "La serie es obligatoria")
    private String serie;

    @NotNull(message = "El número es obligatorio")
    private String numero;

    @NotNull(message = "El id del cliente es obligatorio")
    private Long idCliente;

    @Valid
    private List<DetalleVentaRequest> detalles;
}

package com.example.ventas.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ClienteRequest {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombres;

    @NotBlank(message = "El apellido es obligatorio")
    private String apellidos;

    @NotBlank(message = "El número de documento es obligatorio")
    private String nroDocumento;

    @Email(message = "El email no es válido")
    @NotBlank(message = "El email es obligatorio")
    private String email;
}

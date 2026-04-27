package com.example.ventas.controller;

import com.example.ventas.dto.ClienteRequest;
import com.example.ventas.entity.Cliente;
import com.example.ventas.exception.GlobalExceptionHandler;
import com.example.ventas.exception.ResourceNotFoundException;
import com.example.ventas.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteController Tests")
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Cliente clienteEjemplo;
    private ClienteRequest clienteRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clienteController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        objectMapper = new ObjectMapper();

        clienteEjemplo = Cliente.builder()
                .idCliente(1L)
                .nombres("Juan")
                .apellidos("Pérez")
                .nroDocumento("12345678")
                .email("juan@example.com")
                .build();

        clienteRequest = new ClienteRequest();
        clienteRequest.setNombres("Juan");
        clienteRequest.setApellidos("Pérez");
        clienteRequest.setNroDocumento("12345678");
        clienteRequest.setEmail("juan@example.com");
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - debe retornar cliente existente")
    void findById_debeRetornarCliente() throws Exception {
        when(clienteService.findById(1L)).thenReturn(clienteEjemplo);

        mockMvc.perform(get("/api/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCliente").value(1))
                .andExpect(jsonPath("$.nombres").value("Juan"));
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - debe retornar 404 si no existe")
    void findById_debeRetornar404SiNoExiste() throws Exception {
        when(clienteService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Cliente", "id", 99L));

        mockMvc.perform(get("/api/clientes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/clientes - debe crear cliente y retornar 201")
    void create_debeCrearClienteYRetornar201() throws Exception {
        when(clienteService.save(any(ClienteRequest.class))).thenReturn(clienteEjemplo);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombres").value("Juan"));
    }

    @Test
    @DisplayName("POST /api/clientes - debe retornar 400 si datos inválidos")
    void create_debeRetornar400SiDatosInvalidos() throws Exception {
        ClienteRequest requestInvalido = new ClienteRequest();
        // campos vacíos -> violación de @NotBlank

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/clientes/{id} - debe actualizar cliente")
    void update_debeActualizarCliente() throws Exception {
        Cliente actualizado = Cliente.builder()
                .idCliente(1L)
                .nombres("Juan Actualizado")
                .apellidos("Pérez")
                .nroDocumento("12345678")
                .email("juan@example.com")
                .build();
        when(clienteService.update(eq(1L), any(ClienteRequest.class))).thenReturn(actualizado);

        mockMvc.perform(put("/api/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("Juan Actualizado"));
    }

    @Test
    @DisplayName("DELETE /api/clientes/{id} - debe retornar 204")
    void delete_debeRetornar204() throws Exception {
        doNothing().when(clienteService).delete(1L);

        mockMvc.perform(delete("/api/clientes/1"))
                .andExpect(status().isNoContent());

        verify(clienteService, times(1)).delete(1L);
    }
}

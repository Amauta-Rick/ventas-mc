package com.example.ventas.service;

import com.example.ventas.dto.ClienteRequest;
import com.example.ventas.entity.Cliente;
import com.example.ventas.exception.ResourceNotFoundException;
import com.example.ventas.repository.ClienteRepository;
import com.example.ventas.service.impl.ClienteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteServiceImpl Tests")
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente clienteEjemplo;
    private ClienteRequest clienteRequest;

    @BeforeEach
    void setUp() {
        clienteEjemplo = Cliente.builder()
                .idCliente(1L)
                .nombres("María")
                .apellidos("García")
                .nroDocumento("87654321")
                .email("maria@example.com")
                .build();

        clienteRequest = new ClienteRequest();
        clienteRequest.setNombres("María");
        clienteRequest.setApellidos("García");
        clienteRequest.setNroDocumento("87654321");
        clienteRequest.setEmail("maria@example.com");
    }

    @Test
    @DisplayName("findAll - debe retornar página de clientes")
    void findAll_debeRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Cliente> page = new PageImpl<>(List.of(clienteEjemplo));
        when(clienteRepository.findAll(pageable)).thenReturn(page);

        Page<Cliente> result = clienteService.findAll(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getNombres()).isEqualTo("María");
        verify(clienteRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("findById - debe retornar cliente cuando existe")
    void findById_debeRetornarClienteCuandoExiste() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteEjemplo));

        Cliente result = clienteService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getIdCliente()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("maria@example.com");
    }

    @Test
    @DisplayName("findById - debe lanzar excepción cuando no existe")
    void findById_debeLanzarExcepcionCuandoNoExiste() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cliente");
    }

    @Test
    @DisplayName("save - debe guardar y retornar cliente nuevo")
    void save_debeGuardarCliente() {
        when(clienteRepository.existsByNroDocumento("87654321")).thenReturn(false);
        when(clienteRepository.existsByEmail("maria@example.com")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteEjemplo);

        Cliente result = clienteService.save(clienteRequest);

        assertThat(result).isNotNull();
        assertThat(result.getNombres()).isEqualTo("María");
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("save - debe lanzar excepción si documento ya existe")
    void save_debeLanzarExcepcionSiDocumentoYaExiste() {
        when(clienteRepository.existsByNroDocumento("87654321")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.save(clienteRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("documento");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("save - debe lanzar excepción si email ya existe")
    void save_debeLanzarExcepcionSiEmailYaExiste() {
        when(clienteRepository.existsByNroDocumento(any())).thenReturn(false);
        when(clienteRepository.existsByEmail("maria@example.com")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.save(clienteRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    @Test
    @DisplayName("update - debe actualizar campos del cliente")
    void update_debeActualizarCliente() {
        ClienteRequest updateRequest = new ClienteRequest();
        updateRequest.setNombres("María Editada");
        updateRequest.setApellidos("García");
        updateRequest.setNroDocumento("87654321");
        updateRequest.setEmail("maria_new@example.com");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteEjemplo));
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente result = clienteService.update(1L, updateRequest);

        assertThat(result.getNombres()).isEqualTo("María Editada");
        assertThat(result.getEmail()).isEqualTo("maria_new@example.com");
    }

    @Test
    @DisplayName("delete - debe eliminar cliente existente")
    void delete_debeEliminarCliente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteEjemplo));
        doNothing().when(clienteRepository).delete(clienteEjemplo);

        assertThatCode(() -> clienteService.delete(1L)).doesNotThrowAnyException();

        verify(clienteRepository, times(1)).delete(clienteEjemplo);
    }

    @Test
    @DisplayName("delete - debe lanzar excepción si cliente no existe")
    void delete_debeLanzarExcepcionSiNoExiste() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).delete(any());
    }
}

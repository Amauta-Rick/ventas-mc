package com.example.ventas.service.impl;

import com.example.ventas.dto.BoletaResponseDTO;
import com.example.ventas.dto.VentaRequest;
import com.example.ventas.entity.Cliente;
import com.example.ventas.entity.DetalleVenta;
import com.example.ventas.entity.Producto;
import com.example.ventas.entity.Venta;
import com.example.ventas.exception.ResourceNotFoundException;
import com.example.ventas.repository.ClienteRepository;
import com.example.ventas.repository.DetalleVentaRepository;
import com.example.ventas.repository.ProductoRepository;
import com.example.ventas.repository.VentaRepository;
import com.example.ventas.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public Venta save(VentaRequest request) {
        Cliente cliente = clienteRepository.findById(request.getIdCliente())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", request.getIdCliente()));

        double total = 0.0;
        List<DetalleVenta> detalles = new ArrayList<>();

        if (request.getDetalles() != null) {
            for (var d : request.getDetalles()) {
                Producto producto = productoRepository.findById(d.getIdProducto())
                        .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", d.getIdProducto()));
                double sub = d.getCantidad() * d.getPrecio();
                total += sub;
                detalles.add(DetalleVenta.builder()
                        .cantidad(d.getCantidad())
                        .precio(d.getPrecio())
                        .subTotal(sub)
                        .producto(producto)
                        .build());
            }
        }

        Venta venta = Venta.builder()
                .fecha(request.getFecha())
                .serie(request.getSerie())
                .numero(request.getNumero())
                .total(total)
                .cliente(cliente)
                .build();

        venta = ventaRepository.save(venta);

        for (DetalleVenta d : detalles) {
            d.setVenta(venta);
            detalleVentaRepository.save(d);
        }

        return venta;
    }

    @Override
    @Transactional(readOnly = true)
    public BoletaResponseDTO.BoletaDTO getBoletaByCliente(Long idCliente) {

        String sql = "CALL GetBoletaByCliente(?)";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, idCliente);

        if (rows.isEmpty()) {
            throw new ResourceNotFoundException("Cliente", "id", idCliente);
        }

        // Map first row for client data
        Map<String, Object> first = rows.get(0);
        BoletaResponseDTO.BoletaDTO boleta = BoletaResponseDTO.BoletaDTO.builder()
                .idCliente(toLong(first.get("id_cliente")))
                .nombres((String) first.get("nombres"))
                .apellidos((String) first.get("apellidos"))
                .nroDocumento((String) first.get("nro_documento"))
                .email((String) first.get("email"))
                .ventas(new ArrayList<>())
                .build();


        Map<Long, BoletaResponseDTO.VentaDTO> ventaMap = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Long idVenta = toLong(row.get("id_venta"));
            ventaMap.computeIfAbsent(idVenta, k -> BoletaResponseDTO.VentaDTO.builder()
                    .idVenta(idVenta)
                    .fecha((Date) row.get("fecha"))
                    .serie((String) row.get("serie"))
                    .numero((String) row.get("numero"))
                    .total(toDouble(row.get("total")))
                    .detalles(new ArrayList<>())
                    .build());

            BoletaResponseDTO.DetalleDTO detalle = BoletaResponseDTO.DetalleDTO.builder()
                    .idDetalle(toLong(row.get("id_detalle")))
                    .descripcionProducto((String) row.get("descripcion"))
                    .cantidad(toInt(row.get("cantidad_detalle")))
                    .precio(toDouble(row.get("precio")))
                    .subTotal(toDouble(row.get("sub_total")))
                    .build();

            ventaMap.get(idVenta).getDetalles().add(detalle);
        }

        boleta.setVentas(new ArrayList<>(ventaMap.values()));
        return boleta;
    }

    private Long toLong(Object o) {
        if (o == null) return null;
        if (o instanceof Long l) return l;
        return ((Number) o).longValue();
    }

    private Double toDouble(Object o) {
        if (o == null) return null;
        if (o instanceof Double d) return d;
        return ((Number) o).doubleValue();
    }

    private Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Integer i) return i;
        return ((Number) o).intValue();
    }
}

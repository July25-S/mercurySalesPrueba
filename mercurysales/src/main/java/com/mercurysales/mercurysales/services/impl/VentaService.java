package com.mercurysales.mercurysales.services.impl;

import com.mercurysales.mercurysales.dto.VentaDetalleRequest;
import com.mercurysales.mercurysales.dto.VentaDetalleResponse;
import com.mercurysales.mercurysales.dto.VentaRequest;
import com.mercurysales.mercurysales.dto.VentaResponse;
import com.mercurysales.mercurysales.entity.Producto;
import com.mercurysales.mercurysales.entity.Vendedor;
import com.mercurysales.mercurysales.entity.Venta;
import com.mercurysales.mercurysales.entity.VentaDetalle;
import com.mercurysales.mercurysales.exception.GlobalExceptionHandler;
import com.mercurysales.mercurysales.exception.ResourceNotFoundException;
import com.mercurysales.mercurysales.repository.ProductoRepository;
import com.mercurysales.mercurysales.repository.VendedorRepository;
import com.mercurysales.mercurysales.repository.VentaDetalleRepository;
import com.mercurysales.mercurysales.repository.VentaRepository;
import com.mercurysales.mercurysales.services.VentaIdao;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VentaService implements VentaIdao {

    private final VentaRepository ventaRepository;
    private final VentaDetalleRepository ventaDetalleRepository;
    private final ProductoRepository productoRepository;
    private final VendedorRepository vendedorRepository;

    public VentaService(VentaRepository ventaRepository,
                            VentaDetalleRepository ventaDetalleRepository,
                            ProductoRepository productoRepository,
                            VendedorRepository vendedorRepository) {
        this.ventaRepository = ventaRepository;
        this.ventaDetalleRepository = ventaDetalleRepository;
        this.productoRepository = productoRepository;
        this.vendedorRepository = vendedorRepository;
    }

    @Override
    @Transactional
    public VentaResponse create(VentaRequest request) {
        log.debug("Creando venta con request: {}", request);
        Vendedor vendedor = vendedorRepository.findById(request.getVendedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con id: " + request.getVendedorId()));

        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new GlobalExceptionHandler.BusinessException("La venta debe contener al menos un detalle");
        }

        Map<Long, Producto> productosCache = new HashMap<>();
        List<VentaDetalle> detallesPersistir = new ArrayList<>();
        BigDecimal totalCalculado = BigDecimal.ZERO;

        for (VentaDetalleRequest detReq : request.getDetalles()) {
            if (detReq.getCantidad() == null || detReq.getCantidad() < 1) {
                throw new GlobalExceptionHandler.BusinessException("Cantidad inválida para producto id: " + detReq.getProductoId());
            }

            Producto producto = productoRepository.findById(detReq.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + detReq.getProductoId()));

            // validar stock
            if (producto.getStock() == null || producto.getStock() < detReq.getCantidad()) {
                throw new GlobalExceptionHandler.BusinessException("Stock insuficiente para producto id: " + producto.getId());
            }

            // validar precio opcional: si frontend envía precio, podemos comparar
            BigDecimal precioUnitarioDb = producto.getPrecio();
            if (detReq.getPrecio() != null && detReq.getPrecio().compareTo(precioUnitarioDb) != 0) {
                log.warn("Precio enviado ({}) difiere del precio DB ({}) para producto {}", detReq.getPrecio(), precioUnitarioDb, producto.getId());
            }

            BigDecimal precioUnitario = precioUnitarioDb;
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(detReq.getCantidad()));

            producto.setStock(producto.getStock() - detReq.getCantidad());
            productosCache.put(producto.getId(), producto); // para guardar luego

            VentaDetalle detalle = VentaDetalle.builder()
                    .producto(producto)
                    .cantidad(detReq.getCantidad())
                    .precioUnitario(precioUnitario)
                    .subtotal(subtotal)
                    .build();

            detallesPersistir.add(detalle);
            totalCalculado = totalCalculado.add(subtotal);
        }

        if (request.getTotal() == null) {
            throw new GlobalExceptionHandler.BusinessException("Total de la venta es obligatorio");
        }
        if (totalCalculado.compareTo(request.getTotal()) != 0) {
            log.warn("Total calculado ({}) != total enviado ({}) - usaremos total calculado", totalCalculado, request.getTotal());
        }

        // 5. Crear entidad Venta y persistir (venta + detalles) dentro de la misma transacción
        Venta venta = Venta.builder()
                .vendedor(vendedor)
                .cliente(request.getCliente())
                .total(totalCalculado)
                .fecha(request.getFecha() == null ? null : request.getFecha())
                .build();

        Venta savedVenta = ventaRepository.save(venta);

        // Asociar venta a cada detalle y persistir
        for (VentaDetalle detalle : detallesPersistir) {
            detalle.setVenta(savedVenta);
        }
        ventaDetalleRepository.saveAll(detallesPersistir);

        // Actualizar productos en BD (stock actualizado)
        productoRepository.saveAll(productosCache.values());

        // Preparar respuesta DTO
        savedVenta.setDetalles(detallesPersistir);
        return toResponse(savedVenta);
    }

    @Override
    @Transactional
    public VentaResponse getById(Long id) {
        Venta v = ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id: " + id));
        return toResponse(v);
    }

    @Override
    @Transactional
    public Page<VentaResponse> getAll(Pageable pageable) {
        return ventaRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!ventaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Venta no encontrada con id: " + id);
        }
        ventaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Page<VentaResponse> getByVendedor(Long vendedorId, Pageable pageable) {
        Page<Venta> page = ventaRepository.findAll(pageable); // mejora: filtrar por vendedor si lo deseas
        return page.map(this::toResponse);
    }

    private VentaResponse toResponse(Venta v) {
        List<VentaDetalleResponse> detalles = Optional.ofNullable(v.getDetalles())
                .orElse(Collections.emptyList())
                .stream()
                .map(d -> VentaDetalleResponse.builder()
                        .id(d.getId())
                        .productoId(d.getProducto().getId())
                        .productoNombre(d.getProducto().getNombre())
                        .cantidad(d.getCantidad())
                        .precioUnitario(d.getPrecioUnitario())
                        .subtotal(d.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        String vendedorNombre = v.getVendedor() != null ? v.getVendedor().getNombre() : null;

        return VentaResponse.builder()
                .id(v.getId())
                .vendedorId(v.getVendedor() != null ? v.getVendedor().getId() : null)
                .vendedorNombre(vendedorNombre)
                .cliente(v.getCliente())
                .total(v.getTotal())
                .fecha(v.getFecha())
                .detalles(detalles)
                .build();
    }
}

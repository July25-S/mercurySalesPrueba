package com.mercurysales.mercurysales.services.impl;

import com.mercurysales.mercurysales.services.ProductIdao;
import com.mercurysales.mercurysales.dto.*;
import com.mercurysales.mercurysales.entity.Producto;
import com.mercurysales.mercurysales.exception.ResourceNotFoundException;
import com.mercurysales.mercurysales.repository.ProductoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService implements ProductIdao<ProductoResponse, Long> {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }


    @Transactional
    public Page<ProductoResponse> getAll(int page, int size) {
        return productoRepository.findAll(PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> getAll() {
        return productoRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public ProductoResponse getById(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        return toResponse(p);
    }


    @Transactional
    public ProductoResponse create(ProductoRequest request) {
        Producto p = Producto.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .build();
        Producto saved = productoRepository.save(p);
        return toResponse(saved);
    }


    @Transactional
    public ProductoResponse update(Long id, ProductoRequest request) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        p.setNombre(request.getNombre());
        p.setDescripcion(request.getDescripcion());
        p.setPrecio(request.getPrecio());
        p.setStock(request.getStock());
        Producto updated = productoRepository.save(p);
        return toResponse(updated);
    }


    @Transactional
    public void delete(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto no encontrado con id: " + id);
        }
        productoRepository.deleteById(id);
    }

    private ProductoResponse toResponse(Producto p) {
        return ProductoResponse.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .precio(p.getPrecio())
                .stock(p.getStock())
                .createdAt(p.getCreatedAt())
                .build();
    }

}

package com.mercurysales.mercurysales.services.impl;

import com.mercurysales.mercurysales.dto.VendedorRequest;
import com.mercurysales.mercurysales.dto.VendedorResponse;
import com.mercurysales.mercurysales.entity.Vendedor;
import com.mercurysales.mercurysales.exception.ResourceNotFoundException;
import com.mercurysales.mercurysales.repository.VendedorRepository;
import com.mercurysales.mercurysales.services.VendedorIdao;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class VendedorService implements VendedorIdao<VendedorResponse, Long> {

    private final VendedorRepository vendedorRepository;

    public VendedorService(VendedorRepository vendedorRepository) {
        this.vendedorRepository = vendedorRepository;
    }

    @Override
    @Transactional
    public Page<VendedorResponse> getAll(Pageable pageable) {
        return vendedorRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public VendedorResponse getById(Long id) {
        Vendedor v = vendedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con id: " + id));
        return toResponse(v);
    }

    @Override
    @Transactional
    public VendedorResponse create(VendedorRequest request) {
        if (request.getEmail() != null && vendedorRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Ya existe un vendedor con ese email");
        }

        Vendedor v = Vendedor.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .telefono(request.getTelefono())
                .build();

        Vendedor saved = vendedorRepository.save(v);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public VendedorResponse update(Long id, VendedorRequest request) {
        Vendedor v = vendedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con id: " + id));

        if (request.getEmail() != null && !request.getEmail().equals(v.getEmail())) {
            if (vendedorRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("El email ya está en uso por otro vendedor");
            }
            v.setEmail(request.getEmail());
        }

        v.setNombre(request.getNombre());
        v.setTelefono(request.getTelefono());

        Vendedor updated = vendedorRepository.save(v);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!vendedorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vendedor no encontrado con id: " + id);
        }
        vendedorRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VendedorResponse getByEmail(String email) {
        Vendedor v = vendedorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con email: " + email));
        return toResponse(v);
    }

    private VendedorResponse toResponse(Vendedor v) {
        return VendedorResponse.builder()
                .id(v.getId())
                .nombre(v.getNombre())
                .email(v.getEmail())
                .telefono(v.getTelefono())
                .build();
    }


}

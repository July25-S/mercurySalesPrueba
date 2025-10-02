package com.mercurysales.mercurysales.services;

import com.mercurysales.mercurysales.dto.ProductoRequest;
import com.mercurysales.mercurysales.dto.VendedorRequest;
import com.mercurysales.mercurysales.dto.VendedorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface VendedorIdao <T,ID> {
    Page<VendedorResponse> getAll(Pageable pageable);
    VendedorResponse getById(Long id);
    VendedorResponse create(VendedorRequest request);
    VendedorResponse update(Long id, VendedorRequest request);
    void delete(Long id);
    VendedorResponse getByEmail(String email);
}

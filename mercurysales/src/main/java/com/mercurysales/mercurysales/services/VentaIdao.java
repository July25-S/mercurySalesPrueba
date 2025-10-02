package com.mercurysales.mercurysales.services;

import com.mercurysales.mercurysales.dto.VentaRequest;
import com.mercurysales.mercurysales.dto.VentaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VentaIdao {
    VentaResponse create(VentaRequest request);
    VentaResponse getById(Long id);
    Page<VentaResponse> getAll(Pageable pageable);
    void delete(Long id);
    Page<VentaResponse> getByVendedor(Long vendedorId, Pageable pageable);
}

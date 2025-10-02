package com.mercurysales.mercurysales.services;

import com.mercurysales.mercurysales.dto.ProductoRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductIdao<T,ID>{

    List<T> getAll();
    Page<T> getAll(int page, int size);
    public T getById(Long id);
    public T create(ProductoRequest request);
    public T update(Long id, ProductoRequest request);
    void delete(Long id);

}

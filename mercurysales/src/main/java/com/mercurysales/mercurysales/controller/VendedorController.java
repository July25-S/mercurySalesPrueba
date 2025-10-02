package com.mercurysales.mercurysales.controller;


import com.mercurysales.mercurysales.dto.VendedorRequest;
import com.mercurysales.mercurysales.dto.VendedorResponse;
import com.mercurysales.mercurysales.services.impl.VendedorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendedores")
@CrossOrigin
public class VendedorController {

    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    @GetMapping
    public ResponseEntity<Page<VendedorResponse>> getAll(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(vendedorService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendedorResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.getById(id));
    }

    @GetMapping("/by-email")
    public ResponseEntity<VendedorResponse> getByEmail(@RequestParam String email) {
        return ResponseEntity.ok(vendedorService.getByEmail(email));
    }

    @PostMapping
    public ResponseEntity<VendedorResponse> create(@Valid @RequestBody VendedorRequest request) {
        VendedorResponse created = vendedorService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VendedorResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody VendedorRequest request) {
        return ResponseEntity.ok(vendedorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vendedorService.delete(id);
        return ResponseEntity.noContent().build();
    }

}

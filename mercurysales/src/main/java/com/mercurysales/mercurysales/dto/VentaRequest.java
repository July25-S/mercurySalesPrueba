package com.mercurysales.mercurysales.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VentaRequest {
    private LocalDateTime fecha; // opcional: si null, se pone ahora

    @Size(max = 150)
    private String cliente;

    @NotNull
    private Long vendedorId;

    @NotNull
    private BigDecimal total;

    @NotNull
    private List<VentaDetalleRequest> detalles;
}

package com.mercurysales.mercurysales.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VentaResponse {
    private Long id;
    private Long vendedorId;
    private String vendedorNombre;
    private String cliente;
    private BigDecimal total;
    private LocalDateTime fecha;
    private List<VentaDetalleResponse> detalles;

}
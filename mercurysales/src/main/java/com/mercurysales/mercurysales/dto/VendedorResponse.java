package com.mercurysales.mercurysales.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendedorResponse {
    private Long id;
    private String nombre;
    private String email;
    private String telefono;
}

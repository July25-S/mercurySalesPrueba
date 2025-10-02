package com.mercurysales.mercurysales.dto;


import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendedorRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    @Email(message = "Email inválido")
    @Size(max = 100)
    private String email;

    @Size(max = 50)
    private String telefono;
}

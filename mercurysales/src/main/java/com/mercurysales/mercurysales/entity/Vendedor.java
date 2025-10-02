package com.mercurysales.mercurysales.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "vendedores")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@EqualsAndHashCode(of = "id")
public class Vendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 100, unique = true)
    private String email;

    @Column(length = 50)
    private String telefono;

    @OneToMany(mappedBy = "vendedor", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Venta> ventas;

    }


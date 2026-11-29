package com.ctrlchaos.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubcategoriaRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 20)
    private String nombre;

    @Size(max = 300)
    private String descripcion;

    @NotNull(message = "La categoria es obligatoria")
    @Positive(message = "El ID de la categoria debe ser positivo")
    private Integer categoriaId;
}
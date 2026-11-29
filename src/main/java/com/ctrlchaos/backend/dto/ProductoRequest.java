package com.ctrlchaos.backend.dto;

import java.util.Map;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
    private String nombre;

    @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a cero")
    private Integer precio;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stock;

    @Size(max = 200, message = "La URL no puede superar los 200 caracteres")
    private String imagenUrl;

    @NotNull(message = "El estado activo es obligatorio")
    private Boolean activo = true;

    @NotNull(message = "La subcategoria es obligatoria")
    @Positive(message = "El ID de la subcategoria debe ser positivo")
    private Integer subcategoriaId;

    @NotEmpty(message = "Debe ingresar al menos una talla")
    @Size(max = 10, message = "No puede ingresar mas de 10 tallas")
    private Map<
            @NotBlank(message = "La talla es obligatoria")
            @Size(max = 10, message = "La talla no puede superar los 10 caracteres")
            String,
            @NotNull(message = "El stock de la talla es obligatorio")
            @PositiveOrZero(message = "El stock de la talla no puede ser negativo")
            Integer> tallas;
}
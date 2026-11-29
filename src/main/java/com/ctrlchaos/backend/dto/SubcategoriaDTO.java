package com.ctrlchaos.backend.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubcategoriaDTO {

    private Integer id;
    private String nombre;
    private String descripcion;
    private Integer categoriaId;
    private String categoriaNombre;
}
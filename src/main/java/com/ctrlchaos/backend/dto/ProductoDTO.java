package com.ctrlchaos.backend.dto;

import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDTO {

    private Integer id;
    private String nombre;
    private String descripcion;
    private Integer precio;
    private Integer stock;
    private String imagenUrl;
    private Boolean activo;
    private Integer subcategoriaId;
    private String subcategoriaNombre;
    private Integer categoriaId;
    private String categoriaNombre;
    private Map<String, Integer> tallas;
}
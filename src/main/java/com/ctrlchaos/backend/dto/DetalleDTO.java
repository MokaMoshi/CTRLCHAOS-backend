package com.ctrlchaos.backend.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleDTO {

    private Integer id;
    private Integer productoId;
    private String productoNombre;
    private String imagenUrl;
    private Integer cantidad;
    private Integer precioUnitario;
    private Integer subtotal;
    private String talla;
}
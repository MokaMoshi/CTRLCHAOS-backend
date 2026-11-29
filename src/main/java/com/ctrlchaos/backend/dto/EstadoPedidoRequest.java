package com.ctrlchaos.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoPedidoRequest {

    @NotNull(message = "El estado es obligatorio")
    @Positive(message = "El ID del estado debe ser positivo")
    private Integer estadoId;
}
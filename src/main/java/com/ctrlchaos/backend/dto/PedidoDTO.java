package com.ctrlchaos.backend.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDTO {

    private Integer id;
    private LocalDate fecha;
    private Integer total;
    private Integer usuarioId;
    private String usuarioNombre;
    private String usuarioApellido;
    private Integer estadoId;
    private String estadoNombre;
    private List<DetalleDTO> detalles;
}
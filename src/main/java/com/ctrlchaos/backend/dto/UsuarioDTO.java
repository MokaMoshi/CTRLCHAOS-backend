package com.ctrlchaos.backend.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {

    private Integer id;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String direccion;
    private Boolean activo;
    private Integer rolId;
    private String rolNombre;
    private Integer comunaId;
    private String comunaNombre;
    private Integer regionId;
    private String regionNombre;
}
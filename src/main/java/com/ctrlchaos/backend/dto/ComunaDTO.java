package com.ctrlchaos.backend.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ComunaDTO {

    private Integer id;
    private String nombre;
    private Integer regionId;
    private String regionNombre;
}
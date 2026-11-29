package com.ctrlchaos.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 20)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 20)
    private String apellido;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato valido")
    @Size(max = 50)
    private String correo;

    @NotBlank(message = "La contrasena es obligatoria")
    @Size(min = 8, max = 72,
        message = "La contrasena debe tener entre 8 y 72 caracteres")
    private String contrasena;

    @Size(max = 12)
    @Pattern(regexp = "^\\+?[0-9]{8,11}$",
        message = "El telefono no tiene un formato valido")
    private String telefono;

    @Size(max = 150)
    private String direccion;

    @Positive(message = "El ID de la comuna debe ser positivo")
    private Integer comunaId;
}
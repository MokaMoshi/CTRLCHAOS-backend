package com.ctrlchaos.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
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
public class UsuarioRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 20, message = "El nombre no puede superar los 20 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 20, message = "El apellido no puede superar los 20 caracteres")
    private String apellido;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato valido")
    @Size(max = 50, message = "El correo no puede superar los 50 caracteres")
    private String correo;

    @Size(max = 12, message = "El telefono no puede superar los 12 caracteres")
    @Pattern(regexp = "^\\+?[0-9]{8,11}$", message = "El telefono no tiene un formato valido")
    private String telefono;

    @Size(max = 150, message = "La direccion no puede superar los 150 caracteres")
    private String direccion;

    @Positive(message = "El ID de la comuna debe ser positivo")
    private Integer comunaId;
}
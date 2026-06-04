package com.bluecore.credit.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRegistroRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El usuario es obligatorio")
        String usuario,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        String correo,

        @NotNull(message = "La edad es obligatoria")
        @Min(value = 18, message = "El cliente debe ser mayor de edad")
        Integer edad,

        @NotBlank(message = "El sexo es obligatorio")
        @Pattern(regexp = "^(M|F|OTRO)$", message = "El sexo debe ser M, F u OTRO")
        String sexo,

        @NotBlank(message = "La identificacion es obligatoria")
        String identificacion,

        @NotBlank(message = "El telefono es obligatorio")
        String telefono,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, message = "La contrasena debe tener al menos 8 caracteres")
        String contrasena
) {
}

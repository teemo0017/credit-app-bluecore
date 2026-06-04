package com.bluecore.credit.dto;

public record ClienteResponse(
        Long id,
        String nombre,
        String usuario,
        String correo,
        Integer edad,
        String sexo,
        String identificacion,
        String telefono
) {
}

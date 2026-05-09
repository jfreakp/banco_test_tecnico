package com.banco.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CrearClienteRequest(
        @NotBlank String nombre,
        String genero,
        @Positive int edad,
        @NotBlank String identificacion,
        String direccion,
        String telefono,
        @NotBlank String contrasena
) {}

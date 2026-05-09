package com.banco.web.dto.request;

import com.banco.domain.cuenta.TipoCuenta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CrearCuentaRequest(
        @NotBlank  String     numeroCuenta,
        @NotNull   TipoCuenta tipoCuenta,
        @NotNull @PositiveOrZero BigDecimal saldoInicial,
        @NotBlank  String     clienteId
) {}

package com.banco.web.dto.request;

import com.banco.domain.movimiento.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CrearMovimientoRequest(
        @NotBlank String          numeroCuenta,
        @NotNull  TipoMovimiento  tipoMovimiento,
        @NotNull @Positive BigDecimal valor
) {}

package com.banco.domain.reporte;

import com.banco.domain.movimiento.Movimiento;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record EstadoCuenta(
        Instant           fecha,
        String            clienteNombre,
        String            numeroCuenta,
        String            tipoCuenta,
        BigDecimal        saldoInicial,
        boolean           estado,
        List<Movimiento>  movimientos,
        BigDecimal        totalDebitos,
        BigDecimal        totalCreditos,
        BigDecimal        saldoDisponible
) {}

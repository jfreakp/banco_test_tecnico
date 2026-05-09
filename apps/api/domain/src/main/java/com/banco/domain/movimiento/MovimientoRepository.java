package com.banco.domain.movimiento;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MovimientoRepository {
    Movimiento guardar(Movimiento movimiento);
    Optional<Movimiento> buscarPorId(Long id);
    List<Movimiento> listar();
    List<Movimiento> buscarPorCuenta(String numeroCuenta);
    List<Movimiento> buscarPorCuentaYFechas(String numeroCuenta, Instant desde, Instant hasta);
    /** Total retirado hoy para la cuenta (para validar cupo diario). */
    java.math.BigDecimal totalRetiradoHoy(String numeroCuenta, Instant inicioDia);
    boolean existenPorCuenta(String numeroCuenta);
    void eliminar(Long id);
}

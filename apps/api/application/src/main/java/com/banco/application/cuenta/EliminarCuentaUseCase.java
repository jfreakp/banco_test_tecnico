package com.banco.application.cuenta;

import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.domain.shared.EntidadConDependenciasException;

import java.util.NoSuchElementException;

public class EliminarCuentaUseCase {

    private final CuentaRepository     cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public EliminarCuentaUseCase(CuentaRepository cuentaRepository, MovimientoRepository movimientoRepository) {
        this.cuentaRepository     = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    public void ejecutar(String numeroCuenta) {
        if (cuentaRepository.buscarPorNumero(numeroCuenta).isEmpty())
            throw new NoSuchElementException("Cuenta no encontrada: " + numeroCuenta);
        if (movimientoRepository.existenPorCuenta(numeroCuenta))
            throw new EntidadConDependenciasException(
                    "La cuenta '" + numeroCuenta + "' registra movimientos en su historial. " +
                    "Para proceder con la eliminación, primero debe eliminar todos los movimientos asociados a esta cuenta.");
        cuentaRepository.eliminar(numeroCuenta);
    }
}

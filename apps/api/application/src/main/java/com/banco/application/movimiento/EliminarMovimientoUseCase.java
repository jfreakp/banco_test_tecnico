package com.banco.application.movimiento;

import com.banco.domain.movimiento.MovimientoRepository;

import java.util.NoSuchElementException;

public class EliminarMovimientoUseCase {

    private final MovimientoRepository movimientoRepository;

    public EliminarMovimientoUseCase(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    public void ejecutar(Long id) {
        if (movimientoRepository.buscarPorId(id).isEmpty())
            throw new NoSuchElementException("Movimiento no encontrado: " + id);
        movimientoRepository.eliminar(id);
    }
}

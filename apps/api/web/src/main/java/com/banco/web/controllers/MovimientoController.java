package com.banco.web.controllers;

import com.banco.application.movimiento.EliminarMovimientoUseCase;
import com.banco.application.movimiento.RegistrarMovimientoUseCase;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.movimiento.Movimiento;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.web.dto.request.CrearMovimientoRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final RegistrarMovimientoUseCase registrarUseCase;
    private final EliminarMovimientoUseCase  eliminarUseCase;
    private final MovimientoRepository       movimientoRepository;
    private final CuentaRepository           cuentaRepository;

    public MovimientoController(RegistrarMovimientoUseCase registrarUseCase,
                                EliminarMovimientoUseCase eliminarUseCase,
                                MovimientoRepository movimientoRepository,
                                CuentaRepository cuentaRepository) {
        this.registrarUseCase    = registrarUseCase;
        this.eliminarUseCase     = eliminarUseCase;
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository    = cuentaRepository;
    }

    @GetMapping
    public List<Movimiento> listar() {
        return movimientoRepository.listar();
    }

    @GetMapping("/cuenta/{numeroCuenta}")
    public List<Movimiento> porCuenta(@PathVariable String numeroCuenta) {
        cuentaRepository.buscarPorNumero(numeroCuenta)
                .orElseThrow(() -> new NoSuchElementException("Cuenta no encontrada: " + numeroCuenta));
        return movimientoRepository.buscarPorCuenta(numeroCuenta);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movimiento registrar(@Valid @RequestBody CrearMovimientoRequest req,
                                @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return registrarUseCase.ejecutar(new RegistrarMovimientoUseCase.Command(
                req.numeroCuenta(), req.tipoMovimiento(), req.valor()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        eliminarUseCase.ejecutar(id);
    }
}

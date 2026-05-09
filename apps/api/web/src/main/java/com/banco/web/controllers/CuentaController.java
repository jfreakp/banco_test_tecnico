package com.banco.web.controllers;

import com.banco.application.cuenta.AbrirCuentaUseCase;
import com.banco.application.cuenta.EliminarCuentaUseCase;
import com.banco.domain.cuenta.Cuenta;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.web.dto.request.CrearCuentaRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final AbrirCuentaUseCase   abrirUseCase;
    private final EliminarCuentaUseCase eliminarUseCase;
    private final CuentaRepository      cuentaRepository;

    public CuentaController(AbrirCuentaUseCase abrirUseCase,
                            EliminarCuentaUseCase eliminarUseCase,
                            CuentaRepository cuentaRepository) {
        this.abrirUseCase    = abrirUseCase;
        this.eliminarUseCase = eliminarUseCase;
        this.cuentaRepository = cuentaRepository;
    }

    @GetMapping
    public List<Cuenta> listar() {
        return cuentaRepository.listar();
    }

    @GetMapping("/{numeroCuenta}")
    public Cuenta obtener(@PathVariable String numeroCuenta) {
        return cuentaRepository.buscarPorNumero(numeroCuenta)
                .orElseThrow(() -> new NoSuchElementException("Cuenta no encontrada: " + numeroCuenta));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cuenta crear(@Valid @RequestBody CrearCuentaRequest req) {
        return abrirUseCase.ejecutar(new AbrirCuentaUseCase.Command(
                req.numeroCuenta(), req.tipoCuenta(), req.saldoInicial(), req.clienteId()));
    }

    @DeleteMapping("/{numeroCuenta}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String numeroCuenta) {
        eliminarUseCase.ejecutar(numeroCuenta);
    }
}

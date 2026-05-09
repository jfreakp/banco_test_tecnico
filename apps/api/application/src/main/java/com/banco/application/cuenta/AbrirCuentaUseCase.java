package com.banco.application.cuenta;

import com.banco.domain.cliente.ClienteRepository;
import com.banco.domain.cuenta.Cuenta;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.cuenta.TipoCuenta;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

public class AbrirCuentaUseCase {

    private final CuentaRepository  cuentaRepository;
    private final ClienteRepository clienteRepository;

    public AbrirCuentaUseCase(CuentaRepository cuentaRepository, ClienteRepository clienteRepository) {
        this.cuentaRepository  = cuentaRepository;
        this.clienteRepository = clienteRepository;
    }

    public record Command(String numeroCuenta, TipoCuenta tipoCuenta,
                          BigDecimal saldoInicial, String clienteId) {}

    public Cuenta ejecutar(Command cmd) {
        if (!clienteRepository.existePorId(cmd.clienteId())) {
            throw new NoSuchElementException("Cliente no encontrado: " + cmd.clienteId());
        }
        cuentaRepository.buscarPorNumero(cmd.numeroCuenta()).ifPresent(c -> {
            throw new IllegalArgumentException("Ya existe la cuenta: " + cmd.numeroCuenta());
        });
        Cuenta cuenta = Cuenta.crear(cmd.numeroCuenta(), cmd.tipoCuenta(),
                                     cmd.saldoInicial(), cmd.clienteId());
        return cuentaRepository.guardar(cuenta);
    }
}

package com.banco.application.cliente;

import com.banco.domain.cliente.ClienteRepository;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.shared.EntidadConDependenciasException;

import java.util.NoSuchElementException;

public class EliminarClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final CuentaRepository  cuentaRepository;

    public EliminarClienteUseCase(ClienteRepository clienteRepository, CuentaRepository cuentaRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository  = cuentaRepository;
    }

    public void ejecutar(String clienteId) {
        if (!clienteRepository.existePorId(clienteId))
            throw new NoSuchElementException("Cliente no encontrado: " + clienteId);
        if (!cuentaRepository.buscarPorClienteId(clienteId).isEmpty())
            throw new EntidadConDependenciasException(
                    "El cliente '" + clienteId + "' tiene cuentas activas asociadas. " +
                    "Para proceder con la eliminación, primero debe eliminar todas las cuentas vinculadas a este cliente.");
        clienteRepository.eliminar(clienteId);
    }
}

package com.banco.application.cliente;

import com.banco.domain.cliente.Cliente;
import com.banco.domain.cliente.ClienteRepository;

import java.util.NoSuchElementException;

public class ActualizarClienteUseCase {

    private final ClienteRepository clienteRepository;

    public ActualizarClienteUseCase(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public record Command(String clienteId, String nombre, String genero, int edad,
                          String identificacion, String direccion, String telefono) {}

    public Cliente ejecutar(Command cmd) {
        Cliente cliente = clienteRepository.buscarPorId(cmd.clienteId())
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado: " + cmd.clienteId()));
        cliente.actualizar(cmd.nombre(), cmd.genero(), cmd.edad(),
                           cmd.identificacion(), cmd.direccion(), cmd.telefono());
        return clienteRepository.guardar(cliente);
    }
}

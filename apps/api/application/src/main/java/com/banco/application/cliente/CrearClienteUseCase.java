package com.banco.application.cliente;

import com.banco.domain.cliente.Cliente;
import com.banco.domain.cliente.ClienteRepository;

public class CrearClienteUseCase {

    private final ClienteRepository clienteRepository;

    public CrearClienteUseCase(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public record Command(String nombre, String genero, int edad,
                          String identificacion, String direccion, String telefono,
                          String contrasena) {}

    public Cliente ejecutar(Command cmd) {
        String clienteId = clienteRepository.siguienteClienteId();
        Cliente cliente = Cliente.crear(
                clienteId, cmd.nombre(), cmd.genero(), cmd.edad(),
                cmd.identificacion(), cmd.direccion(), cmd.telefono(), cmd.contrasena());
        return clienteRepository.guardar(cliente);
    }
}

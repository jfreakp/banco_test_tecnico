package com.banco.domain.cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {
    Cliente guardar(Cliente cliente);
    Optional<Cliente> buscarPorId(String clienteId);
    List<Cliente> listar();
    void eliminar(String clienteId);
    boolean existePorId(String clienteId);
    String siguienteClienteId();
}

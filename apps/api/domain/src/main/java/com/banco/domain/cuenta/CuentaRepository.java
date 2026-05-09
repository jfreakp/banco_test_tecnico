package com.banco.domain.cuenta;

import java.util.List;
import java.util.Optional;

public interface CuentaRepository {
    Cuenta guardar(Cuenta cuenta);
    Optional<Cuenta> buscarPorNumero(String numeroCuenta);
    List<Cuenta> listar();
    List<Cuenta> buscarPorClienteId(String clienteId);
    void eliminar(String numeroCuenta);
}

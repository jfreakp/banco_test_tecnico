package com.banco.infrastructure.persistence.jpa.adapters;

import com.banco.domain.cuenta.Cuenta;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.infrastructure.persistence.jpa.mappers.CuentaMapper;
import com.banco.infrastructure.persistence.jpa.repositories.CuentaJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class CuentaRepositoryAdapter implements CuentaRepository {

    private final CuentaJpaRepository jpa;
    private final CuentaMapper        mapper;

    public CuentaRepositoryAdapter(CuentaJpaRepository jpa, CuentaMapper mapper) {
        this.jpa    = jpa;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Cuenta guardar(Cuenta cuenta) {
        return mapper.toDomain(jpa.save(mapper.toEntity(cuenta)));
    }

    @Override
    public Optional<Cuenta> buscarPorNumero(String numeroCuenta) {
        return jpa.findByNumeroCuenta(numeroCuenta).map(mapper::toDomain);
    }

    @Override
    public List<Cuenta> listar() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Cuenta> buscarPorClienteId(String clienteId) {
        return jpa.findByClienteId(clienteId).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void eliminar(String numeroCuenta) {
        jpa.deleteById(numeroCuenta);
    }
}

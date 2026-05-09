package com.banco.infrastructure.persistence.jpa.adapters;

import com.banco.domain.movimiento.Movimiento;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.infrastructure.persistence.jpa.mappers.MovimientoMapper;
import com.banco.infrastructure.persistence.jpa.repositories.MovimientoJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class MovimientoRepositoryAdapter implements MovimientoRepository {

    private final MovimientoJpaRepository jpa;
    private final MovimientoMapper        mapper;

    public MovimientoRepositoryAdapter(MovimientoJpaRepository jpa, MovimientoMapper mapper) {
        this.jpa    = jpa;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Movimiento guardar(Movimiento movimiento) {
        return mapper.toDomain(jpa.save(mapper.toEntity(movimiento)));
    }

    @Override
    public Optional<Movimiento> buscarPorId(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Movimiento> listar() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Movimiento> buscarPorCuenta(String numeroCuenta) {
        return jpa.findByNumeroCuenta(numeroCuenta).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Movimiento> buscarPorCuentaYFechas(String numeroCuenta, Instant desde, Instant hasta) {
        return jpa.findByNumeroCuentaAndFechaBetween(numeroCuenta, desde, hasta)
                  .stream().map(mapper::toDomain).toList();
    }

    @Override
    public BigDecimal totalRetiradoHoy(String numeroCuenta, Instant inicioDia) {
        return jpa.totalRetiradoDesde(numeroCuenta, inicioDia);
    }

    @Override
    public boolean existenPorCuenta(String numeroCuenta) {
        return jpa.existsByNumeroCuenta(numeroCuenta);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        jpa.deleteById(id);
    }
}

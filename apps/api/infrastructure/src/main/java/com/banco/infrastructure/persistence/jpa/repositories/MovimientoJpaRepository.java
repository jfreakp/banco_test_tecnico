package com.banco.infrastructure.persistence.jpa.repositories;

import com.banco.infrastructure.persistence.jpa.entities.MovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface MovimientoJpaRepository extends JpaRepository<MovimientoEntity, Long> {

    List<MovimientoEntity> findByNumeroCuenta(String numeroCuenta);
    boolean existsByNumeroCuenta(String numeroCuenta);

    List<MovimientoEntity> findByNumeroCuentaAndFechaBetween(
            String numeroCuenta, Instant desde, Instant hasta);

    @Query("""
            SELECT COALESCE(SUM(ABS(m.valor)), 0)
            FROM MovimientoEntity m
            WHERE m.numeroCuenta = :numeroCuenta
              AND m.tipoMovimiento = 'RETIRO'
              AND m.fecha >= :inicioDia
            """)
    BigDecimal totalRetiradoDesde(String numeroCuenta, Instant inicioDia);
}

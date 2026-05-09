package com.banco.infrastructure.persistence.jpa.mappers;

import com.banco.domain.movimiento.Movimiento;
import com.banco.domain.movimiento.TipoMovimiento;
import com.banco.infrastructure.persistence.jpa.entities.MovimientoEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MovimientoMapper {

    default MovimientoEntity toEntity(Movimiento domain) {
        MovimientoEntity e = new MovimientoEntity();
        e.setId(domain.getId());
        e.setFecha(domain.getFecha());
        e.setTipoMovimiento(domain.getTipoMovimiento().name());
        e.setValor(domain.getValor());
        e.setSaldo(domain.getSaldo());
        e.setNumeroCuenta(domain.getNumeroCuenta());
        return e;
    }

    default Movimiento toDomain(MovimientoEntity entity) {
        Movimiento m = Movimiento.crear(
                TipoMovimiento.valueOf(entity.getTipoMovimiento()),
                entity.getValor().abs(),
                entity.getSaldo(),
                entity.getNumeroCuenta());
        m.asignarId(entity.getId());
        return m;
    }
}

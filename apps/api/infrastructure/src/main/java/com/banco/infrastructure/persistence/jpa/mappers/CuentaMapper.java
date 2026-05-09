package com.banco.infrastructure.persistence.jpa.mappers;

import com.banco.domain.cuenta.Cuenta;
import com.banco.domain.cuenta.TipoCuenta;
import com.banco.infrastructure.persistence.jpa.entities.CuentaEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CuentaMapper {

    default CuentaEntity toEntity(Cuenta domain) {
        CuentaEntity e = new CuentaEntity();
        e.setNumeroCuenta(domain.getNumeroCuenta());
        e.setTipoCuenta(domain.getTipoCuenta().name());
        e.setSaldoInicial(domain.getSaldoInicial());
        e.setSaldoActual(domain.getSaldoActual());
        e.setEstado(domain.isEstado());
        e.setClienteId(domain.getClienteId());
        e.setVersion(domain.getVersion());
        return e;
    }

    default Cuenta toDomain(CuentaEntity entity) {
        return Cuenta.reconstitute(
                entity.getNumeroCuenta(),
                TipoCuenta.valueOf(entity.getTipoCuenta().toUpperCase()),
                entity.getSaldoInicial(),
                entity.getSaldoActual(),
                entity.isEstado(),
                entity.getClienteId(),
                entity.getVersion());
    }
}

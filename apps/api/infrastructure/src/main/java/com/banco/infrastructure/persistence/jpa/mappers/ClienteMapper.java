package com.banco.infrastructure.persistence.jpa.mappers;

import com.banco.domain.cliente.Cliente;
import com.banco.infrastructure.persistence.jpa.entities.ClienteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    @Mapping(target = "clienteId",      source = "clienteId")
    @Mapping(target = "nombre",         source = "nombre")
    @Mapping(target = "genero",         source = "genero")
    @Mapping(target = "edad",           source = "edad")
    @Mapping(target = "identificacion", source = "identificacion")
    @Mapping(target = "direccion",      source = "direccion")
    @Mapping(target = "telefono",       source = "telefono")
    @Mapping(target = "contrasena",     source = "contrasena")
    @Mapping(target = "estado",         source = "estado")
    ClienteEntity toEntity(Cliente domain);

    default Cliente toDomain(ClienteEntity entity) {
        Cliente c = Cliente.crear(
                entity.getClienteId(), entity.getNombre(), entity.getGenero(),
                entity.getEdad() != null ? entity.getEdad() : 0,
                entity.getIdentificacion(), entity.getDireccion(),
                entity.getTelefono(), entity.getContrasena());
        if (!entity.isEstado()) c.desactivar();
        return c;
    }
}

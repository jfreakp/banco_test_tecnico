package com.banco.infrastructure.persistence.jpa.adapters;

import com.banco.domain.cliente.Cliente;
import com.banco.domain.cliente.ClienteRepository;
import com.banco.domain.shared.DatosDuplicadosException;
import com.banco.infrastructure.persistence.jpa.mappers.ClienteMapper;
import com.banco.infrastructure.persistence.jpa.repositories.ClienteJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class ClienteRepositoryAdapter implements ClienteRepository {

    private final ClienteJpaRepository jpa;
    private final ClienteMapper        mapper;

    public ClienteRepositoryAdapter(ClienteJpaRepository jpa, ClienteMapper mapper) {
        this.jpa    = jpa;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Cliente guardar(Cliente cliente) {
        try {
            return jpa.findByClienteId(cliente.getClienteId())
                    .map(entity -> {
                        entity.setNombre(cliente.getNombre());
                        entity.setGenero(cliente.getGenero());
                        entity.setEdad(cliente.getEdad());
                        entity.setIdentificacion(cliente.getIdentificacion());
                        entity.setDireccion(cliente.getDireccion());
                        entity.setTelefono(cliente.getTelefono());
                        entity.setContrasena(cliente.getContrasena());
                        entity.setEstado(cliente.isEstado());
                        return mapper.toDomain(jpa.saveAndFlush(entity));
                    })
                    .orElseGet(() -> mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(cliente))));
        } catch (DataIntegrityViolationException ex) {
            String msg = ex.getMostSpecificCause().getMessage();
            if (msg != null && msg.contains("persona_identificacion_key")) {
                throw new DatosDuplicadosException("La identificación ingresada ya está registrada en el sistema.");
            }
            throw new DatosDuplicadosException("Ya existe un registro con los mismos datos únicos.");
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(String clienteId) {
        return jpa.findByClienteId(clienteId).map(mapper::toDomain);
    }

    @Override
    public List<Cliente> listar() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void eliminar(String clienteId) {
        jpa.deleteByClienteId(clienteId);
    }

    @Override
    public boolean existePorId(String clienteId) {
        return jpa.existsByClienteId(clienteId);
    }

    @Override
    public String siguienteClienteId() {
        int siguiente = jpa.findMaxClienteIdNumero()
                .map(n -> n + 1)
                .orElse(1);
        return String.format("CLI%03d", siguiente);
    }
}

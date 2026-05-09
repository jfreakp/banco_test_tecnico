package com.banco.infrastructure.persistence.jpa.repositories;

import com.banco.infrastructure.persistence.jpa.entities.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {
    Optional<ClienteEntity> findByClienteId(String clienteId);
    boolean existsByClienteId(String clienteId);
    void deleteByClienteId(String clienteId);

    @Query(value = "SELECT MAX(CAST(SUBSTRING(cliente_id FROM 4) AS integer)) FROM cliente WHERE cliente_id ~ '^CLI[0-9]+$'", nativeQuery = true)
    Optional<Integer> findMaxClienteIdNumero();
}

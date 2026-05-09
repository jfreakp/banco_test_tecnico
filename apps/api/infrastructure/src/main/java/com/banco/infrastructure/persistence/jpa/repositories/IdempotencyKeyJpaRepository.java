package com.banco.infrastructure.persistence.jpa.repositories;

import com.banco.infrastructure.persistence.jpa.entities.IdempotencyKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyKeyJpaRepository extends JpaRepository<IdempotencyKeyEntity, String> {}

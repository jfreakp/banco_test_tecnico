package com.banco.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "persona_id")
@Getter @Setter
public class ClienteEntity extends PersonaEntity {

    @Column(name = "cliente_id", unique = true, nullable = false, length = 40)
    private String clienteId;

    @Column(nullable = false, length = 120)
    private String contrasena;

    @Column(nullable = false)
    private boolean estado = true;
}

package com.banco.domain.shared;

public class CupoDiarioExcedidoException extends RuntimeException {
    public CupoDiarioExcedidoException() {
        super("Cupo diario Excedido");
    }
}

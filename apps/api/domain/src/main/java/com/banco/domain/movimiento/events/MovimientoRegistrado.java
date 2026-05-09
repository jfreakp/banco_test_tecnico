package com.banco.domain.movimiento.events;

import com.banco.domain.movimiento.TipoMovimiento;
import com.banco.domain.shared.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;

public class MovimientoRegistrado extends DomainEvent {

    private final Long         movimientoId;
    private final String       numeroCuenta;
    private final TipoMovimiento tipoMovimiento;
    private final BigDecimal   valor;
    private final BigDecimal   saldoResultante;
    private final Instant      fecha;

    public MovimientoRegistrado(Long movimientoId, String numeroCuenta,
                                TipoMovimiento tipoMovimiento, BigDecimal valor,
                                BigDecimal saldoResultante, Instant fecha) {
        this.movimientoId   = movimientoId;
        this.numeroCuenta   = numeroCuenta;
        this.tipoMovimiento = tipoMovimiento;
        this.valor          = valor;
        this.saldoResultante= saldoResultante;
        this.fecha          = fecha;
    }

    public Long            getMovimientoId()   { return movimientoId; }
    public String          getNumeroCuenta()   { return numeroCuenta; }
    public TipoMovimiento  getTipoMovimiento() { return tipoMovimiento; }
    public BigDecimal      getValor()          { return valor; }
    public BigDecimal      getSaldoResultante(){ return saldoResultante; }
    public Instant         getFecha()          { return fecha; }
}

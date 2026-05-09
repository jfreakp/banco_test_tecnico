package com.banco.domain.movimiento;

import java.math.BigDecimal;
import java.time.Instant;

public class Movimiento {

    private Long id;
    private final Instant fecha;
    private final TipoMovimiento tipoMovimiento;
    /** Crédito = positivo, débito = negativo (almacenado con signo). */
    private final BigDecimal valor;
    /** Saldo resultante después del movimiento. */
    private final BigDecimal saldo;
    private final String numeroCuenta;

    private Movimiento(Long id, Instant fecha, TipoMovimiento tipo,
                       BigDecimal valor, BigDecimal saldo, String numeroCuenta) {
        this.id             = id;
        this.fecha          = fecha;
        this.tipoMovimiento = tipo;
        this.valor          = valor;
        this.saldo          = saldo;
        this.numeroCuenta   = numeroCuenta;
    }

    /** Factory — usar después de aplicar el movimiento en Cuenta. */
    public static Movimiento crear(TipoMovimiento tipo, BigDecimal valorAbsoluto,
                                   BigDecimal saldoResultante, String numeroCuenta) {
        BigDecimal valorConSigno = tipo == TipoMovimiento.RETIRO
                ? valorAbsoluto.negate()
                : valorAbsoluto;
        return new Movimiento(null, Instant.now(), tipo, valorConSigno, saldoResultante, numeroCuenta);
    }

    public void asignarId(Long id) {
        if (this.id != null) throw new IllegalStateException("id ya asignado");
        this.id = id;
    }

    public Long            getId()             { return id; }
    public Instant         getFecha()          { return fecha; }
    public TipoMovimiento  getTipoMovimiento() { return tipoMovimiento; }
    public BigDecimal      getValor()          { return valor; }
    public BigDecimal      getSaldo()          { return saldo; }
    public String          getNumeroCuenta()   { return numeroCuenta; }
}

package com.banco.domain.cuenta;

import com.banco.domain.shared.CupoDiarioExcedidoException;
import com.banco.domain.shared.SaldoNoDisponibleException;

import java.math.BigDecimal;

public class Cuenta {

    private static final BigDecimal LIMITE_DIARIO_RETIRO = new BigDecimal("1000");

    private String numeroCuenta;
    private TipoCuenta tipoCuenta;
    private BigDecimal saldoInicial;
    private BigDecimal saldoActual;
    private boolean estado;
    private String clienteId;
    private Long version;

    private Cuenta() {}

    public static Cuenta crear(String numeroCuenta, TipoCuenta tipoCuenta,
                               BigDecimal saldoInicial, String clienteId) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) throw new IllegalArgumentException("numeroCuenta requerido");
        if (tipoCuenta   == null)                           throw new IllegalArgumentException("tipoCuenta requerido");
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("saldoInicial debe ser >= 0");
        Cuenta c = new Cuenta();
        c.numeroCuenta = numeroCuenta;
        c.tipoCuenta   = tipoCuenta;
        c.saldoInicial = saldoInicial;
        c.saldoActual  = saldoInicial;
        c.estado       = true;
        c.clienteId    = clienteId;
        c.version      = 0L;
        return c;
    }

    /** Reconstituye una cuenta desde persistencia con todos sus campos reales. */
    public static Cuenta reconstitute(String numeroCuenta, TipoCuenta tipoCuenta,
                                      BigDecimal saldoInicial, BigDecimal saldoActual,
                                      boolean estado, String clienteId, Long version) {
        Cuenta c = new Cuenta();
        c.numeroCuenta = numeroCuenta;
        c.tipoCuenta   = tipoCuenta;
        c.saldoInicial = saldoInicial;
        c.saldoActual  = saldoActual;
        c.estado       = estado;
        c.clienteId    = clienteId;
        c.version      = version;
        return c;
    }

    /** Retiro: valor debe ser positivo, representa el monto a descontar. */
    public void debitar(BigDecimal valor, BigDecimal retiradoHoy) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("valor de retiro debe ser positivo");
        if (saldoActual.compareTo(BigDecimal.ZERO) == 0)
            throw new SaldoNoDisponibleException();
        if (saldoActual.compareTo(valor) < 0)
            throw new SaldoNoDisponibleException();
        if (retiradoHoy.add(valor).compareTo(LIMITE_DIARIO_RETIRO) > 0)
            throw new CupoDiarioExcedidoException();
        saldoActual = saldoActual.subtract(valor);
    }

    /** Depósito: valor positivo. */
    public void acreditar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("valor de depósito debe ser positivo");
        saldoActual = saldoActual.add(valor);
    }

    public void desactivar() { this.estado = false; }
    public void activar()    { this.estado = true; }

    public String     getNumeroCuenta() { return numeroCuenta; }
    public TipoCuenta getTipoCuenta()   { return tipoCuenta; }
    public BigDecimal getSaldoInicial() { return saldoInicial; }
    public BigDecimal getSaldoActual()  { return saldoActual; }
    public boolean    isEstado()        { return estado; }
    public String     getClienteId()    { return clienteId; }
    public Long       getVersion()      { return version; }
}

package com.banco.application.movimiento;

import com.banco.domain.cuenta.Cuenta;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.movimiento.Movimiento;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.domain.movimiento.TipoMovimiento;
import com.banco.domain.movimiento.events.MovimientoRegistrado;
import com.banco.domain.shared.DomainEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;

/**
 * Caso de uso crítico — alta concurrencia.
 * El adaptador JPA debe usar @Lock(OPTIMISTIC) o @Version en CuentaEntity.
 */
public class RegistrarMovimientoUseCase {

    private final CuentaRepository      cuentaRepository;
    private final MovimientoRepository  movimientoRepository;
    private final DomainEventPublisher  eventPublisher;

    public RegistrarMovimientoUseCase(CuentaRepository cuentaRepository,
                                      MovimientoRepository movimientoRepository,
                                      DomainEventPublisher eventPublisher) {
        this.cuentaRepository     = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.eventPublisher       = eventPublisher;
    }

    public record Command(String numeroCuenta, TipoMovimiento tipoMovimiento, BigDecimal valor) {}

    public Movimiento ejecutar(Command cmd) {
        Cuenta cuenta = cuentaRepository.buscarPorNumero(cmd.numeroCuenta())
                .orElseThrow(() -> new NoSuchElementException("Cuenta no encontrada: " + cmd.numeroCuenta()));

        Instant inicioDia = Instant.now().atZone(ZoneOffset.UTC).toLocalDate()
                .atStartOfDay(ZoneOffset.UTC).toInstant();
        BigDecimal retiradoHoy = movimientoRepository.totalRetiradoHoy(cmd.numeroCuenta(), inicioDia);

        if (cmd.tipoMovimiento() == TipoMovimiento.RETIRO) {
            cuenta.debitar(cmd.valor(), retiradoHoy);
        } else {
            cuenta.acreditar(cmd.valor());
        }

        cuentaRepository.guardar(cuenta);

        Movimiento movimiento = Movimiento.crear(
                cmd.tipoMovimiento(), cmd.valor(), cuenta.getSaldoActual(), cmd.numeroCuenta());
        Movimiento guardado = movimientoRepository.guardar(movimiento);

        // Publicar evento DESPUÉS del commit (el adaptador usa @TransactionalEventListener)
        eventPublisher.publish(new MovimientoRegistrado(
                guardado.getId(), guardado.getNumeroCuenta(),
                guardado.getTipoMovimiento(), guardado.getValor(),
                guardado.getSaldo(), guardado.getFecha()));

        return guardado;
    }
}

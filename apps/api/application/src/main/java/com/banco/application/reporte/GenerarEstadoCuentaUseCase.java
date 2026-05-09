package com.banco.application.reporte;

import com.banco.domain.cuenta.Cuenta;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.movimiento.Movimiento;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.domain.movimiento.TipoMovimiento;
import com.banco.domain.reporte.EstadoCuenta;
import com.banco.domain.cliente.ClienteRepository;
import com.banco.domain.cliente.Cliente;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

public class GenerarEstadoCuentaUseCase {

    private final ClienteRepository    clienteRepository;
    private final CuentaRepository     cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public GenerarEstadoCuentaUseCase(ClienteRepository clienteRepository,
                                      CuentaRepository cuentaRepository,
                                      MovimientoRepository movimientoRepository) {
        this.clienteRepository    = clienteRepository;
        this.cuentaRepository     = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    public record Query(String clienteId, Instant desde, Instant hasta) {}

    public List<EstadoCuenta> ejecutar(Query query) {
        Cliente cliente = clienteRepository.buscarPorId(query.clienteId())
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado: " + query.clienteId()));

        List<Cuenta> cuentas = cuentaRepository.buscarPorClienteId(query.clienteId());

        return cuentas.stream().map(cuenta -> {
            List<Movimiento> movimientos = movimientoRepository
                    .buscarPorCuentaYFechas(cuenta.getNumeroCuenta(), query.desde(), query.hasta());

            BigDecimal totalDebitos = movimientos.stream()
                    .filter(m -> m.getTipoMovimiento() == TipoMovimiento.RETIRO)
                    .map(m -> m.getValor().abs())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalCreditos = movimientos.stream()
                    .filter(m -> m.getTipoMovimiento() == TipoMovimiento.DEPOSITO)
                    .map(Movimiento::getValor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            return new EstadoCuenta(
                    Instant.now(),
                    cliente.getNombre(),
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta().name(),
                    cuenta.getSaldoInicial(),
                    cuenta.isEstado(),
                    movimientos,
                    totalDebitos,
                    totalCreditos,
                    cuenta.getSaldoActual()
            );
        }).toList();
    }
}

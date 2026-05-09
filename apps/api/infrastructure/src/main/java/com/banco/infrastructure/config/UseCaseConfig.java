package com.banco.infrastructure.config;

import com.banco.application.cliente.ActualizarClienteUseCase;
import com.banco.application.cliente.CrearClienteUseCase;
import com.banco.application.cliente.EliminarClienteUseCase;
import com.banco.application.cuenta.AbrirCuentaUseCase;
import com.banco.application.cuenta.EliminarCuentaUseCase;
import com.banco.application.movimiento.EliminarMovimientoUseCase;
import com.banco.application.movimiento.RegistrarMovimientoUseCase;
import com.banco.application.reporte.GenerarEstadoCuentaUseCase;
import com.banco.domain.cliente.ClienteRepository;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.domain.shared.DomainEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CrearClienteUseCase crearClienteUseCase(ClienteRepository r) {
        return new CrearClienteUseCase(r);
    }

    @Bean
    public ActualizarClienteUseCase actualizarClienteUseCase(ClienteRepository r) {
        return new ActualizarClienteUseCase(r);
    }

    @Bean
    public EliminarClienteUseCase eliminarClienteUseCase(ClienteRepository r, CuentaRepository cr) {
        return new EliminarClienteUseCase(r, cr);
    }

    @Bean
    public EliminarCuentaUseCase eliminarCuentaUseCase(CuentaRepository cr, MovimientoRepository mr) {
        return new EliminarCuentaUseCase(cr, mr);
    }

    @Bean
    public EliminarMovimientoUseCase eliminarMovimientoUseCase(MovimientoRepository mr) {
        return new EliminarMovimientoUseCase(mr);
    }

    @Bean
    public AbrirCuentaUseCase abrirCuentaUseCase(CuentaRepository r, ClienteRepository clr) {
        return new AbrirCuentaUseCase(r, clr);
    }

    @Bean
    public RegistrarMovimientoUseCase registrarMovimientoUseCase(
            CuentaRepository cr, MovimientoRepository mr, DomainEventPublisher ep) {
        return new RegistrarMovimientoUseCase(cr, mr, ep);
    }

    @Bean
    public GenerarEstadoCuentaUseCase generarEstadoCuentaUseCase(
            ClienteRepository clr, CuentaRepository cr, MovimientoRepository mr) {
        return new GenerarEstadoCuentaUseCase(clr, cr, mr);
    }
}

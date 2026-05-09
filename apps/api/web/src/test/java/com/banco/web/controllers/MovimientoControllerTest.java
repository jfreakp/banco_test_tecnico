package com.banco.web.controllers;

import com.banco.application.movimiento.EliminarMovimientoUseCase;
import com.banco.application.movimiento.RegistrarMovimientoUseCase;
import com.banco.domain.cuenta.CuentaRepository;
import com.banco.domain.movimiento.Movimiento;
import com.banco.domain.movimiento.MovimientoRepository;
import com.banco.domain.movimiento.TipoMovimiento;
import com.banco.web.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovimientoController.class)
@Import({MovimientoController.class, GlobalExceptionHandler.class})
class MovimientoControllerTest {

    @Autowired MockMvc mockMvc;

    @MockBean RegistrarMovimientoUseCase registrarUseCase;
    @MockBean EliminarMovimientoUseCase  eliminarUseCase;
    @MockBean MovimientoRepository       movimientoRepository;
    @MockBean CuentaRepository           cuentaRepository;

    @Test
    void listar_movimientos_devuelve_lista() throws Exception {
        Movimiento m = Movimiento.crear(TipoMovimiento.DEPOSITO,
                new BigDecimal("500"), new BigDecimal("2500"), "478758");
        when(movimientoRepository.listar()).thenReturn(List.of(m));

        mockMvc.perform(get("/api/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("DEPOSITO"));
    }

    @Test
    void registrar_movimiento_sin_body_devuelve_400() throws Exception {
        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrar_movimiento_exitoso_devuelve_201() throws Exception {
        Movimiento m = Movimiento.crear(TipoMovimiento.RETIRO,
                new BigDecimal("575"), new BigDecimal("1425"), "478758");
        when(registrarUseCase.ejecutar(any())).thenReturn(m);

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"numeroCuenta":"478758","tipoMovimiento":"RETIRO","valor":575}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoMovimiento").value("RETIRO"));
    }
}

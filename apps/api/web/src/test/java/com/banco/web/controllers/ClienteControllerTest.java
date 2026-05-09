package com.banco.web.controllers;

import com.banco.application.cliente.ActualizarClienteUseCase;
import com.banco.application.cliente.CrearClienteUseCase;
import com.banco.application.cliente.EliminarClienteUseCase;
import com.banco.domain.cliente.Cliente;
import com.banco.domain.cliente.ClienteRepository;
import com.banco.web.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
@Import({ClienteController.class, GlobalExceptionHandler.class})
class ClienteControllerTest {

    @Autowired MockMvc mockMvc;

    @MockBean CrearClienteUseCase     crearUseCase;
    @MockBean ActualizarClienteUseCase actualizarUseCase;
    @MockBean EliminarClienteUseCase  eliminarUseCase;
    @MockBean ClienteRepository       clienteRepository;

    @Test
    void listar_devuelve_lista_de_clientes() throws Exception {
        Cliente c = Cliente.crear("CLI001", "José Lema", "Masculino", 35,
                "1234567890", "Otavalo sn", "098254785", "1234");
        when(clienteRepository.listar()).thenReturn(List.of(c));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clienteId").value("CLI001"))
                .andExpect(jsonPath("$[0].nombre").value("José Lema"));
    }

    @Test
    void obtener_cliente_inexistente_devuelve_404() throws Exception {
        when(clienteRepository.buscarPorId("CLI999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/clientes/CLI999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crear_cliente_valida_campos_requeridos() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crear_cliente_exitoso_devuelve_201() throws Exception {
        Cliente c = Cliente.crear("CLI001", "José Lema", "Masculino", 35,
                "1234567890", "Otavalo sn", "098254785", "1234");
        when(crearUseCase.ejecutar(any())).thenReturn(c);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "clienteId":"CLI001","nombre":"José Lema",
                              "genero":"Masculino","edad":35,
                              "identificacion":"1234567890","direccion":"Otavalo sn",
                              "telefono":"098254785","contrasena":"1234"
                            }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value("CLI001"));
    }
}

package com.banco.web.controllers;

import com.banco.application.cliente.ActualizarClienteUseCase;
import com.banco.application.cliente.CrearClienteUseCase;
import com.banco.application.cliente.EliminarClienteUseCase;
import com.banco.domain.cliente.Cliente;
import com.banco.domain.cliente.ClienteRepository;
import com.banco.web.dto.request.ActualizarClienteRequest;
import com.banco.web.dto.request.CrearClienteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final CrearClienteUseCase     crearUseCase;
    private final ActualizarClienteUseCase actualizarUseCase;
    private final EliminarClienteUseCase  eliminarUseCase;
    private final ClienteRepository       clienteRepository;

    public ClienteController(CrearClienteUseCase crearUseCase,
                             ActualizarClienteUseCase actualizarUseCase,
                             EliminarClienteUseCase eliminarUseCase,
                             ClienteRepository clienteRepository) {
        this.crearUseCase      = crearUseCase;
        this.actualizarUseCase = actualizarUseCase;
        this.eliminarUseCase   = eliminarUseCase;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clienteRepository.listar();
    }

    @GetMapping("/{clienteId}")
    public Cliente obtener(@PathVariable String clienteId) {
        return clienteRepository.buscarPorId(clienteId)
                .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado: " + clienteId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente crear(@Valid @RequestBody CrearClienteRequest req) {
        return crearUseCase.ejecutar(new CrearClienteUseCase.Command(
                req.nombre(), req.genero(), req.edad(),
                req.identificacion(), req.direccion(), req.telefono(), req.contrasena()));
    }

    @PutMapping("/{clienteId}")
    public Cliente actualizar(@PathVariable String clienteId,
                              @Valid @RequestBody ActualizarClienteRequest req) {
        return actualizarUseCase.ejecutar(new ActualizarClienteUseCase.Command(
                clienteId, req.nombre(), req.genero(), req.edad(),
                req.identificacion(), req.direccion(), req.telefono()));
    }

    @PatchMapping("/{clienteId}")
    public Cliente patch(@PathVariable String clienteId,
                         @Valid @RequestBody ActualizarClienteRequest req) {
        return actualizarUseCase.ejecutar(new ActualizarClienteUseCase.Command(
                clienteId, req.nombre(), req.genero(), req.edad(),
                req.identificacion(), req.direccion(), req.telefono()));
    }

    @DeleteMapping("/{clienteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String clienteId) {
        eliminarUseCase.ejecutar(clienteId);
    }
}

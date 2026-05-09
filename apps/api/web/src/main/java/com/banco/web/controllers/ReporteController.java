package com.banco.web.controllers;

import com.banco.application.reporte.GenerarEstadoCuentaUseCase;
import com.banco.domain.reporte.EstadoCuenta;
import com.banco.domain.reporte.ReportePdfRenderer;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final GenerarEstadoCuentaUseCase generarUseCase;
    private final ReportePdfRenderer         pdfRenderer;

    public ReporteController(GenerarEstadoCuentaUseCase generarUseCase,
                             ReportePdfRenderer pdfRenderer) {
        this.generarUseCase = generarUseCase;
        this.pdfRenderer    = pdfRenderer;
    }

    @GetMapping("/estado-cuenta")
    public List<EstadoCuenta> estadoCuenta(
            @RequestParam String clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        return generarUseCase.ejecutar(query(clienteId, desde, hasta));
    }

    @GetMapping("/estado-cuenta/pdf")
    public ResponseEntity<byte[]> estadoCuentaPdf(
            @RequestParam String clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        List<EstadoCuenta> estados = generarUseCase.ejecutar(query(clienteId, desde, hasta));
        byte[] pdf = pdfRenderer.render(estados);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"estado-cuenta.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/estado-cuenta/base64")
    public Map<String, String> estadoCuentaBase64(
            @RequestParam String clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        List<EstadoCuenta> estados = generarUseCase.ejecutar(query(clienteId, desde, hasta));
        byte[] pdf = pdfRenderer.render(estados);
        return Map.of("base64", Base64.getEncoder().encodeToString(pdf));
    }

    private GenerarEstadoCuentaUseCase.Query query(String clienteId, LocalDate desde, LocalDate hasta) {
        Instant desdeInstant = desde.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant hastaInstant = hasta.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        return new GenerarEstadoCuentaUseCase.Query(clienteId, desdeInstant, hastaInstant);
    }
}

package com.banco.web.exception;

import com.banco.domain.shared.CupoDiarioExcedidoException;
import com.banco.domain.shared.DatosDuplicadosException;
import com.banco.domain.shared.EntidadConDependenciasException;
import com.banco.domain.shared.SaldoNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SaldoNoDisponibleException.class)
    public ProblemDetail handleSaldoNoDisponible(SaldoNoDisponibleException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setTitle("Saldo no disponible");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(CupoDiarioExcedidoException.class)
    public ProblemDetail handleCupoExcedido(CupoDiarioExcedidoException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setTitle("Cupo diario Excedido");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(EntidadConDependenciasException.class)
    public ProblemDetail handleConDependencias(EntidadConDependenciasException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Operación no permitida");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(DatosDuplicadosException.class)
    public ProblemDetail handleDatosDuplicados(DatosDuplicadosException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Datos duplicados");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setTitle("Recurso no encontrado");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadRequest(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Solicitud inválida");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Error de validación");
        pd.setDetail(ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .reduce("", (a, b) -> a.isBlank() ? b : a + "; " + b));
        return pd;
    }
}

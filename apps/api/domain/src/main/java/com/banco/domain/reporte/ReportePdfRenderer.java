package com.banco.domain.reporte;

import java.util.List;

/** Puerto (Strategy pattern): genera PDF a partir de los estados de cuenta. */
public interface ReportePdfRenderer {
    byte[] render(List<EstadoCuenta> estados);
}

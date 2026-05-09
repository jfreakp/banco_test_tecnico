package com.banco.infrastructure.pdf;

import com.banco.domain.reporte.EstadoCuenta;
import com.banco.domain.reporte.ReportePdfRenderer;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
public class OpenPdfReporteRenderer implements ReportePdfRenderer {

    @Override
    public byte[] render(List<EstadoCuenta> estados) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            doc.add(new Paragraph("Estado de Cuenta — Banco",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(Chunk.NEWLINE);

            for (EstadoCuenta ec : estados) {
                PdfPTable table = new PdfPTable(8);
                table.setWidthPercentage(100);
                String[] headers = {"Fecha","Cliente","N° Cuenta","Tipo","Saldo Inicial","Estado","Movimiento","Saldo Disponible"};
                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
                    table.addCell(cell);
                }

                ec.movimientos().forEach(m -> {
                    table.addCell(m.getFecha().toString());
                    table.addCell(ec.clienteNombre());
                    table.addCell(ec.numeroCuenta());
                    table.addCell(ec.tipoCuenta());
                    table.addCell(ec.saldoInicial().toPlainString());
                    table.addCell(String.valueOf(ec.estado()));
                    table.addCell(m.getValor().toPlainString());
                    table.addCell(m.getSaldo().toPlainString());
                });

                doc.add(table);
                doc.add(Chunk.NEWLINE);
            }

            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF", e);
        }
    }
}

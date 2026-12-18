package com.example.viajesajt.service;

import com.example.viajesajt.dto.reporte.ReporteTabla;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/**
 * Genera archivos Excel (.xlsx, Apache POI) y PDF (OpenHTMLtoPDF + Thymeleaf)
 * a partir de una estructura tabular genérica. Todo se produce en memoria:
 * no se escribe nada en la base de datos.
 */
@Service
@RequiredArgsConstructor
public class ReporteExportService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TemplateEngine templateEngine;

    public byte[] exportarExcel(ReporteTabla tabla) {
        try (Workbook libro = new XSSFWorkbook();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            Sheet hoja = libro.createSheet(nombreHoja(tabla.titulo()));

            CellStyle estiloTitulo = libro.createCellStyle();
            Font fuenteTitulo = libro.createFont();
            fuenteTitulo.setBold(true);
            fuenteTitulo.setFontHeightInPoints((short) 14);
            fuenteTitulo.setColor(IndexedColors.DARK_BLUE.getIndex());
            estiloTitulo.setFont(fuenteTitulo);

            CellStyle estiloSubtitulo = libro.createCellStyle();
            Font fuenteSubtitulo = libro.createFont();
            fuenteSubtitulo.setItalic(true);
            fuenteSubtitulo.setFontHeightInPoints((short) 10);
            fuenteSubtitulo.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            estiloSubtitulo.setFont(fuenteSubtitulo);

            CellStyle estiloCabecera = libro.createCellStyle();
            Font fuenteCabecera = libro.createFont();
            fuenteCabecera.setBold(true);
            fuenteCabecera.setColor(IndexedColors.WHITE.getIndex());
            estiloCabecera.setFont(fuenteCabecera);
            estiloCabecera.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            estiloCabecera.setAlignment(HorizontalAlignment.CENTER);
            estiloCabecera.setBorderBottom(BorderStyle.THIN);

            int totalColumnas = Math.max(1, tabla.columnas().size());

            Row filaTitulo = hoja.createRow(0);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue(tabla.titulo());
            celdaTitulo.setCellStyle(estiloTitulo);

            Row filaSubtitulo = hoja.createRow(1);
            Cell celdaSubtitulo = filaSubtitulo.createCell(0);
            celdaSubtitulo.setCellValue((tabla.subtitulo() != null ? tabla.subtitulo() + " · " : "")
                    + "Generado el " + LocalDate.now().format(FECHA) + " · Viajes AJT");
            celdaSubtitulo.setCellStyle(estiloSubtitulo);

            Row filaCabecera = hoja.createRow(3);
            for (int i = 0; i < tabla.columnas().size(); i++) {
                Cell celda = filaCabecera.createCell(i);
                celda.setCellValue(tabla.columnas().get(i));
                celda.setCellStyle(estiloCabecera);
            }

            int numeroFila = 4;
            for (var fila : tabla.filas()) {
                Row row = hoja.createRow(numeroFila++);
                for (int i = 0; i < fila.size(); i++) {
                    escribirCelda(row.createCell(i), fila.get(i));
                }
            }

            for (int i = 0; i < totalColumnas; i++) {
                hoja.autoSizeColumn(i);
                hoja.setColumnWidth(i, Math.min(hoja.getColumnWidth(i) + 900, 15000));
            }

            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el archivo Excel del reporte.", ex);
        }
    }

    public byte[] exportarPdf(ReporteTabla tabla) {
        Context contexto = new Context();
        contexto.setVariable("titulo", tabla.titulo());
        contexto.setVariable("subtitulo", tabla.subtitulo());
        contexto.setVariable("generado", LocalDate.now().format(FECHA));
        contexto.setVariable("columnas", tabla.columnas());
        contexto.setVariable("filas", tabla.filas());

        String html = templateEngine.process("admin/reportes/pdf_reporte", contexto);

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(salida);
            builder.run();
            return salida.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el archivo PDF del reporte.", ex);
        }
    }

    private void escribirCelda(Cell celda, Object valor) {
        if (valor == null) {
            celda.setCellValue("");
        } else if (valor instanceof Number numero) {
            celda.setCellValue(numero.doubleValue());
        } else {
            celda.setCellValue(String.valueOf(valor));
        }
    }

    private String nombreHoja(String titulo) {
        String limpio = titulo != null ? titulo.replaceAll("[\\\\/?*\\[\\]:]", " ") : "Reporte";
        return limpio.length() > 31 ? limpio.substring(0, 31) : limpio;
    }
}

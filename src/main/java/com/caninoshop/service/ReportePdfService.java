package com.caninoshop.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service // Genera el PDF del reporte de ventas (HU20) con la biblioteca OpenPDF.
@RequiredArgsConstructor
public class ReportePdfService {

    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private static final Font SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 10);

    private final ReporteService reporteService;
    private final MessageSource messageSource;

    public byte[] generar(LocalDate fechaInicio, LocalDate fechaFin, Locale locale) {
        long totalPedidos = reporteService.getTotalPedidos(fechaInicio, fechaFin);
        double montoVendido = reporteService.getMontoVendido(fechaInicio, fechaFin);
        double promedio = reporteService.getPromedioPorPedido(totalPedidos, montoVendido);

        var salida = new ByteArrayOutputStream();
        var documento = new Document(PageSize.LETTER);
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            documento.add(new Paragraph("CaninoShop - " + texto("reporte.titulo", locale), TITULO));
            documento.add(new Paragraph(periodo(fechaInicio, fechaFin, locale), NORMAL));

            var resumen = tabla(locale, "reporte.resumen.pedidos", "reporte.resumen.monto", "reporte.resumen.promedio");
            fila(resumen, String.valueOf(totalPedidos), monto(montoVendido), monto(promedio));
            documento.add(resumen);

            agregarSeccion(documento, locale, "reporte.estado.titulo",
                    reporteService.getVentasPorEstado(fechaInicio, fechaFin),
                    "pedido.columna.estado", "reporte.estado.cantidad", "reporte.estado.monto");
            agregarSeccion(documento, locale, "reporte.top.titulo",
                    reporteService.getProductosMasVendidos(fechaInicio, fechaFin),
                    "carrito.producto", "reporte.top.unidades", "reporte.top.ingresos");

            documento.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No fue posible generar el PDF del reporte.", e);
        }
        return salida.toByteArray();
    }

    // Cada fila llega como [nombre, cantidad, monto].
    private void agregarSeccion(Document documento, Locale locale, String titulo,
            List<Object[]> filas, String... columnas) throws DocumentException {
        var encabezado = new Paragraph(texto(titulo, locale), SUBTITULO);
        encabezado.setSpacingBefore(18);
        documento.add(encabezado);

        if (filas.isEmpty()) {
            documento.add(new Paragraph(texto("reporte.vacio", locale), NORMAL));
            return;
        }
        var tabla = tabla(locale, columnas);
        for (Object[] datos : filas) {
            fila(tabla, String.valueOf(datos[0]), String.valueOf(datos[1]),
                    monto(((Number) datos[2]).doubleValue()));
        }
        documento.add(tabla);
    }

    private PdfPTable tabla(Locale locale, String... columnas) {
        var tabla = new PdfPTable(columnas.length);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);
        for (String columna : columnas) {
            var celda = new PdfPCell(new Phrase(texto(columna, locale), NEGRITA));
            celda.setBackgroundColor(new Color(233, 236, 239));
            celda.setPadding(6);
            tabla.addCell(celda);
        }
        return tabla;
    }

    // La primera columna va a la izquierda y los números a la derecha.
    private void fila(PdfPTable tabla, String... valores) {
        for (int i = 0; i < valores.length; i++) {
            var celda = new PdfPCell(new Phrase(valores[i], NORMAL));
            celda.setPadding(5);
            celda.setHorizontalAlignment(i == 0 ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
            tabla.addCell(celda);
        }
    }

    private String periodo(LocalDate inicio, LocalDate fin, Locale locale) {
        if (inicio == null && fin == null) {
            return texto("reporte.periodo.todo", locale);
        }
        String desde = inicio == null ? "" : texto("reporte.periodo.desde", locale) + " " + inicio + "  ";
        String hasta = fin == null ? "" : texto("reporte.periodo.hasta", locale) + " " + fin;
        return desde + hasta;
    }

    // Las fuentes estándar del PDF no tienen el símbolo del colón, por eso se usa CRC.
    private String monto(double valor) {
        return "CRC " + new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US)).format(valor);
    }

    private String texto(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, locale);
    }
}

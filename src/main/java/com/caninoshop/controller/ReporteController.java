package com.caninoshop.controller;

import com.caninoshop.service.ReportePdfService;
import com.caninoshop.service.ReporteService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller // Atiende la pantalla de reportes de ventas (HU20).
@RequiredArgsConstructor // Genera el constructor para las dependencias obligatorias.
@RequestMapping("/reporte") // Define la ruta base de los reportes.
public class ReporteController {

    // Se comunica con la capa de servicio.
    private final ReporteService reporteService;
    private final ReportePdfService reportePdfService;
    private final MessageSource messageSource;

    @GetMapping("/ventas") // Muestra el resumen de ventas del rango de fechas indicado.
    public String ventas(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
            Model model) {

        // Conserva los filtros para mostrarlos de nuevo en el formulario.
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);

        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            model.addAttribute("error", messageSource.getMessage(
                    "reporte.error.fechas", null, LocaleContextHolder.getLocale()));
            return "reporte/ventas";
        }

        long totalPedidos = reporteService.getTotalPedidos(fechaInicio, fechaFin);
        double montoVendido = reporteService.getMontoVendido(fechaInicio, fechaFin);

        model.addAttribute("totalPedidos", totalPedidos);
        model.addAttribute("montoVendido", montoVendido);
        model.addAttribute("promedioPedido", reporteService.getPromedioPorPedido(totalPedidos, montoVendido));
        model.addAttribute("ventasPorEstado", reporteService.getVentasPorEstado(fechaInicio, fechaFin));
        model.addAttribute("productosTop", reporteService.getProductosMasVendidos(fechaInicio, fechaFin));
        return "reporte/ventas";
    }

    @GetMapping("/ventas/pdf") // Descarga en PDF el mismo reporte que se ve en pantalla.
    public ResponseEntity<byte[]> ventasPdf(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin) {

        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            return ResponseEntity.badRequest().build();
        }

        byte[] pdf = reportePdfService.generar(fechaInicio, fechaFin, LocaleContextHolder.getLocale());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("reporte-ventas.pdf").build().toString())
                .body(pdf);
    }
}

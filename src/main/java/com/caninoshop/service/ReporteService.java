package com.caninoshop.service;

import com.caninoshop.repository.DetallePedidoRepository;
import com.caninoshop.repository.PedidoRepository;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service // Lógica de los reportes de ventas (HU20).
@RequiredArgsConstructor // Genera el constructor con los repositorios requeridos.
public class ReporteService {

    // Si no se indica una fecha, el reporte abarca todo el historial de pedidos.
    private static final LocalDate FECHA_MINIMA = LocalDate.of(2000, 1, 1);
    private static final LocalDate FECHA_MAXIMA = LocalDate.of(2100, 1, 1);

    // Repositorios que consultan los pedidos y sus líneas.
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    // Cantidad de pedidos registrados en el rango.
    @Transactional(readOnly = true)
    public long getTotalPedidos(LocalDate fechaInicio, LocalDate fechaFin) {
        Long total = pedidoRepository.contarPedidosEntre(inicio(fechaInicio), fin(fechaFin));
        return total != null ? total : 0L;
    }

    // Monto total vendido en el rango.
    @Transactional(readOnly = true)
    public double getMontoVendido(LocalDate fechaInicio, LocalDate fechaFin) {
        Double monto = pedidoRepository.sumarVentasEntre(inicio(fechaInicio), fin(fechaFin));
        return monto != null ? monto : 0.0;
    }

    // Promedio por pedido; si no hay pedidos devuelve cero para evitar dividir entre cero.
    public double getPromedioPorPedido(long totalPedidos, double montoVendido) {
        return totalPedidos == 0 ? 0.0 : montoVendido / totalPedidos;
    }

    // Pedidos y monto agrupados por estado: [nombre del estado, cantidad, monto].
    @Transactional(readOnly = true)
    public List<Object[]> getVentasPorEstado(LocalDate fechaInicio, LocalDate fechaFin) {
        return pedidoRepository.resumenPorEstado(inicio(fechaInicio), fin(fechaFin));
    }

    // Los 5 productos más vendidos: [nombre del producto, unidades, ingresos].
    @Transactional(readOnly = true)
    public List<Object[]> getProductosMasVendidos(LocalDate fechaInicio, LocalDate fechaFin) {
        return detallePedidoRepository.productosMasVendidos(inicio(fechaInicio), fin(fechaFin));
    }

    // La fecha inicial se incluye desde las 00:00.
    private Date inicio(LocalDate fecha) {
        return java.sql.Date.valueOf(fecha != null ? fecha : FECHA_MINIMA);
    }

    // La fecha final se maneja como límite exclusivo para incluir todo ese día.
    private Date fin(LocalDate fecha) {
        return java.sql.Date.valueOf((fecha != null ? fecha : FECHA_MAXIMA).plusDays(1));
    }
}

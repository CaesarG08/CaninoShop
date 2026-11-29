package com.caninoshop.repository;

import com.caninoshop.domain.DetallePedido;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository // Indica que esta interfaz accede a los datos de las líneas del pedido.
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    // Consulta los productos de un pedido y los ordena por código de detalle.
    List<DetallePedido> findByIdPedidoOrderByIdDetallePedidoAsc(Long idPedido);

    // HU20: los 5 productos más vendidos en el rango de fechas; cada fila trae
    // nombre del producto, unidades vendidas e ingresos generados.
    @Query(nativeQuery = true, value = "SELECT pr.nombre, SUM(d.cantidad), SUM(d.cantidad * d.precio) "
            + "FROM detalle_pedido d "
            + "JOIN pedido p ON p.id_pedido = d.id_pedido "
            + "JOIN producto pr ON pr.id_producto = d.id_producto "
            + "WHERE p.fecha_pedido >= :fechaInicio AND p.fecha_pedido < :fechaFin "
            + "GROUP BY pr.id_producto, pr.nombre "
            + "ORDER BY SUM(d.cantidad) DESC, pr.nombre "
            + "LIMIT 5")
    List<Object[]> productosMasVendidos(
            @Param("fechaInicio") Date fechaInicio,
            @Param("fechaFin") Date fechaFin
    );
}

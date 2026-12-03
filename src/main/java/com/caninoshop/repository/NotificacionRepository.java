package com.caninoshop.repository;

import com.caninoshop.domain.Notificacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByIdUsuarioOrderByFechaDesc(Long idUsuario);

    long countByIdUsuarioAndLeidaFalse(Long idUsuario);

    Optional<Notificacion> findByIdNotificacionAndIdUsuario(Long idNotificacion, Long idUsuario);
}

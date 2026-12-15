package com.caninoshop.service;

import com.caninoshop.domain.Notificacion;
import com.caninoshop.repository.NotificacionRepository;
import com.caninoshop.repository.UsuarioRepository;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public void notificarCambioEstado(Long idUsuario, Long idPedido, String nuevoEstado) {
        Notificacion notificacion = new Notificacion();
        notificacion.setIdUsuario(idUsuario);
        notificacion.setIdPedido(idPedido);
        notificacion.setMensaje("El pedido CS-" + idPedido + " ahora está " + nuevoEstado + ".");
        notificacion.setFecha(new Date());
        notificacion.setLeida(false);
        notificacionRepository.save(notificacion);
    }

    @Transactional(readOnly = true)
    public List<Notificacion> listar(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(usuario -> notificacionRepository.findByIdUsuarioOrderByFechaDesc(
                        usuario.getIdUsuario().longValue()))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public long contarNoLeidas(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(usuario -> notificacionRepository.countByIdUsuarioAndLeidaFalse(
                        usuario.getIdUsuario().longValue()))
                .orElse(0L);
    }

    @Transactional
    public boolean marcarLeida(String correo, Long idNotificacion) {
        return usuarioRepository.findByCorreo(correo)
                .flatMap(usuario -> notificacionRepository.findByIdNotificacionAndIdUsuario(
                        idNotificacion, usuario.getIdUsuario().longValue()))
                .map(notificacion -> {
                    notificacion.setLeida(true);
                    return true;
                })
                .orElse(false);
    }
}

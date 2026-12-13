package com.caninoshop.controller;

import com.caninoshop.service.NotificacionService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    public String listado(Principal principal, Model model) {
        model.addAttribute("notificaciones", notificacionService.listar(principal.getName()));
        return "notificacion/listado";
    }

    @PostMapping("/{idNotificacion}/leida")
    public String marcarLeida(@PathVariable Long idNotificacion,
            Principal principal, RedirectAttributes redirectAttributes) {
        if (!notificacionService.marcarLeida(principal.getName(), idNotificacion)) {
            redirectAttributes.addFlashAttribute("error", "La notificación solicitada no existe.");
        }
        return "redirect:/notificaciones";
    }
}

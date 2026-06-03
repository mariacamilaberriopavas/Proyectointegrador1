package com.nominet.gestion_empresas.controller;

import com.nominet.gestion_empresas.model.ColillaPago;
import com.nominet.gestion_empresas.model.Empleado;
import com.nominet.gestion_empresas.model.Usuario;
import com.nominet.gestion_empresas.repository.ColillaPagoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/colilla")
public class ColillaController {

    @Autowired
    private ColillaPagoRepository colillaPagoRepository;

    @GetMapping("/consultar")
    public String consultarColilla(@RequestParam(required = false) String periodoInicio,
                                   @RequestParam(required = false) String periodoFin,
                                   HttpSession session, Model model) {

        Usuario usuario = verificarSesion(session);
        if (usuario == null) return "redirect:/login";

        model.addAttribute("usuario", usuario);

        if (periodoInicio != null && !periodoInicio.isEmpty()
                && periodoFin != null && !periodoFin.isEmpty()) {
            try {
                LocalDate inicio = LocalDate.parse(periodoInicio, DateTimeFormatter.ISO_LOCAL_DATE);
                LocalDate fin    = LocalDate.parse(periodoFin,    DateTimeFormatter.ISO_LOCAL_DATE);

                Empleado emp = usuario.getEmpleado();

                // Traer TODAS las colillas del empleado y filtrar en Java
                List<ColillaPago> todas = colillaPagoRepository.findByEmpleado(emp);

                List<ColillaPago> colillas = todas.stream()
                        .filter(c -> !c.getPeriodoInicio().isAfter(fin)
                                  && !c.getPeriodoFin().isBefore(inicio))
                        .collect(Collectors.toList());

                if (colillas.isEmpty()) {
                    model.addAttribute("mensaje", "No hay colillas registradas para el período seleccionado.");
                } else {
                    model.addAttribute("colilla", colillas.get(0));
                }

            } catch (Exception e) {
                model.addAttribute("error", "Error al consultar: " + e.getMessage());
            }
        }

        return "colilla/consulta";
    }

    private Usuario verificarSesion(HttpSession session) {
        return (Usuario) session.getAttribute("usuarioLogueado");
    }
}
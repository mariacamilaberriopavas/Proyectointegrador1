package com.nominet.gestion_empresas.controller;

import com.nominet.gestion_empresas.dto.ReporteEmpleadoDTO;
import com.nominet.gestion_empresas.dto.ReporteGeneralDTO;
import com.nominet.gestion_empresas.model.*;
import com.nominet.gestion_empresas.repository.EmpleadoRepository;
import com.nominet.gestion_empresas.repository.EmpresaRepository;
import com.nominet.gestion_empresas.repository.UsuarioRepository;
import com.nominet.gestion_empresas.service.EmpleadoService;
import com.nominet.gestion_empresas.service.EmpresaService;
import com.nominet.gestion_empresas.service.ReportService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/reportes")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private EmpresaService empresaService;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ── Dashboard de Reportes ─────────────────────────────
    @GetMapping("")
    public String mostrarReportes(HttpSession session, Model model) {
        Object usuarioObj = session.getAttribute("usuarioLogueado");
        Object empresaObj = session.getAttribute("empresaLogueada");

        if (usuarioObj == null && empresaObj == null) {
            return "redirect:/login";
        }

        Empresa empresa = null;
        Usuario usuario = null;
        String rol = null;

        if (empresaObj != null) {
            empresa = (Empresa) empresaObj;
            rol = "ADMIN";
        } else if (usuarioObj != null) {
            usuario = (Usuario) usuarioObj;
            rol = usuario.getRol();
            if (usuario.getEmpleado() != null) {
                empresa = usuario.getEmpleado().getEmpresa();
            }
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("empresa", empresa);
        model.addAttribute("rol", rol);
        model.addAttribute("fechaInicio", LocalDate.now().minusMonths(1));
        model.addAttribute("fechaFin", LocalDate.now());

        return "reportes/dashboard";
    }

    // ── Generar Reporte (POST) ────────────────────────────
    @PostMapping("/generar")
    public String generarReporte(
            @RequestParam String tipoReporte,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            HttpSession session,
            Model model,
            RedirectAttributes flash) {

        Object usuarioObj = session.getAttribute("usuarioLogueado");
        Object empresaObj = session.getAttribute("empresaLogueada");

        if (usuarioObj == null && empresaObj == null) {
            return "redirect:/login";
        }

        Empresa empresa = null;
        Usuario usuario = null;
        String rol = null;

        if (empresaObj != null) {
            empresa = (Empresa) empresaObj;
            rol = "ADMIN";
        } else if (usuarioObj != null) {
            usuario = (Usuario) usuarioObj;
            rol = usuario.getRol();
            if (usuario.getEmpleado() != null) {
                empresa = usuario.getEmpleado().getEmpresa();
            }
        }

        try {
            // Validar rango de fechas
            if (fechaInicio.isAfter(fechaFin)) {
                flash.addFlashAttribute("error", "La fecha de inicio no puede ser posterior a la fecha final");
                return "redirect:/reportes";
            }

            if (tipoReporte.equals("individual")) {
                // Reporte individual del empleado logueado
                if (usuario == null || usuario.getEmpleado() == null) {
                    flash.addFlashAttribute("error", "No tienes permiso para generar reportes individuales");
                    return "redirect:/reportes";
                }

                Integer idEmpleado = usuario.getEmpleado().getIdempleados();
                List<ReporteEmpleadoDTO> reportes = reportService.generarReporteEmpleado(
                        idEmpleado, fechaInicio, fechaFin);

                model.addAttribute("reportes", reportes);
                model.addAttribute("tipoReporte", "individual");
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresa", empresa);
                model.addAttribute("rol", rol);
                model.addAttribute("fechaInicio", fechaInicio);
                model.addAttribute("fechaFin", fechaFin);

                return "reportes/resultado";

            } else if (tipoReporte.equals("empresa")) {
                // Reporte general de la empresa (solo admin)
                if (rol == null || (!rol.equals("ADMIN") && !rol.equals("SUPER_ADMIN"))) {
                    flash.addFlashAttribute("error", "No tienes permiso para generar reportes de empresa");
                    return "redirect:/reportes";
                }

                List<ReporteGeneralDTO> reportes = reportService.generarReporteEmpresa(
                        empresa, fechaInicio, fechaFin);

                // Generar resumen
                Map<String, BigDecimal> resumen = reportService.generarResumenPagos(
                        empresa, fechaInicio, fechaFin);

                model.addAttribute("reportesGenerales", reportes);
                model.addAttribute("resumen", resumen);
                model.addAttribute("tipoReporte", "empresa");
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresa", empresa);
                model.addAttribute("rol", rol);
                model.addAttribute("fechaInicio", fechaInicio);
                model.addAttribute("fechaFin", fechaFin);

                return "reportes/resultado-empresa";

            } else {
                flash.addFlashAttribute("error", "Tipo de reporte no válido");
                return "redirect:/reportes";
            }

        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al generar el reporte: " + e.getMessage());
            return "redirect:/reportes";
        }
    }

    // ── Exportar Reporte a CSV (Empleado) ──────────────────
    @GetMapping("/exportar/individual")
    public ResponseEntity<String> exportarReporteIndividual(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (usuario == null || usuario.getEmpleado() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            Integer idEmpleado = usuario.getEmpleado().getIdempleados();
            List<ReporteEmpleadoDTO> reportes = reportService.generarReporteEmpleado(
                    idEmpleado, fechaInicio, fechaFin);

            String csv = reportService.exportarReporteEmpleadoCSV(reportes);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment",
                    "reporte_" + usuario.getEmpleado().getNombre() + "_" + LocalDate.now() + ".csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ── Exportar Reporte a CSV (Empresa - Admin) ────────────
    @GetMapping("/exportar/empresa")
    public ResponseEntity<String> exportarReporteEmpresa(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            HttpSession session) {

        Object usuarioObj = session.getAttribute("usuarioLogueado");
        Object empresaObj = session.getAttribute("empresaLogueada");
        Empresa empresa = null;
        String rol = null;

        if (empresaObj != null) {
            empresa = (Empresa) empresaObj;
            rol = "ADMIN";
        } else if (usuarioObj != null) {
            Usuario usuario = (Usuario) usuarioObj;
            rol = usuario.getRol();
            if (usuario.getEmpleado() != null) {
                empresa = usuario.getEmpleado().getEmpresa();
            }
        }

        if (empresa == null || (rol == null || (!rol.equals("ADMIN") && !rol.equals("SUPER_ADMIN")))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            List<ReporteGeneralDTO> reportes = reportService.generarReporteEmpresa(
                    empresa, fechaInicio, fechaFin);

            String csv = reportService.exportarReporteGeneralCSV(reportes);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment",
                    "reporte_empresa_" + empresa.getNombre() + "_" + LocalDate.now() + ".csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ── Exportar Resumen a CSV (Empresa - Admin) ───────────
    @GetMapping("/exportar/resumen")
    public ResponseEntity<String> exportarResumenPagos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            HttpSession session) {

        Object usuarioObj = session.getAttribute("usuarioLogueado");
        Object empresaObj = session.getAttribute("empresaLogueada");
        Empresa empresa = null;
        String rol = null;

        if (empresaObj != null) {
            empresa = (Empresa) empresaObj;
            rol = "ADMIN";
        } else if (usuarioObj != null) {
            Usuario usuario = (Usuario) usuarioObj;
            rol = usuario.getRol();
            if (usuario.getEmpleado() != null) {
                empresa = usuario.getEmpleado().getEmpresa();
            }
        }

        if (empresa == null || (rol == null || (!rol.equals("ADMIN") && !rol.equals("SUPER_ADMIN")))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            Map<String, BigDecimal> resumen = reportService.generarResumenPagos(
                    empresa, fechaInicio, fechaFin);

            String csv = reportService.exportarResumenPagosCSV(resumen);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment",
                    "resumen_pagos_" + empresa.getNombre() + "_" + LocalDate.now() + ".csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csv);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

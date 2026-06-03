package com.nominet.gestion_empresas.controller;

import com.nominet.gestion_empresas.model.*;
import com.nominet.gestion_empresas.repository.EmpleadoRepository;
import com.nominet.gestion_empresas.repository.HorasExtrasRepository;
import com.nominet.gestion_empresas.service.ReportService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/reportes")
public class ReportController {

    @Autowired private ReportService reportService;
    @Autowired private EmpleadoRepository empleadoRepository;
    @Autowired private HorasExtrasRepository horasExtrasRepository;

    // ── Dashboard reportes (encargado nómina) ─────────────
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) return "redirect:/login";
        Empresa empresa = usuario.getEmpleado().getEmpresa();
        model.addAttribute("usuario", usuario);
        model.addAttribute("empresa", empresa);
        model.addAttribute("empleados", empleadoRepository.findByEmpresa(empresa));
        return "reportes/dashboard";
    }

    // ── Reporte por empleado (nómina) ─────────────────────
    @GetMapping("/empleado")
    public String reporteEmpleado(
            @RequestParam Integer idEmpleado,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) return "redirect:/login";
        List<Map<String, Object>> datos = reportService.reporteEmpleado(idEmpleado, inicio, fin);
        model.addAttribute("datos", datos);
        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);
        model.addAttribute("usuario", usuario);
        return "reportes/resultado-empleado";
    }

    // ── Reporte general empresa (nómina) ──────────────────
    @GetMapping("/empresa")
    public String reporteEmpresa(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) return "redirect:/login";
        Empresa empresa = usuario.getEmpleado().getEmpresa();
        model.addAttribute("datos", reportService.reporteEmpresa(empresa, inicio, fin));
        model.addAttribute("resumen", reportService.resumenEmpresa(empresa, inicio, fin));
        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);
        model.addAttribute("usuario", usuario);
        model.addAttribute("empresa", empresa);
        return "reportes/resultado-empresa";
    }

    // ── Dashboard reportes (admin empresa) ────────────────
    @GetMapping("/empresa-admin")
    public String dashboardAdmin(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            HttpSession session, Model model) {
        Empresa empresa = (Empresa) session.getAttribute("empresaLogueada");
        if (empresa == null) return "redirect:/login";
        model.addAttribute("empresa", empresa);
        if (inicio != null && fin != null) {
            model.addAttribute("datos", reportService.reporteEmpresa(empresa, inicio, fin));
            model.addAttribute("resumen", reportService.resumenEmpresa(empresa, inicio, fin));
            model.addAttribute("inicio", inicio);
            model.addAttribute("fin", fin);
        }
        return "reportes/empresa-admin";
    }

    // ── Seguimiento horas extras (admin empresa) ──────────
    @GetMapping("/horas-extras-admin")
    public String horasExtrasAdmin(HttpSession session, Model model) {
        Empresa empresa = (Empresa) session.getAttribute("empresaLogueada");
        if (empresa == null) return "redirect:/login";
        List<Empleado> empleados = empleadoRepository.findByEmpresa(empresa);
        Map<String, List<HorasExtras>> mapaHE = new LinkedHashMap<>();
        for (Empleado e : empleados) {
            List<HorasExtras> he = horasExtrasRepository.findByEmpleado(e);
            if (!he.isEmpty()) mapaHE.put(e.getNombre(), he);
        }
        model.addAttribute("mapaHE", mapaHE);
        model.addAttribute("empresa", empresa);
        return "reportes/horas-extras-admin";
    }

    // ── Exportar CSV (admin empresa) ──────────────────────
    @GetMapping("/empresa-admin/csv")
    public ResponseEntity<byte[]> exportarCSV(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            HttpSession session) throws Exception {
        Empresa empresa = (Empresa) session.getAttribute("empresaLogueada");
        if (empresa == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        String csv = reportService.exportarCSV(reportService.reporteEmpresa(empresa, inicio, fin));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"reporte_" + inicio + "_" + fin + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.getBytes());
    }
}
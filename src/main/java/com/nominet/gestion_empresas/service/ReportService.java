package com.nominet.gestion_empresas.service;

import com.nominet.gestion_empresas.dto.ReporteEmpleadoDTO;
import com.nominet.gestion_empresas.dto.ReporteGeneralDTO;
import com.nominet.gestion_empresas.model.*;
import com.nominet.gestion_empresas.repository.*;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private ColillaPagoRepository colillaPagoRepository;

    @Autowired
    private HorasExtrasRepository horasExtrasRepository;

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    /**
     * Genera un reporte para un empleado específico filtrado por período
     */
    public List<ReporteEmpleadoDTO> generarReporteEmpleado(Integer idEmpleado, LocalDate fechaInicio, LocalDate fechaFin) {
        Optional<Empleado> empleadoOpt = empleadoRepository.findById(idEmpleado);
        if (!empleadoOpt.isPresent()) {
            return new ArrayList<>();
        }

        Empleado empleado = empleadoOpt.get();
        List<ColillaPago> colillas = colillaPagoRepository.findByEmpleadoAndPeriodoRango(empleado, fechaInicio, fechaFin);

        List<ReporteEmpleadoDTO> reportes = new ArrayList<>();

        for (ColillaPago colilla : colillas) {
            // Obtener el contrato vigente en ese período
            List<Contrato> contratos = contratoRepository.findByEmpleado(empleado);
            String cargo = contratos.isEmpty() ? "N/A" : contratos.get(0).getCargo();

            ReporteEmpleadoDTO dto = new ReporteEmpleadoDTO(
                    empleado.getIdempleados(),
                    empleado.getNombre(),
                    empleado.getCedula().toString(),
                    cargo,
                    colilla.getPeriodoInicio(),
                    colilla.getPeriodoFin(),
                    colilla.getSalarioBase(),
                    colilla.getHorasExtras(),
                    colilla.getValorHorasExtras(),
                    colilla.getDeducciones(),
                    colilla.getTotalPagar()
            );

            reportes.add(dto);
        }

        return reportes;
    }

    /**
     * Genera un reporte general para toda una empresa filtrado por período (admin only)
     */
    public List<ReporteGeneralDTO> generarReporteEmpresa(Empresa empresa, LocalDate fechaInicio, LocalDate fechaFin) {
        List<ColillaPago> colillas = colillaPagoRepository.findByEmpresaAndPeriodoRango(empresa, fechaInicio, fechaFin);

        List<ReporteGeneralDTO> reportes = new ArrayList<>();

        // Agrupar por empleado para obtener información consolidada
        Map<Integer, List<ColillaPago>> porEmpleado = colillas.stream()
                .collect(Collectors.groupingBy(c -> c.getEmpleado().getIdempleados()));

        for (Map.Entry<Integer, List<ColillaPago>> entry : porEmpleado.entrySet()) {
            Integer idEmpleado = entry.getKey();
            List<ColillaPago> colillasEmpleado = entry.getValue();

            Empleado empleado = colillasEmpleado.get(0).getEmpleado();
            List<Contrato> contratos = contratoRepository.findByEmpleado(empleado);
            String cargo = contratos.isEmpty() ? "N/A" : contratos.get(0).getCargo();

            // Sumar totales del período
            BigDecimal totalSalario = colillasEmpleado.stream()
                    .map(ColillaPago::getSalarioBase)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalHorasExtras = colillasEmpleado.stream()
                    .map(ColillaPago::getHorasExtras)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalValorHorasExtras = colillasEmpleado.stream()
                    .map(ColillaPago::getValorHorasExtras)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalDeducciones = colillasEmpleado.stream()
                    .map(ColillaPago::getDeducciones)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalAPagar = colillasEmpleado.stream()
                    .map(ColillaPago::getTotalPagar)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            ReporteGeneralDTO dto = new ReporteGeneralDTO(
                    idEmpleado,
                    empleado.getNombre(),
                    empleado.getCedula().toString(),
                    cargo,
                    fechaInicio,
                    fechaFin,
                    totalSalario,
                    totalHorasExtras,
                    totalValorHorasExtras,
                    totalDeducciones,
                    totalAPagar
            );

            reportes.add(dto);
        }

        return reportes;
    }

    /**
     * Genera un resumen consolidado de pagos por período
     */
    public Map<String, BigDecimal> generarResumenPagos(Empresa empresa, LocalDate fechaInicio, LocalDate fechaFin) {
        List<ColillaPago> colillas = colillaPagoRepository.findByEmpresaAndPeriodoRango(empresa, fechaInicio, fechaFin);

        Map<String, BigDecimal> resumen = new LinkedHashMap<>();

        BigDecimal totalSalarios = colillas.stream()
                .map(ColillaPago::getSalarioBase)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalHorasExtras = colillas.stream()
                .map(ColillaPago::getValorHorasExtras)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDeducciones = colillas.stream()
                .map(ColillaPago::getDeducciones)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAPagar = colillas.stream()
                .map(ColillaPago::getTotalPagar)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        resumen.put("totalSalarios", totalSalarios);
        resumen.put("totalHorasExtras", totalHorasExtras);
        resumen.put("totalDeducciones", totalDeducciones);
        resumen.put("totalAPagar", totalAPagar);
        resumen.put("cantidadEmpleados", BigDecimal.valueOf(
                colillas.stream()
                        .map(c -> c.getEmpleado().getIdempleados())
                        .distinct()
                        .count()
        ));

        return resumen;
    }

    /**
     * Exporta reporte a CSV para empleado individual
     */
    public String exportarReporteEmpleadoCSV(List<ReporteEmpleadoDTO> reportes) throws Exception {
        StringWriter sw = new StringWriter();
        CSVFormat csvFormat = CSVFormat.DEFAULT.withHeader(
                "ID Empleado", "Nombre", "Cédula", "Cargo",
                "Período Inicio", "Período Fin",
                "Salario Base", "Horas Extras", "Valor Horas Extras",
                "Deducciones", "Total a Pagar"
        );

        CSVPrinter printer = new CSVPrinter(sw, csvFormat);

        for (ReporteEmpleadoDTO reporte : reportes) {
            printer.printRecord(
                    reporte.getIdempleados(),
                    reporte.getNombre(),
                    reporte.getCedula(),
                    reporte.getCargo(),
                    reporte.getPeriodoInicio(),
                    reporte.getPeriodoFin(),
                    reporte.getSalarioBase(),
                    reporte.getHorasExtras(),
                    reporte.getValorHorasExtras(),
                    reporte.getDeducciones(),
                    reporte.getTotalPagar()
            );
        }

        printer.flush();
        return sw.toString();
    }

    /**
     * Exporta reporte general a CSV (para administradores)
     */
    public String exportarReporteGeneralCSV(List<ReporteGeneralDTO> reportes) throws Exception {
        StringWriter sw = new StringWriter();
        CSVFormat csvFormat = CSVFormat.DEFAULT.withHeader(
                "ID Empleado", "Nombre", "Cédula", "Cargo",
                "Período Inicio", "Período Fin",
                "Salario Base", "Horas Extras", "Valor Horas Extras",
                "Deducciones", "Total a Pagar"
        );

        CSVPrinter printer = new CSVPrinter(sw, csvFormat);

        for (ReporteGeneralDTO reporte : reportes) {
            printer.printRecord(
                    reporte.getIdempleados(),
                    reporte.getNombre(),
                    reporte.getCedula(),
                    reporte.getCargo(),
                    reporte.getPeriodoInicio(),
                    reporte.getPeriodoFin(),
                    reporte.getSalarioBase(),
                    reporte.getHorasExtras(),
                    reporte.getValorHorasExtras(),
                    reporte.getDeducciones(),
                    reporte.getTotalPagar()
            );
        }

        printer.flush();
        return sw.toString();
    }

    /**
     * Exporta resumen de pagos a CSV
     */
    public String exportarResumenPagosCSV(Map<String, BigDecimal> resumen) throws Exception {
        StringWriter sw = new StringWriter();
        CSVFormat csvFormat = CSVFormat.DEFAULT.withHeader("Concepto", "Valor");

        CSVPrinter printer = new CSVPrinter(sw, csvFormat);

        printer.printRecord("Total Salarios", resumen.get("totalSalarios"));
        printer.printRecord("Total Horas Extras", resumen.get("totalHorasExtras"));
        printer.printRecord("Total Deducciones", resumen.get("totalDeducciones"));
        printer.printRecord("Total a Pagar", resumen.get("totalAPagar"));
        printer.printRecord("Cantidad de Empleados", resumen.get("cantidadEmpleados"));

        printer.flush();
        return sw.toString();
    }

    /**
     * Obtiene información de horas extras en un período
     */
    public List<HorasExtras> obtenerHorasExtrasPeriodo(Integer idEmpleado, LocalDate fechaInicio, LocalDate fechaFin) {
        Optional<Empleado> empleadoOpt = empleadoRepository.findById(idEmpleado);
        if (!empleadoOpt.isPresent()) {
            return new ArrayList<>();
        }

        Empleado empleado = empleadoOpt.get();
        return horasExtrasRepository.findByEmpleadoAndFechaBetween(empleado, fechaInicio, fechaFin);
    }
}

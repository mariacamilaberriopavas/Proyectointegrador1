package com.nominet.gestion_empresas.service;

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

    @Autowired private ColillaPagoRepository colillaPagoRepository;
    @Autowired private ContratoRepository contratoRepository;
    @Autowired private EmpleadoRepository empleadoRepository;

    public List<Map<String, Object>> reporteEmpleado(Integer idEmpleado,
                                                      LocalDate inicio, LocalDate fin) {
        Optional<Empleado> emp = empleadoRepository.findById(idEmpleado);
        if (!emp.isPresent()) return new ArrayList<>();
        List<ColillaPago> colillas =
                colillaPagoRepository.findByEmpleadoAndPeriodoRango(emp.get(), inicio, fin);
        return colillas.stream().map(c -> {
            List<Contrato> contratos = contratoRepository.findByEmpleado(c.getEmpleado());
            String cargo = contratos.isEmpty() ? "N/A" : contratos.get(0).getCargo();
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("nombre",           c.getEmpleado().getNombre());
            f.put("cedula",           c.getEmpleado().getCedula());
            f.put("cargo",            cargo);
            f.put("periodoInicio",    c.getPeriodoInicio());
            f.put("periodoFin",       c.getPeriodoFin());
            f.put("salarioBase",      c.getSalarioBase());
            f.put("horasExtras",      c.getHorasExtras());
            f.put("valorHorasExtras", c.getValorHorasExtras());
            f.put("deducciones",      c.getDeducciones());
            f.put("totalPagar",       c.getTotalPagar());
            return f;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> reporteEmpresa(Empresa empresa,
                                                      LocalDate inicio, LocalDate fin) {
        List<ColillaPago> colillas =
                colillaPagoRepository.findByEmpresaAndPeriodoRango(empresa, inicio, fin);
        Map<Integer, List<ColillaPago>> porEmpleado = colillas.stream()
                .collect(Collectors.groupingBy(c -> c.getEmpleado().getIdempleados()));
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (List<ColillaPago> lista : porEmpleado.values()) {
            Empleado e = lista.get(0).getEmpleado();
            List<Contrato> contratos = contratoRepository.findByEmpleado(e);
            String cargo = contratos.isEmpty() ? "N/A" : contratos.get(0).getCargo();
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("nombre",       e.getNombre());
            f.put("cedula",       e.getCedula());
            f.put("cargo",        cargo);
            f.put("totalSalario", suma(lista, ColillaPago::getSalarioBase));
            f.put("totalHE",      suma(lista, ColillaPago::getValorHorasExtras));
            f.put("totalDed",     suma(lista, ColillaPago::getDeducciones));
            f.put("totalPagar",   suma(lista, ColillaPago::getTotalPagar));
            resultado.add(f);
        }
        return resultado;
    }

    public Map<String, BigDecimal> resumenEmpresa(Empresa empresa,
                                                   LocalDate inicio, LocalDate fin) {
        List<ColillaPago> colillas =
                colillaPagoRepository.findByEmpresaAndPeriodoRango(empresa, inicio, fin);
        Map<String, BigDecimal> r = new LinkedHashMap<>();
        r.put("totalSalarios",    suma(colillas, ColillaPago::getSalarioBase));
        r.put("totalHorasExtras", suma(colillas, ColillaPago::getValorHorasExtras));
        r.put("totalDeducciones", suma(colillas, ColillaPago::getDeducciones));
        r.put("totalAPagar",      suma(colillas, ColillaPago::getTotalPagar));
        r.put("cantidadEmpleados", BigDecimal.valueOf(
                colillas.stream().map(c -> c.getEmpleado().getIdempleados())
                        .distinct().count()));
        return r;
    }

    public String exportarCSV(List<Map<String, Object>> filas) throws Exception {
        if (filas.isEmpty()) return "";
        StringWriter sw = new StringWriter();
        String[] headers = filas.get(0).keySet().toArray(new String[0]);
        CSVPrinter printer = new CSVPrinter(sw,
                CSVFormat.DEFAULT.builder().setHeader(headers).build());
        for (Map<String, Object> fila : filas) printer.printRecord(fila.values());
        printer.flush();
        return sw.toString();
    }

    private BigDecimal suma(List<ColillaPago> lista,
                            java.util.function.Function<ColillaPago, BigDecimal> getter) {
        return lista.stream().map(getter).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
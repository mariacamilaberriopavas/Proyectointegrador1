package com.nominet.gestion_empresas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReporteEmpleadoDTO {

    private Integer idempleados;
    private String nombre;
    private String cedula;
    private String cargo;
    private LocalDate periodoInicio;
    private LocalDate periodoFin;
    private BigDecimal salarioBase;
    private BigDecimal horasExtras;
    private BigDecimal valorHorasExtras;
    private BigDecimal deducciones;
    private BigDecimal totalPagar;

    public ReporteEmpleadoDTO() {}

    public ReporteEmpleadoDTO(Integer idempleados, String nombre, String cedula, String cargo,
                            LocalDate periodoInicio, LocalDate periodoFin,
                            BigDecimal salarioBase, BigDecimal horasExtras, BigDecimal valorHorasExtras,
                            BigDecimal deducciones, BigDecimal totalPagar) {
        this.idempleados = idempleados;
        this.nombre = nombre;
        this.cedula = cedula;
        this.cargo = cargo;
        this.periodoInicio = periodoInicio;
        this.periodoFin = periodoFin;
        this.salarioBase = salarioBase;
        this.horasExtras = horasExtras;
        this.valorHorasExtras = valorHorasExtras;
        this.deducciones = deducciones;
        this.totalPagar = totalPagar;
    }

    // Getters y Setters
    public Integer getIdempleados() {
        return idempleados;
    }

    public void setIdempleados(Integer idempleados) {
        this.idempleados = idempleados;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public LocalDate getPeriodoInicio() {
        return periodoInicio;
    }

    public void setPeriodoInicio(LocalDate periodoInicio) {
        this.periodoInicio = periodoInicio;
    }

    public LocalDate getPeriodoFin() {
        return periodoFin;
    }

    public void setPeriodoFin(LocalDate periodoFin) {
        this.periodoFin = periodoFin;
    }

    public BigDecimal getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(BigDecimal salarioBase) {
        this.salarioBase = salarioBase;
    }

    public BigDecimal getHorasExtras() {
        return horasExtras;
    }

    public void setHorasExtras(BigDecimal horasExtras) {
        this.horasExtras = horasExtras;
    }

    public BigDecimal getValorHorasExtras() {
        return valorHorasExtras;
    }

    public void setValorHorasExtras(BigDecimal valorHorasExtras) {
        this.valorHorasExtras = valorHorasExtras;
    }

    public BigDecimal getDeducciones() {
        return deducciones;
    }

    public void setDeducciones(BigDecimal deducciones) {
        this.deducciones = deducciones;
    }

    public BigDecimal getTotalPagar() {
        return totalPagar;
    }

    public void setTotalPagar(BigDecimal totalPagar) {
        this.totalPagar = totalPagar;
    }
}

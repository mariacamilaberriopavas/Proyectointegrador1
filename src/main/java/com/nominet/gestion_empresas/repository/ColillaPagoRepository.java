package com.nominet.gestion_empresas.repository;

import com.nominet.gestion_empresas.model.ColillaPago;
import com.nominet.gestion_empresas.model.Empleado;
import com.nominet.gestion_empresas.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ColillaPagoRepository extends JpaRepository<ColillaPago, Integer> {

    List<ColillaPago> findByEmpleado(Empleado empleado);

    Optional<ColillaPago> findByEmpleadoAndPeriodoInicioAndPeriodoFin(
            Empleado empleado, LocalDate periodoInicio, LocalDate periodoFin);

    @Query("SELECT c FROM ColillaPago c WHERE c.empleado = :empleado " +
           "AND c.periodoInicio <= :fin AND c.periodoFin >= :inicio " +
           "ORDER BY c.periodoInicio DESC")
    List<ColillaPago> findByEmpleadoEnRango(
            @Param("empleado") Empleado empleado,
            @Param("inicio")   LocalDate inicio,
            @Param("fin")      LocalDate fin);

    @Query("SELECT c FROM ColillaPago c WHERE c.empleado = :empleado " +
           "AND c.periodoInicio >= :fechaInicio AND c.periodoFin <= :fechaFin " +
           "ORDER BY c.periodoInicio DESC")
    List<ColillaPago> findByEmpleadoAndPeriodoRango(
            @Param("empleado")    Empleado empleado,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin")    LocalDate fechaFin);

    @Query("SELECT c FROM ColillaPago c WHERE c.empleado.empresa = :empresa " +
           "AND c.periodoInicio >= :fechaInicio AND c.periodoFin <= :fechaFin " +
           "ORDER BY c.periodoInicio DESC")
    List<ColillaPago> findByEmpresaAndPeriodoRango(
            @Param("empresa")     Empresa empresa,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin")    LocalDate fechaFin);
}
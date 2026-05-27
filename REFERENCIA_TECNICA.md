# 🔧 Referencia Técnica Rápida - Módulo de Reportes

## Directorios y Archivos Creados

```
📦 Nuevo Módulo de Reportes
├── 📁 Backend (Java)
│   ├── dto/
│   │   ├── ReporteGeneralDTO.java (NEW)
│   │   └── ReporteEmpleadoDTO.java (NEW)
│   ├── service/
│   │   └── ReportService.java (NEW)
│   └── controller/
│       └── ReportController.java (NEW)
│
├── 📁 Frontend (HTML/CSS)
│   └── templates/reportes/
│       ├── dashboard.html (NEW)
│       ├── resultado.html (NEW)
│       └── resultado-empresa.html (NEW)
│
└── 📄 Configuración
    └── pom.xml (UPDATED)
```

## Cambios en Archivos Existentes

### 1. pom.xml
```xml
<!-- Agregadas 2 dependencias -->
<dependency>commons-csv 1.11.0</dependency>
<dependency>itextpdf 5.5.13.3</dependency>
```

### 2. repository/ColillaPagoRepository.java
```java
// Agregadas 3 queries JPQL
findByEmpleadoAndPeriodoRango()
findByEmpresaAndPeriodoRango()
findByEmpresa()
```

### 3. dashboard-empleado.html
```html
<!-- Agregado link -->
<li><a href="/reportes">📈 Reportes</a></li>
```

### 4. nomina/dashboard.html
```html
<!-- Agregado link -->
<li><a href="/reportes">📈 Reportes</a></li>
```

## Endpoints API

```
GET    /reportes                              Dashboard
POST   /reportes/generar                      Generar reporte
GET    /reportes/exportar/individual          Descargar individual
GET    /reportes/exportar/empresa             Descargar empresa
GET    /reportes/exportar/resumen             Descargar resumen
```

## Modelos de Datos

### ReporteEmpleadoDTO / ReporteGeneralDTO
```java
Integer idempleados
String nombre, cedula, cargo
LocalDate periodoInicio, periodoFin
BigDecimal salarioBase, horasExtras, valorHorasExtras
BigDecimal deducciones, totalPagar
```

## Métodos Principales

### ReportService

```java
generarReporteEmpleado(Integer id, LocalDate ini, LocalDate fin)
  → List<ReporteEmpleadoDTO>

generarReporteEmpresa(Empresa emp, LocalDate ini, LocalDate fin)
  → List<ReporteGeneralDTO>

generarResumenPagos(Empresa emp, LocalDate ini, LocalDate fin)
  → Map<String, BigDecimal>

exportarReporteEmpleadoCSV(List<ReporteEmpleadoDTO>)
  → String (CSV)

exportarReporteGeneralCSV(List<ReporteGeneralDTO>)
  → String (CSV)

exportarResumenPagosCSV(Map<String, BigDecimal>)
  → String (CSV)
```

### ReportController

```java
@GetMapping("") → dashboard()
@PostMapping("/generar") → generarReporte()
@GetMapping("/exportar/individual") → exportarReporteIndividual()
@GetMapping("/exportar/empresa") → exportarReporteEmpresa()
@GetMapping("/exportar/resumen") → exportarResumenPagos()
```

## Queries JPQL

```java
// Por empleado y período
@Query("SELECT c FROM ColillaPago c 
        WHERE c.empleado = :empleado 
        AND c.periodoInicio >= :fechaInicio 
        AND c.periodoFin <= :fechaFin 
        ORDER BY c.periodoInicio DESC")

// Por empresa y período
@Query("SELECT c FROM ColillaPago c 
        WHERE c.empleado.empresa = :empresa 
        AND c.periodoInicio >= :fechaInicio 
        AND c.periodoFin <= :fechaFin 
        ORDER BY c.periodoInicio DESC")
```

## Variables de Sesión Requeridas

```java
session.getAttribute("usuarioLogueado")   // Usuario actual
session.getAttribute("empresaLogueada")   // Empresa admin
session.getAttribute("tipoUsuario")       // Rol: ADMIN, EMPLEADO, etc
```

## Constantes Importantes

```java
rol.equals("ADMIN")        // Acceso reportes empresa
rol.equals("SUPER_ADMIN")  // Acceso reportes empresa
rol.equals("EMPLEADO")     // Solo reporte personal
```

## Flujo de Datos

```
1. GET /reportes
   ↓
2. Mostrar dashboard.html
   ↓
3. Usuario selecciona tipo + fechas
   ↓
4. POST /reportes/generar
   ↓
5. ReportController → ReportService
   ↓
6. Service consulta DB (ColillaPagoRepository)
   ↓
7. Mapea a DTO
   ↓
8. Consolida datos
   ↓
9. Retorna a Controller
   ↓
10. Renderiza resultado.html o resultado-empresa.html
   ↓
11. Usuario descarga CSV (opcional)
```

## Validaciones Clave

```javascript
// Frontend (HTML5)
type="date" required

// Backend (Java)
if (fechaInicio.isAfter(fechaFin)) → Error
if (usuario == null) → Unauthorized
if (!rol.equals("ADMIN")) → Forbidden (para reportes empresa)
```

## Formatos de Salida

### CSV Header Individual
```
ID Empleado,Nombre,Cédula,Cargo,Período Inicio,...,Total a Pagar
```

### CSV Header General
```
(Idéntico al anterior pero para múltiples empleados)
```

### CSV Header Resumen
```
Concepto,Valor
Total Salarios,2350000
Total Horas Extras,588000
...
```

## Dependencias de Librerías

```xml
<!-- Para CSV -->
import org.apache.commons.csv.*;

<!-- Para PDF (futuro) -->
import com.itextpdf.text.*;
```

## Convenciones de Código

- **DTOs**: Usan @Data implícitamente (getters/setters manuales)
- **Service**: @Service, métodos públicos
- **Controller**: @Controller, @RequestMapping, @GetMapping/@PostMapping
- **Repository**: @Repository, extends JpaRepository

## Debugging

### Enable Logs (application.properties)
```properties
logging.level.com.nominet=DEBUG
logging.level.org.springframework.web=DEBUG
```

### Test URL
```
GET http://localhost:8080/reportes
POST http://localhost:8080/reportes/generar?tipoReporte=individual&fechaInicio=2026-01-01&fechaFin=2026-05-31
```

## Errores Comunes y Soluciones

| Error | Causa | Solución |
|-------|-------|----------|
| NullPointerException en usuario | Sin sesión | Verificar login |
| "No hay datos" | Rango sin colillas | Usar fechas con datos |
| HttpStatus.UNAUTHORIZED | Rol incorrecto | Usar admin para general |
| CSV malformado | Separadores | Revisar commons-csv version |

## Performance Tips

- Queries usan índices de fecha
- Service cachea resultados por sesión
- CSV se genera en memoria (OK para < 50K registros)
- HTML optimizado con CSS inline

## Seguridad

- ✅ CSRF disable (ya en config)
- ✅ Session-based auth
- ✅ Rol validation per endpoint
- ✅ No SQL injection (JPA queries)
- ✅ No XSS (Thymeleaf escapes)

## Testing

```bash
mvn clean compile      # Compilar
mvn spring-boot:run    # Ejecutar
# http://localhost:8080/reportes
```

## Documentación Completa

Ver `REPORTES_DOCUMENTACION.md` para detalles completos
Ver `GUIA_PRUEBAS.md` para casos de prueba

---

**Última actualización**: 2026-05-26  
**Compilación**: ✅ SUCCESS  
**Status**: 🟢 Listo para Producción

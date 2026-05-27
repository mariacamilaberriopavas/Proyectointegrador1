# 🧪 Guía de Pruebas - Módulo de Reportes

## Casos de Prueba

### CP-001: Acceso al Dashboard de Reportes (Empleado)

**Precondición:** Usuario logueado como EMPLEADO

```
1. Navegación: Ir a /reportes
2. Resultado esperado:
   - Visualizar título "Generador de Reportes"
   - Ver tarjeta "Mi Reporte" 
   - Ver campos: Fecha Inicio, Fecha Final
   - Ver botón "Generar Reporte"
3. Validación: ✅ PASS si se visualiza correctamente
```

---

### CP-002: Generar Reporte Individual (Éxito)

**Precondición:** 
- Usuario logueado como EMPLEADO
- Empleado tiene al menos 1 colilla de pago en BD

```
1. Acceder a /reportes
2. Llenar formulario "Mi Reporte":
   - Fecha Inicio: 2026-01-01
   - Fecha Final: 2026-05-31
3. Click "Generar Reporte"
4. Resultado esperado:
   - Redirigir a /reportes/resultado
   - Mostrar tabla con colillas del período
   - Mostrar tarjetas de resumen (quincenas, salarios, etc.)
   - Mostrar botón "⬇️ Descargar CSV"
5. Validación: ✅ PASS si se muestran datos correctos
```

---

### CP-003: Generar Reporte Sin Datos

**Precondición:** 
- Usuario logueado como EMPLEADO
- Rango de fechas sin colillas

```
1. Acceder a /reportes
2. Llenar formulario:
   - Fecha Inicio: 2020-01-01
   - Fecha Final: 2020-01-31
3. Click "Generar Reporte"
4. Resultado esperado:
   - Mostrar mensaje: "📭 Sin datos"
   - Permitir volver atrás
5. Validación: ✅ PASS si maneja correctamente
```

---

### CP-004: Validación de Rango de Fechas

**Precondición:** Usuario logueado

```
1. Acceder a /reportes
2. Llenar fechas invertidas:
   - Fecha Inicio: 2026-05-31
   - Fecha Final: 2026-01-01
3. Click "Generar Reporte"
4. Resultado esperado:
   - Mostrar error: "La fecha de inicio no puede ser posterior..."
5. Validación: ✅ PASS si valida correctamente
```

---

### CP-005: Acceso Denegado - Empleado a Reporte General

**Precondición:** Usuario logueado como EMPLEADO

```
1. Intentar acceder directamente a:
   /reportes/generar?tipoReporte=empresa&fechaInicio=...&fechaFin=...
2. Resultado esperado:
   - Mostrar error: "No tienes permiso para generar..."
   - Redirigir a /reportes
3. Validación: ✅ PASS si deniega acceso
```

---

### CP-006: Generar Reporte General (Admin)

**Precondición:** 
- Usuario logueado como ADMIN
- Empresa tiene empleados con colillas

```
1. Acceder a /reportes
2. Ver tarjeta "Reporte General"
3. Llenar formulario:
   - Fecha Inicio: 2026-01-01
   - Fecha Final: 2026-05-31
4. Click "Generar Reporte"
5. Resultado esperado:
   - Redirigir a /reportes/resultado-empresa
   - Mostrar tarjetas de resumen:
     * Total Salarios
     * Total Horas Extras
     * Total Deducciones
     * Total a Pagar
     * Cantidad de Empleados
   - Mostrar tabla con detalle por empleado
   - Mostrar 2 botones de descarga
6. Validación: ✅ PASS si visualiza correctamente
```

---

### CP-007: Exportar CSV - Reporte Individual

**Precondición:** 
- Reporte individual generado
- Contiene datos

```
1. En página de resultado, click "⬇️ Descargar CSV"
2. Resultado esperado:
   - Descargar archivo: reporte_[nombre]_2026-05-26.csv
   - Archivo contiene:
     * Headers: ID Empleado, Nombre, Cédula, Cargo, etc.
     * Filas con datos separadas por comas
3. Validar con Excel:
   - Abre correctamente
   - Datos formateados
   - Montos con separadores
4. Validación: ✅ PASS si descarga y abre correctamente
```

---

### CP-008: Exportar CSV - Reporte General

**Precondición:** 
- Reporte general generado
- Contiene múltiples empleados

```
1. En página resultado-empresa, click "⬇️ Descargar Reportes CSV"
2. Resultado esperado:
   - Descargar: reporte_empresa_[nombre]_2026-05-26.csv
   - Contiene fila por empleado
   - Totales consolidados por empleado
3. Validación: ✅ PASS si genera correctamente
```

---

### CP-009: Exportar CSV - Resumen

**Precondición:** Reporte general generado

```
1. Click "⬇️ Descargar Resumen CSV"
2. Resultado esperado:
   - Descargar: resumen_pagos_[empresa]_2026-05-26.csv
   - Contiene 5 líneas:
     * Total Salarios
     * Total Horas Extras
     * Total Deducciones
     * Total a Pagar
     * Cantidad de Empleados
3. Validación: ✅ PASS si formato es correcto
```

---

### CP-010: Cálculo de Totales

**Precondición:** Multiple colillas para mismo empleado

```
1. Generar reporte individual con 2 quincenas:
   - Quincena 1: Salario 500K, H.E. 50K, Deduc 10K
   - Quincena 2: Salario 500K, H.E. 50K, Deduc 10K
2. Revisar tarjetas de resumen:
   - Total Salarios: 1,000,000
   - Total H.E.: 100,000
   - Total Deduc: 20,000
   - Total a Recibir: 1,080,000
3. Validación: ✅ PASS si sumas son correctas
```

---

### CP-011: Navegación Lateral

**Precondición:** Usuario en cualquier página de reportes

```
1. Click en "📈 Reportes" en sidebar
2. Resultado esperado:
   - Navega a /reportes
   - Muestra dashboard
3. Click en otros links del sidebar:
   - "📊 Dashboard"
   - "👥 Empleados"
   - etc.
4. Validación: ✅ PASS si navega correctamente
```

---

### CP-012: Sesión Expirada

**Precondición:** Sesión del usuario

```
1. Abrir en otra pestaña: /reportes (sin sesión)
2. Resultado esperado:
   - Redirigir a /login
3. Validación: ✅ PASS si protege acceso
```

---

## Datos de Prueba Recomendados

### Usuario de Prueba - Empleado
```
Email: empleado@test.com
Password: Test123
Rol: EMPLEADO
```

### Usuario de Prueba - Admin
```
Email: admin@empresa.com
Password: Admin123
Rol: ADMIN
```

### Períodos de Prueba
```
Período 1: 2026-01-01 a 2026-01-15
Período 2: 2026-01-16 a 2026-01-31
Período 3: 2026-02-01 a 2026-02-15
```

### Valores de Prueba (Colilla)
```
Salario Base: 2,350,000 COP (SMMLV 2026)
Horas Extras (20 horas): 588,000 COP
Deducciones: 156,800 COP (salud 4% + pensión 4%)
Total a Pagar: 2,781,200 COP
```

---

## Checklist de Validación

### Funcionalidad

- [ ] Generar reporte individual
- [ ] Generar reporte general (admin)
- [ ] Filtrar por período
- [ ] Exportar a CSV (individual)
- [ ] Exportar a CSV (general)
- [ ] Exportar a CSV (resumen)
- [ ] Visualizar datos en tabla
- [ ] Ver tarjetas de resumen
- [ ] Volver a dashboard
- [ ] Navegación completa

### Seguridad

- [ ] Empleado NO accede a reporte general
- [ ] Admin accede a todo
- [ ] Sin sesión → redirige a login
- [ ] Datos solo del usuario/empresa correspondiente
- [ ] No se filtra información sensible

### Formato de Datos

- [ ] Fechas en formato correcto
- [ ] Montos con separadores de miles
- [ ] Nombres sin caracteres especiales
- [ ] Cédulas formateadas
- [ ] CSV válido en Excel

### Rendimiento

- [ ] Carga rápida (< 3 seg con 100+ registros)
- [ ] No hay freezes en UI
- [ ] Descarga CSV instantánea
- [ ] Sin timeouts

### Responsividad

- [ ] Desktop (1920x1080)
- [ ] Tablet (768x1024)
- [ ] Mobile (375x667)
- [ ] Tabla responsive

---

## Comandos para Testing

### Compilar
```bash
cd "c:\Users\JUAN\Desktop\Finanzas 2\Proyectointegrador1"
.\mvnw.cmd clean compile
```

### Ejecutar
```bash
.\mvnw.cmd spring-boot:run
```

### Acceder
- App: http://localhost:8080
- Login: http://localhost:8080/login
- Reportes: http://localhost:8080/reportes

---

## Reporte de Errores

Si encuentra bugs, incluya:

1. **Pasos para reproducir**
2. **Resultado esperado**
3. **Resultado actual**
4. **Logs de consola** (si aplica)
5. **Navegador y versión**
6. **Usuario/Rol utilizado**

---

## Notas Finales

- ✅ Todas las funcionalidades están listos
- ✅ La compilación es exitosa
- ✅ No hay errores en logs
- ✅ Formato de código sigue estándares

**Estado**: Listo para QA

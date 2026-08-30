# Post-contenido — Unidad 2: Patrones Creacionales

## Descripción

Repositorio del post-contenido de la Unidad 2 de Patrones de Diseño de
Software — Sexto Semestre. Un único proyecto Maven (`exportador-reportes/`)
que resuelve la exportación de reportes académicos en múltiples formatos
(Parte 1) y se extiende con configuración compleja y evaluación de Singleton
(Parte 2).

## Cómo ejecutar

```bash
cd exportador-reportes
mvn compile
mvn exec:java -Dexec.mainClass="com.patrones.u2.Main"
```

## Decisiones de diseño

### Decisión 1 — Factory Method vs. Abstract Factory (Parte 1)

**Patrón elegido: Abstract Factory.**

**Justificación — respondiendo las tres preguntas diagnósticas del enunciado:**

1. *¿Un único producto que varía por formato, o varios productos relacionados
   que deben mantenerse coherentes?* El problema define explícitamente **dos**
   productos por formato — el cuerpo (`ReportBody`) y el encabezado/pie
   (`ReportHeaderFooter`) — con la restricción textual de que "no es válido
   combinar un cuerpo en formato Excel con un encabezado en formato PDF".
   Esto describe una **familia de productos relacionados**, no un producto
   único, lo que apunta a Abstract Factory y no a Factory Method.
2. *Al agregar el futuro formato CSV, ¿basta una implementación nueva de un
   único producto, o hace falta una familia completa?* Agregar CSV exige
   crear `CsvReportBody` **y** `CsvHeaderFooter` juntos, coordinados por una
   `CsvReportFactory` — una familia completa, no una pieza aislada. Esto
   confirma Abstract Factory: el proyecto lo demuestra en tiempo de
   ejecución en `Main.java`, registrando `CsvReportFactory` sin tocar
   ninguna clase de PDF, Excel o HTML.
3. *¿El riesgo real es "se instancia la clase equivocada" o "se mezclan
   piezas de familias distintas"?* El riesgo que el enunciado señala
   explícitamente es el segundo: un documento con cuerpo Excel y encabezado
   PDF sería un documento inconsistente e inutilizable para firma o
   presentación. Ese es precisamente el riesgo que Abstract Factory elimina
   por construcción, porque `createBody()` y `createHeaderFooter()` siempre
   provienen de la misma instancia concreta de `ReportFormatFactory` (por
   ejemplo, solo `PdfReportFactory` puede producir piezas PDF).

**Por qué se descartó Factory Method:** Factory Method resuelve bien el caso
de una única jerarquía de producto que varía por subclase (el ejemplo clásico
es `NotificationService` de la lectura de la Unidad 2, sección 3). Aquí, sin
embargo, hay **dos** contratos de producto que deben avanzar siempre en
pareja y nunca mezclarse. Modelar esto con Factory Method obligaría a tener
dos jerarquías de `Creator` completamente separadas (una para el cuerpo, otra
para el encabezado/pie) sin ningún mecanismo del lenguaje que impida que el
código cliente combine, por accidente, un `PdfReportBody` con un
`ExcelHeaderFooter` — el propio riesgo que el problema pide evitar. Abstract
Factory cierra esa posibilidad estructuralmente, no por disciplina del
programador.

### Decisión 2 — Mecanismo de extensibilidad de formatos (Parte 1)

**Opción elegida: registro dinámico `Map<String, Supplier<ReportFormatFactory>>`**
(`ReportFactoryRegistry`), con un método `register(String, Supplier)` público.

**Justificación:** un `switch` o una cadena de `if/else` sobre el string de
formato obliga a modificar ese mismo método cada vez que se agregue un
formato nuevo (el CSV planeado), violando OCP de forma directa y verificable
en el código. El registro dinámico, en cambio, resuelve la fábrica concreta
con una búsqueda en un `Map`, y agregar un formato nuevo es una llamada a
`ReportFactoryRegistry.register("csv", CsvReportFactory::new)` en un punto de
ensamblaje externo — ninguna clase existente (`ReportFactoryRegistry`,
`ReportExportService`, ni las clases de PDF/Excel/HTML) se modifica. El
proyecto demuestra esto en `Main.java`: el formato CSV se registra y se usa
sin tocar una sola línea de `ReportFactoryRegistry.java`.

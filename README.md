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

### Decisión 3 — Builder vs. constructor telescópico vs. setters (Parte 2)

**Patrón elegido: Builder** (`ExportConfig.Builder`), descartando las otras
dos opciones de la tabla del enunciado.

**Por qué se descartó el constructor con 9 parámetros:** con `format` más 8
parámetros opcionales (varios `String` y `boolean` consecutivos), el cliente
tendría que recordar el orden exacto de los argumentos. Como varios
parámetros comparten tipo (`pageSize`, `orientation`, `locale`,
`watermarkText` son todos `String`; `includeLogo` y `compress` son ambos
`boolean`), es trivial invertir dos argumentos sin que el compilador lo
detecte — un error silencioso que solo aparecería en producción.

**Por qué se descartaron los constructores sobrecargados:** con 8 parámetros
opcionales, el número de combinaciones razonables (¿configuración con
marca de agua pero sin compresión? ¿con compresión pero sin logo?) crece
rápidamente. Cubrir siquiera las combinaciones más comunes requeriría media
docena de constructores casi idénticos, difíciles de diferenciar a simple
vista y difíciles de mantener cuando se agregue un noveno parámetro.

**Por qué se descartó la clase mutable con setters sueltos:** con setters
independientes, `ExportConfig` puede quedar en un estado a medio configurar
en cualquier punto del programa, y no existe un lugar único donde validar
que la combinación de valores sea consistente. El caso concreto que el
proyecto valida es exactamente ese: pedir `compress=true` sin haber indicado
`outputPath` no tiene sentido (no se puede comprimir un resultado que vive
solo en memoria), pero con setters sueltos esa inconsistencia solo se
detectaría —si acaso— en el momento de usar la configuración, no en el
momento de construirla.

**Cómo resuelve Builder los tres problemas:** el constructor de
`ExportConfig.Builder` solo exige `format` (el único parámetro obligatorio);
los demás se configuran con métodos encadenables autodescriptivos
(`.pageSize(...)`, `.compress(...)`), eliminando la ambigüedad posicional.
El objeto `ExportConfig` es inmutable una vez construido (todos sus campos
son `final`), así que nunca existe un `ExportConfig` a medio configurar. Y
`build()` centraliza la validación de consistencia — el proyecto demuestra
en `Main.java` que `new ExportConfig.Builder("html").compress(true).build()`
lanza `IllegalStateException` con un mensaje descriptivo, sin haber llegado
nunca a construir un objeto inválido.

### Decisión 4 — ¿ReportFactoryRegistry necesita ser Singleton? (Parte 2)

**Conclusión: NO conviene convertir `ReportFactoryRegistry` en Singleton clásico.**

**Justificación, con base en los cuatro criterios de la tabla del enunciado:**

- **Identidad de objeto:** en este proyecto nada necesita pasar el registro
  como un objeto — no se sustituye por polimorfismo, no se inyecta por
  constructor y no se mockea en pruebas unitarias como colaborador de otra
  clase. `ReportExportService` invoca directamente los métodos estáticos
  `ReportFactoryRegistry.resolve(...)`. Como en la Pregunta 1(a) del
  pre-contenido, la necesidad de sustituir una dependencia en pruebas es
  justamente lo que empujaría hacia inyectar un objeto en vez de depender
  de un Singleton — y esa necesidad no está presente aquí.
- **Inicialización costosa:** el bloque `static { ... }` de
  `ReportFactoryRegistry` solo llena un `Map` con tres entradas (`pdf`,
  `excel`, `html`); no hay lectura de archivos ni apertura de conexiones que
  se beneficie de una inicialización perezosa. El *classloading* ya resuelve
  esto sin costo relevante, a diferencia del argumento típico a favor de
  Singleton con carga diferida.
- **Fuente única de verdad:** el propio campo `private static final Map<...>`
  ya garantiza, por las reglas del *classloading* de la JVM, que existe un
  único registro compartido durante toda la ejecución. Agregar la maquinaria
  de Singleton (constructor privado con guardas adicionales, método
  `getInstance()`, y eventual sincronización de doble verificación como la
  del `SessionManager` de la Pregunta 2 del pre-contenido) no aportaría una
  garantía de unicidad que el `Map` estático no tenga ya — solo ceremonia
  adicional.
- **Escenarios futuros razonables:** si el sistema evolucionara hacia una
  plataforma multi-institución donde cada institución necesitara su propio
  conjunto de formatos habilitados (por ejemplo, una institución que no
  ofrece exportación a Excel), un Singleton clásico **impediría** ese
  escenario por diseño, porque fuerza exactamente una instancia para todo el
  proceso. Ese es el mismo problema estructural identificado en la Pregunta
  2(b) del pre-contenido con `SessionManager`: Singleton solo garantiza
  unicidad dentro de un alcance fijo, y ese alcance puede dejar de ser el
  correcto cuando cambian los requisitos.

En síntesis, `ReportFactoryRegistry` ya cumple el objetivo de un registro
único compartido con una clase final de solo miembros estáticos y
constructor privado — una clase no instanciable, no un Singleton clásico.
Convertirla en Singleton agregaría maquinaria sin resolver ningún problema
real de este proyecto, tal como advierte la Guía Teórica en la sección sobre
cuándo no usar Singleton, y tal como se concluyó también para
`ConfigManager` en la Pregunta 1(c) del pre-contenido: el "antipatrón" no
está en el mecanismo del Singleton en sí, sino en aplicarlo donde ya existe
otra garantía de unicidad suficiente.

## Herramientas utilizadas

- Java 17, Apache Maven, VS Code, Git, GitHub

## Conclusiones

Elegir entre Factory Method y Abstract Factory dejó de ser una decisión de
"cuál patrón conozco mejor" para convertirse en una lectura literal de la
estructura del problema: la restricción de que cuerpo y encabezado nunca
pueden mezclarse entre formatos es, en sí misma, la definición de una
familia de productos relacionados, y ese hecho —no una preferencia personal—
es lo que descarta Factory Method. De forma simétrica, evaluar la necesidad
de Singleton para `ReportFactoryRegistry` mostró que "los registros
centrales siempre son Singleton" es un hábito, no un criterio: los cuatro
criterios objetivos (identidad de objeto, costo de inicialización, fuente
única de verdad, escenarios futuros) apuntaron los cuatro en la misma
dirección, y ninguno justificaba la maquinaria adicional. El Builder de
`ExportConfig` terminó de mostrar que un mismo patrón puede resolver a la
vez un problema de legibilidad (evitar el constructor telescópico) y un
problema de correctitud (centralizar la validación de estados
inconsistentes en un único punto, `build()`), algo que ninguna de las
alternativas descartadas lograba por separado. El aprendizaje más amplio de
ambas unidades es que un patrón de diseño no se "aplica" porque el problema
se parezca superficialmente a un ejemplo conocido, sino porque responde a
una señal concreta y verificable en la estructura del problema — y esa señal
también determina, con la misma disciplina, cuándo un patrón *no* debe
aplicarse.

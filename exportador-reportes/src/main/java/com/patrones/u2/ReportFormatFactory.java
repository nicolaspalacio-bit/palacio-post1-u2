package com.patrones.u2;

/**
 * Fabrica de la familia completa de productos (cuerpo + encabezado/pie)
 * para UN formato de salida. Garantiza que ambos productos de la familia
 * sean siempre compatibles entre si dentro de una misma exportacion:
 * es estructuralmente imposible obtener un ReportBody de un formato y
 * un ReportHeaderFooter de otro a traves de esta interfaz, porque ambos
 * salen de la misma instancia concreta (ver Decision 1 en el README).
 */
public interface ReportFormatFactory {
    ReportBody createBody();
    ReportHeaderFooter createHeaderFooter();
}

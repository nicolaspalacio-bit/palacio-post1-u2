package com.patrones.u2;

/**
 * Familia concreta de productos para el formato CSV (el formato futuro
 * anticipado por el equipo de datos en el enunciado). Su sola existencia,
 * sumada a un unico REGISTRY.put/register(), es la prueba de que el
 * diseno elegido en la Decision 1 y la Decision 2 cumple OCP: no fue
 * necesario tocar ReportFactoryRegistry, ReportExportService ni ninguna
 * de las clases de PDF, Excel o HTML para soportarlo.
 */
public class CsvReportFactory implements ReportFormatFactory {

    @Override
    public ReportBody createBody() { return new CsvReportBody(); }

    @Override
    public ReportHeaderFooter createHeaderFooter() { return new CsvHeaderFooter(); }
}

package com.patrones.u2;

/**
 * Implementacion concreta de ReportHeaderFooter para el formato CSV.
 * Ver nota de diseno en CsvReportBody.
 */
public class CsvHeaderFooter implements ReportHeaderFooter {

    @Override
    public String renderHeader(String institutionName) {
        return "[CSV:encabezado] # institucion=" + institutionName;
    }

    @Override
    public String renderFooter(int pageNumber) {
        return "[CSV:pie] # fin de archivo, pagina " + pageNumber;
    }
}

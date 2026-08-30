package com.patrones.u2;

/**
 * Implementacion concreta de ReportHeaderFooter para el formato PDF.
 */
public class PdfHeaderFooter implements ReportHeaderFooter {

    @Override
    public String renderHeader(String institutionName) {
        return "[PDF:encabezado] " + institutionName + " - Acta de Calificaciones (membrete institucional)";
    }

    @Override
    public String renderFooter(int pageNumber) {
        return "[PDF:pie] Pagina " + pageNumber + " - documento apto para firma digital";
    }
}

package com.patrones.u2;

/**
 * Implementacion concreta de ReportHeaderFooter para el formato HTML.
 */
public class HtmlHeaderFooter implements ReportHeaderFooter {

    @Override
    public String renderHeader(String institutionName) {
        return "[HTML:encabezado] <header>" + institutionName + " - Portal de Estudiantes</header>";
    }

    @Override
    public String renderFooter(int pageNumber) {
        return "[HTML:pie] <footer>Vista " + pageNumber + " - generado dinamicamente</footer>";
    }
}

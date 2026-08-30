package com.patrones.u2;

/**
 * Implementacion concreta de ReportHeaderFooter para el formato Excel.
 */
public class ExcelHeaderFooter implements ReportHeaderFooter {

    @Override
    public String renderHeader(String institutionName) {
        return "[XLSX:encabezado] Hoja: " + institutionName + " - Notas (fila congelada)";
    }

    @Override
    public String renderFooter(int pageNumber) {
        return "[XLSX:pie] Total de filas exportadas en hoja " + pageNumber;
    }
}

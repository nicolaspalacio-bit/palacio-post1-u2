package com.patrones.u2;

import java.util.List;

/**
 * Contrato del cuerpo del reporte: la tabla de calificaciones
 * renderizada en el formato concreto de salida.
 *
 * Product 1 de la familia Abstract Factory (ver Decision 1 en el README):
 * cada formato aporta su propia implementacion, pero todo cliente que
 * consume un ReportBody lo hace a traves de esta abstraccion.
 */
public interface ReportBody {
    String render(List<GradeRecord> records);
}

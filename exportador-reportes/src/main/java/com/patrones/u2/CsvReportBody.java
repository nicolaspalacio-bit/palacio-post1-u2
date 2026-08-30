package com.patrones.u2;

import java.util.List;

/**
 * Implementacion concreta de ReportBody para el formato CSV.
 *
 * Esta clase NO formaba parte del catalogo original de formatos
 * (pdf, excel, html). Se agrega para demostrar en Main que el
 * registro dinamico (Decision 2) permite incorporar un formato
 * nuevo sin modificar ReportFactoryRegistry ni ninguna clase
 * existente — solo se agregan clases nuevas y una llamada a
 * ReportFactoryRegistry.register().
 */
public class CsvReportBody implements ReportBody {

    @Override
    public String render(List<GradeRecord> records) {
        StringBuilder sb = new StringBuilder("[CSV:cuerpo] id,estudiante,curso,nota\n");
        for (GradeRecord r : records) {
            sb.append(String.format("%s,%s,%s,%.1f%n",
                    r.getStudentId(), r.getStudentName(), r.getCourseCode(), r.getGrade()));
        }
        return sb.toString();
    }
}

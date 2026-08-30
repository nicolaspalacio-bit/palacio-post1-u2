package com.patrones.u2;

import java.util.List;

/**
 * Servicio cliente de la exportacion. Solo conoce ReportFormatFactory y
 * los productos abstractos ReportBody / ReportHeaderFooter — nunca una
 * clase concreta de un formato especifico (DIP).
 */
public class ReportExportService {

    public String export(String format, List<GradeRecord> records, String institutionName) {
        ReportFormatFactory factory = ReportFactoryRegistry.resolve(format);
        ReportBody body = factory.createBody();
        ReportHeaderFooter headerFooter = factory.createHeaderFooter();

        StringBuilder out = new StringBuilder();
        out.append(headerFooter.renderHeader(institutionName)).append("\n");
        out.append(body.render(records));
        out.append(headerFooter.renderFooter(1));
        return out.toString();
    }

    /**
     * Sobrecarga que aplica una configuracion completa (Parte 2 — Builder).
     * Los valores de ExportConfig se reflejan en la salida para dejar
     * evidencia visible de que la configuracion fue aplicada.
     */
    public String export(ExportConfig config, List<GradeRecord> records, String institutionName) {
        ReportFormatFactory factory = ReportFactoryRegistry.resolve(config.getFormat());
        ReportBody body = factory.createBody();
        ReportHeaderFooter headerFooter = factory.createHeaderFooter();

        StringBuilder out = new StringBuilder();
        out.append(String.format(
                "[config] pageSize=%s orientation=%s locale=%s watermark=%s includeLogo=%s compress=%s maxRowsPerPage=%d%n",
                config.getPageSize(), config.getOrientation(), config.getLocale(),
                config.getWatermarkText() == null ? "ninguna" : config.getWatermarkText(),
                config.isIncludeLogo(), config.isCompress(), config.getMaxRowsPerPage()));
        out.append(headerFooter.renderHeader(institutionName)).append("\n");
        out.append(body.render(records));
        out.append(headerFooter.renderFooter(1));
        return out.toString();
    }
}

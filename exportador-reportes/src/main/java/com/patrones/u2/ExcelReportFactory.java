package com.patrones.u2;

/**
 * Familia concreta de productos para el formato Excel.
 */
public class ExcelReportFactory implements ReportFormatFactory {

    @Override
    public ReportBody createBody() { return new ExcelReportBody(); }

    @Override
    public ReportHeaderFooter createHeaderFooter() { return new ExcelHeaderFooter(); }
}

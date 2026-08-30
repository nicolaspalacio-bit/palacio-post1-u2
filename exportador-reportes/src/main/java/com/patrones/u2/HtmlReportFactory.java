package com.patrones.u2;

/**
 * Familia concreta de productos para el formato HTML.
 */
public class HtmlReportFactory implements ReportFormatFactory {

    @Override
    public ReportBody createBody() { return new HtmlReportBody(); }

    @Override
    public ReportHeaderFooter createHeaderFooter() { return new HtmlHeaderFooter(); }
}

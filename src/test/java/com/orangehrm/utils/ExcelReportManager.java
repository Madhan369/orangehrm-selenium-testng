package com.orangehrm.utils;

import com.orangehrm.listeners.TestListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.ChartTypes;
import org.apache.poi.xddf.usermodel.chart.LegendPosition;
import org.apache.poi.xddf.usermodel.chart.XDDFChartData;
import org.apache.poi.xddf.usermodel.chart.XDDFChartLegend;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFDataSourcesFactory;
import org.apache.poi.xddf.usermodel.chart.XDDFNumericalDataSource;
import org.apache.poi.xddf.usermodel.chart.XDDFPieChartData;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFChart;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFHyperlink;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openxmlformats.schemas.drawingml.x2006.chart.CTDPt;
import org.openxmlformats.schemas.drawingml.x2006.chart.CTPieSer;
import org.openxmlformats.schemas.drawingml.x2006.main.CTSRgbColor;
import org.openxmlformats.schemas.drawingml.x2006.main.CTShapeProperties;
import org.openxmlformats.schemas.drawingml.x2006.main.CTSolidColorFillProperties;
import org.testng.ITestResult;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Collects thread-safe test execution metrics and writes a two-sheet Excel (.xlsx) report:
 * - "Summary": Device/Browser rollup + colored Pie Chart (Passed/Failed/Skipped)
 * - "Test Cases": Styled per-test results with Pass/Fail colors and clickable screenshot links
 */
public class ExcelReportManager {

    private static final Logger logger = LogManager.getLogger(ExcelReportManager.class);
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
    private static final List<TestRecord> records = Collections.synchronizedList(new ArrayList<>());

    private ExcelReportManager() {
    }

    public static void reset() {
        records.clear();
    }

    public static void recordResult(ITestResult result, String status, String screenshotPath) {
        if (!ConfigReader.isExcelReportEnabled() || result == null) {
            return;
        }
        String testName = TestListener.resolveTestDisplayName(result);
        String exception = formatException(result.getThrowable());
        long startMillis = result.getStartMillis();
        long endMillis = result.getEndMillis() >= startMillis ? result.getEndMillis() : System.currentTimeMillis();
        long durationMs = Math.max(0L, endMillis - startMillis);
        String relativeScreenshot = resolveRelativeScreenshotPath(screenshotPath);

        records.add(new TestRecord(
                testName,
                status,
                exception,
                startMillis,
                TIME_FORMATTER.format(Instant.ofEpochMilli(startMillis)),
                TIME_FORMATTER.format(Instant.ofEpochMilli(endMillis)),
                durationMs,
                relativeScreenshot
        ));
    }

    public static synchronized void writeReport() {
        if (!ConfigReader.isExcelReportEnabled()) {
            return;
        }

        List<TestRecord> snapshot;
        synchronized (records) {
            snapshot = new ArrayList<>(records);
        }
        snapshot.sort(Comparator.comparingLong(r -> r.startMillis));

        int total = snapshot.size();
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        for (TestRecord r : snapshot) {
            switch (r.status) {
                case "PASS" -> passed++;
                case "FAIL" -> failed++;
                case "SKIP" -> skipped++;
                default -> { }
            }
        }

        double passPct = total == 0 ? 0.0 : (passed * 100.0) / total;
        String passPercentage = String.format(Locale.ROOT, "%.2f%%", passPct);
        String browserLabel = ConfigReader.getBrowser().toUpperCase(Locale.ROOT)
                + (ConfigReader.isHeadless() ? " (Headless)" : "");

        String reportFilePath = ConfigReader.getExcelReportFilePath();
        try {
            Path path = Paths.get(reportFilePath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            try (XSSFWorkbook workbook = new XSSFWorkbook();
                 FileOutputStream fos = new FileOutputStream(path.toFile())) {

                ReportStyles styles = new ReportStyles(workbook);

                XSSFSheet summarySheet = workbook.createSheet("Summary");
                populateSummarySheet(summarySheet, styles, browserLabel, total, passed, failed, skipped, passPercentage);
                addSummaryPieChart(summarySheet);

                XSSFSheet testCasesSheet = workbook.createSheet("Test Cases");
                populateTestCasesSheet(workbook, testCasesSheet, styles, snapshot);

                workbook.write(fos);
            }
            logger.info("Excel TestReport generated: {}", reportFilePath);
        } catch (Exception e) {
            logger.error("Failed to write Excel TestReport to {}: {}", reportFilePath, e.getMessage(), e);
        }
    }

    private static void populateSummarySheet(
            XSSFSheet sheet,
            ReportStyles styles,
            String browserLabel,
            int total,
            int passed,
            int failed,
            int skipped,
            String passPercentage
    ) {
        String[] headers = {"Device/Browser", "Total Tests", "Passed", "Failed", "Skipped", "Passed Percentage(%)"};
        Row headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(22);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(styles.headerStyle);
        }

        Row dataRow = sheet.createRow(1);
        dataRow.setHeightInPoints(20);
        createTextCell(dataRow, 0, browserLabel, styles.centeredCellStyle);
        createNumericCell(dataRow, 1, total, styles.centeredCellStyle);
        createNumericCell(dataRow, 2, passed, styles.centeredCellStyle);
        createNumericCell(dataRow, 3, failed, styles.centeredCellStyle);
        createNumericCell(dataRow, 4, skipped, styles.centeredCellStyle);
        createTextCell(dataRow, 5, passPercentage, styles.centeredCellStyle);

        int[] minWidths = {22, 14, 12, 12, 12, 24};
        autoSizeColumns(sheet, headers.length, minWidths, 32);
    }

    private static void addSummaryPieChart(XSSFSheet summarySheet) {
        XSSFDrawing drawing = summarySheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 7, 3, 15, 16);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Test Results - OrangeHRM");
        chart.setTitleOverlay(false);

        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.RIGHT);

        XDDFDataSource<String> categories = XDDFDataSourcesFactory.fromStringCellRange(
                summarySheet, new CellRangeAddress(0, 0, 2, 4));
        XDDFNumericalDataSource<Double> values = XDDFDataSourcesFactory.fromNumericCellRange(
                summarySheet, new CellRangeAddress(1, 1, 2, 4));

        XDDFPieChartData data = (XDDFPieChartData) chart.createData(ChartTypes.PIE, null, null);
        data.setVaryColors(true);
        XDDFChartData.Series series = data.addSeries(categories, values);
        series.setTitle("Test Results", null);
        chart.plot(data);

        setPieSliceColor(data, 0, "008000"); // Passed: Green
        setPieSliceColor(data, 1, "FF0000"); // Failed: Red
        setPieSliceColor(data, 2, "FFCC00"); // Skipped: Yellow/Amber
    }

    private static void setPieSliceColor(XDDFPieChartData pieData, int sliceIndex, String hexColor) {
        try {
            XDDFPieChartData.Series series = (XDDFPieChartData.Series) pieData.getSeries(0);
            CTPieSer ctPieSer = series.getCTPieSer();

            CTDPt dPt = null;
            for (CTDPt existing : ctPieSer.getDPtList()) {
                if (existing.getIdx().getVal() == sliceIndex) {
                    dPt = existing;
                    break;
                }
            }
            if (dPt == null) {
                dPt = ctPieSer.addNewDPt();
                dPt.addNewIdx().setVal(sliceIndex);
            }
            CTShapeProperties spPr = dPt.isSetSpPr() ? dPt.getSpPr() : dPt.addNewSpPr();
            CTSolidColorFillProperties solidFill = spPr.isSetSolidFill() ? spPr.getSolidFill() : spPr.addNewSolidFill();
            CTSRgbColor sRgbClr = solidFill.isSetSrgbClr() ? solidFill.getSrgbClr() : solidFill.addNewSrgbClr();
            sRgbClr.setVal(hexToRgb(hexColor));
        } catch (Exception e) {
            logger.debug("Could not customize pie slice {} color: {}", sliceIndex, e.getMessage());
        }
    }

    private static byte[] hexToRgb(String hexColor) {
        String clean = hexColor.replace("#", "");
        return new byte[]{
                (byte) Integer.parseInt(clean.substring(0, 2), 16),
                (byte) Integer.parseInt(clean.substring(2, 4), 16),
                (byte) Integer.parseInt(clean.substring(4, 6), 16)
        };
    }

    private static void populateTestCasesSheet(
            XSSFWorkbook workbook,
            XSSFSheet sheet,
            ReportStyles styles,
            List<TestRecord> snapshot
    ) {
        String[] headers = {"Test Name", "Status", "Exception (if any)", "Start Time", "End Time", "Duration (ms)", "Screenshot"};
        Row headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(22);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(styles.headerStyle);
        }

        CreationHelper creationHelper = workbook.getCreationHelper();
        for (int i = 0; i < snapshot.size(); i++) {
            TestRecord r = snapshot.get(i);
            Row row = sheet.createRow(i + 1);
            if (r.exception.length() <= 55) {
                row.setHeightInPoints(19);
            }

            createTextCell(row, 0, r.testName, styles.leftCellStyle);

            CellStyle statusStyle = switch (r.status) {
                case "PASS" -> styles.passStyle;
                case "FAIL" -> styles.failStyle;
                default -> styles.skipStyle;
            };
            createTextCell(row, 1, r.status, statusStyle);

            createTextCell(row, 2, r.exception, styles.wrapCellStyle);
            createTextCell(row, 3, r.startTime, styles.centeredCellStyle);
            createTextCell(row, 4, r.endTime, styles.centeredCellStyle);
            createNumericCell(row, 5, r.durationMs, styles.centeredCellStyle);

            Cell screenshotCell = row.createCell(6);
            if (r.relativeScreenshotPath != null) {
                screenshotCell.setCellValue("View Screenshot");
                XSSFHyperlink link = (XSSFHyperlink) creationHelper.createHyperlink(HyperlinkType.FILE);
                link.setAddress(r.relativeScreenshotPath);
                screenshotCell.setHyperlink(link);
                screenshotCell.setCellStyle(styles.hyperlinkStyle);
            } else {
                screenshotCell.setCellValue("-");
                screenshotCell.setCellStyle(styles.centeredCellStyle);
            }
        }

        sheet.createFreezePane(0, 1);
        int[] minWidths = {36, 10, 24, 22, 22, 15, 18};
        autoSizeColumns(sheet, headers.length, minWidths, 60);
    }

    private static void autoSizeColumns(XSSFSheet sheet, int columnCount, int[] minChars, int maxChars) {
        for (int col = 0; col < columnCount; col++) {
            int width;
            try {
                sheet.autoSizeColumn(col);
                width = sheet.getColumnWidth(col) + 4 * 256;
            } catch (Throwable ignored) {
                width = minChars[col] * 256;
            }
            int minWidth = minChars[col] * 256;
            int maxWidth = maxChars * 256;
            sheet.setColumnWidth(col, Math.max(minWidth, Math.min(width, maxWidth)));
        }
    }

    private static void createTextCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private static void createNumericCell(Row row, int col, long value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static String formatException(Throwable throwable) {
        if (throwable == null) {
            return "-";
        }
        String message = throwable.getMessage();
        if (message == null || message.isBlank()) {
            return throwable.getClass().getSimpleName();
        }
        return message.replaceAll("\\s+", " ").trim();
    }

    private static String resolveRelativeScreenshotPath(String screenshotPath) {
        if (screenshotPath == null || screenshotPath.isBlank()) {
            return null;
        }
        try {
            Path reportDir = Paths.get(ConfigReader.getExcelReportDir()).toAbsolutePath().normalize();
            Path targetPath = Paths.get(screenshotPath).toAbsolutePath().normalize();
            return reportDir.relativize(targetPath).toString().replace("\\", "/");
        } catch (IllegalArgumentException e) {
            return screenshotPath.replace("\\", "/");
        }
    }

    private static final class ReportStyles {
        final XSSFCellStyle headerStyle;
        final XSSFCellStyle leftCellStyle;
        final XSSFCellStyle centeredCellStyle;
        final XSSFCellStyle wrapCellStyle;
        final XSSFCellStyle passStyle;
        final XSSFCellStyle failStyle;
        final XSSFCellStyle skipStyle;
        final XSSFCellStyle hyperlinkStyle;

        ReportStyles(XSSFWorkbook workbook) {
            Font headerFont = createFont(workbook, "Calibri", 11, true, IndexedColors.BLACK.getIndex());
            headerStyle = createBaseStyle(workbook, headerFont, HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 153, (byte) 153, (byte) 255}, null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Font bodyFont = createFont(workbook, "Calibri", 11, false, IndexedColors.BLACK.getIndex());
            leftCellStyle = createBaseStyle(workbook, bodyFont, HorizontalAlignment.LEFT);
            centeredCellStyle = createBaseStyle(workbook, bodyFont, HorizontalAlignment.CENTER);
            wrapCellStyle = createBaseStyle(workbook, bodyFont, HorizontalAlignment.LEFT);
            wrapCellStyle.setWrapText(true);

            passStyle = createColoredBoldStyle(workbook, new byte[]{0, (byte) 128, 0});
            failStyle = createColoredBoldStyle(workbook, new byte[]{(byte) 255, 0, 0});
            skipStyle = createColoredBoldStyle(workbook, new byte[]{(byte) 204, (byte) 132, 0});

            XSSFFont linkFont = workbook.createFont();
            linkFont.setFontName("Calibri");
            linkFont.setFontHeightInPoints((short) 11);
            linkFont.setUnderline(Font.U_SINGLE);
            linkFont.setColor(IndexedColors.BLUE.getIndex());
            hyperlinkStyle = createBaseStyle(workbook, linkFont, HorizontalAlignment.CENTER);
        }

        private static XSSFFont createFont(XSSFWorkbook wb, String name, int size, boolean bold, short colorIdx) {
            XSSFFont font = wb.createFont();
            font.setFontName(name);
            font.setFontHeightInPoints((short) size);
            font.setBold(bold);
            font.setColor(colorIdx);
            return font;
        }

        private static XSSFCellStyle createBaseStyle(XSSFWorkbook wb, Font font, HorizontalAlignment align) {
            XSSFCellStyle style = wb.createCellStyle();
            style.setFont(font);
            style.setAlignment(align);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            return style;
        }

        private static XSSFCellStyle createColoredBoldStyle(XSSFWorkbook wb, byte[] rgb) {
            XSSFFont font = wb.createFont();
            font.setFontName("Calibri");
            font.setFontHeightInPoints((short) 11);
            font.setBold(true);
            font.setColor(new XSSFColor(rgb, null));
            return createBaseStyle(wb, font, HorizontalAlignment.CENTER);
        }
    }

    private record TestRecord(
            String testName,
            String status,
            String exception,
            long startMillis,
            String startTime,
            String endTime,
            long durationMs,
            String relativeScreenshotPath
    ) {
    }
}

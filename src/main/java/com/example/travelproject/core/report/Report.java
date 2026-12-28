package com.example.travelproject.core.report;

import com.example.travelproject.core.ui.CustomComponents;
import com.example.travelproject.screens.MainScreen;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;

abstract class Report {
    private String reportTitle;
    private String reportText;
    private LocalDate date;

    abstract void calculateStatistics() throws IOException;

    public String getReportTitle() {
        return reportTitle;
    }

    public void setReportTitle(String reportTitle) {
        this.reportTitle = reportTitle;
    }

    public String getReportText() {
        return reportText;
    }

    public void setReportText(String reportText) {
        this.reportText = reportText;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public static void generatePDF(String reportTitle, String reportText, String path, LocalDate date) {
        try {
            // Format date as dd/MM/yy
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
            String formattedDate = date.format(formatter);

            // Create file name
            String fileName = reportTitle.replace(" ", "_") + "_" + formattedDate.replace("/", "_") + ".pdf";
            String fullPath = path + File.separator + fileName;

            File pdf = new File(fullPath);

            if (pdf.getParentFile() != null) {
                pdf.getParentFile().mkdirs();
            }
            // Initialize PDF writer and document
            PdfWriter writer = new PdfWriter(fullPath);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Add title - centered, bold, bigger (18pt)
            Text titleText = new Text(reportTitle + "  ||  " + formattedDate)
                    .setBold()
                    .setFontSize(18);
            Paragraph titleParagraph = new Paragraph(titleText)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(titleParagraph);

            // Add report text - left-aligned, normal (12pt)
            Paragraph textParagraph = new Paragraph(reportText)
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginBottom(15);
            document.add(textParagraph);

            // Add date - italic, at the end

            // Close document
            document.close();

            System.out.println("PDF generated successfully at: " + fullPath);

        } catch (Exception e) {
            e.printStackTrace();
            CustomComponents.showError("Failed to save");
        }
    }

    public static void generateXLS(String reportTitle, String reportText, String path, LocalDate date) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy");
            String formattedDate = date.format(formatter);

            // Create file name
            String fileName = reportTitle.replace(" ", "_") + "_" + formattedDate.replace("/", "_") + ".xls";
            String fullPath = path + File.separator + fileName;

            File xls = new File(fullPath);

            if (xls.getParentFile() != null) {
                xls.getParentFile().mkdirs();
            }

            // Create workbook and sheet
            HSSFWorkbook workbook = new HSSFWorkbook();
            HSSFSheet sheet = workbook.createSheet("Report");

            // Create title style - bold, larger font
            HSSFCellStyle titleStyle = workbook.createCellStyle();
            HSSFFont titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.LEFT);

            // Create normal style
            HSSFCellStyle normalStyle = workbook.createCellStyle();
            normalStyle.setAlignment(HorizontalAlignment.LEFT);

            // Add title in first row
            HSSFRow titleRow = sheet.createRow(0);
            HSSFCell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(reportTitle + "  ||  " + formattedDate);
            titleCell.setCellStyle(titleStyle);

            // Parse report text by newlines
            String[] lines = reportText.split("\n");
            int rowIndex = 1; // Start from row 1 (row 0 is title)

            for (String line : lines) {
                if (line.trim().isEmpty()) continue;

                HSSFRow row = sheet.createRow(rowIndex++);

                // Parse by colon
                if (line.contains(":")) {
                    String[] parts = line.split(":", 2); // Split into max 2 parts

                    // Column A - label (before colon)
                    HSSFCell cellA = row.createCell(0);
                    cellA.setCellValue(parts[0].trim() + ":");
                    cellA.setCellStyle(normalStyle);

                    // Column B - value (after colon)
                    if (parts.length > 1) {
                        HSSFCell cellB = row.createCell(1);
                        cellB.setCellValue(parts[1].trim());
                        cellB.setCellStyle(normalStyle);
                    }
                } else {
                    // If no colon, put entire line in column A
                    HSSFCell cellA = row.createCell(0);
                    cellA.setCellValue(line.trim());
                    cellA.setCellStyle(normalStyle);
                }
            }

            // Auto-size columns
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            // Write to file
            FileOutputStream outputStream = new FileOutputStream(fullPath);
            workbook.write(outputStream);
            workbook.close();
            outputStream.close();

            System.out.println("XLS generated successfully at: " + fullPath);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to generate XLS: " + e.getMessage());
        }
    }

}

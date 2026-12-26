package com.incidentassistant.upload;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

/** A sample file that shows how the columns should look. The data is made up. */
@Component
class SampleFile {
    byte[] create() throws IOException {
        try (var book = new XSSFWorkbook();
                var out = new ByteArrayOutputStream()) {
            var sheet = book.createSheet("Incidents");
            CellStyle day = book.createCellStyle();
            day.setDataFormat(book.createDataFormat().getFormat("dd/mm/yyyy"));
            Row headings = sheet.createRow(0);
            for (Column column : Column.values())
                headings.createCell(column.ordinal()).setCellValue(column.label);
            fill(
                    sheet.createRow(1),
                    day,
                    "SAMPLE-1",
                    "Receipt print is blank",
                    "Payment / receipt",
                    "Resolved",
                    LocalDate.of(2026, 11, 20),
                    "Selected the correct printer and printed again.",
                    "Opened the receipt from the receipt list\nFound that another printer was selected\nSelected the correct printer\nPrinted again");
            fill(
                    sheet.createRow(2),
                    day,
                    "SAMPLE-2",
                    "Job card is not closing",
                    "Job card",
                    "Closed",
                    LocalDate.of(2026, 11, 21),
                    "Closed the open labour line, then closed the job card.",
                    null);
            for (Column column : Column.values()) sheet.setColumnWidth(column.ordinal(), 24 * 256);
            book.write(out);
            return out.toByteArray();
        }
    }

    private static void fill(
            Row row,
            CellStyle day,
            String ticketNo,
            String title,
            String type,
            String status,
            LocalDate date,
            String solution,
            String steps) {
        String[] texts = {ticketNo, title, type, status, null, solution, steps};
        for (int i = 0; i < texts.length; i++)
            if (texts[i] != null) row.createCell(i).setCellValue(texts[i]);
        Cell created = row.createCell(Column.CREATED.ordinal());
        created.setCellValue(date);
        created.setCellStyle(day);
    }
}

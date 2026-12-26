package com.incidentassistant.upload;

import com.incidentassistant.error.InvalidRequestException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

/** Turns the first Excel sheet into plain text. Dates become "2026-11-20". Only this class knows about Excel. */
@Component
class WorkbookReader {
    static final int MAX_ROWS = 5000;
    private static final int HEADING_ROWS = 10;
    private static final int MAX_COLUMNS = 100;
    private static final long MAX_UNZIPPED = 50L * 1024 * 1024;

    static {
        ZipSecureFile.setMaxEntrySize(
                MAX_UNZIPPED); // stops a small file with huge hidden content from filling the memory
    }

    List<SheetRow> read(InputStream file) {
        try (Workbook book = new XSSFWorkbook(file)) {
            List<SheetRow> rows = new ArrayList<>();
            for (Row row : book.getSheetAt(0)) {
                List<String> cells = cells(row);
                if (cells.stream().allMatch(String::isEmpty)) continue;
                if (rows.size() >= MAX_ROWS + HEADING_ROWS) throw tooMany();
                rows.add(new SheetRow(row.getRowNum() + 1, cells));
            }
            return rows;
        } catch (InvalidRequestException e) {
            throw e;
        } catch (IOException | RuntimeException e) { // POI throws many kinds of exceptions for a damaged file
            throw new InvalidRequestException(
                    "This file could not be read. Save it as an Excel .xlsx file without a password and try again.");
        }
    }

    static InvalidRequestException tooMany() {
        return new InvalidRequestException(
                "The file has more than " + MAX_ROWS + " incidents. Split it into smaller files.");
    }

    private static List<String> cells(Row row) {
        List<String> cells = new ArrayList<>();
        for (int i = 0; i < Math.min(row.getLastCellNum(), MAX_COLUMNS); i++) cells.add(text(row.getCell(i)));
        return cells;
    }

    private static String text(Cell cell) {
        if (cell == null) return "";
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        return switch (type) {
            case STRING -> cell.getStringCellValue().strip();
            case NUMERIC ->
                DateUtil.isCellDateFormatted(cell)
                        ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                        : BigDecimal.valueOf(cell.getNumericCellValue())
                                .stripTrailingZeros()
                                .toPlainString();
            default -> "";
        };
    }
}

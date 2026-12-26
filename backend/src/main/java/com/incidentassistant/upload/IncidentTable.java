package com.incidentassistant.upload;

import com.incidentassistant.error.InvalidRequestException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Finds the heading row and the place of each column. Skips report titles above it. */
record IncidentTable(Map<Column, Integer> places, List<String> ignoredColumns, List<SheetRow> rows) {
    private static final int LOOK_IN_FIRST = 10;

    static IncidentTable from(List<SheetRow> sheet) {
        int heading = headingRow(sheet);
        Map<Column, Integer> places = new EnumMap<>(Column.class);
        List<String> ignored = new ArrayList<>();
        List<String> names = sheet.get(heading).cells();
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).isEmpty()) continue;
            var column = Column.of(names.get(i));
            if (column.isEmpty() || places.putIfAbsent(column.get(), i) != null) ignored.add(names.get(i));
        }
        String missing = Arrays.stream(Column.values())
                .filter(c -> c.required && !places.containsKey(c))
                .map(c -> c.label)
                .collect(Collectors.joining(", "));
        if (!missing.isEmpty())
            throw new InvalidRequestException(
                    "These columns are missing: " + missing + ". Download the sample file to see the format.");
        List<SheetRow> rows = sheet.subList(heading + 1, sheet.size());
        if (rows.size() > WorkbookReader.MAX_ROWS) throw WorkbookReader.tooMany();
        return new IncidentTable(places, ignored, rows);
    }

    String value(SheetRow row, Column column) {
        Integer place = places.get(column);
        return place == null ? "" : row.cell(place);
    }

    private static int headingRow(List<SheetRow> sheet) {
        for (int i = 0; i < Math.min(sheet.size(), LOOK_IN_FIRST); i++)
            if (sheet.get(i).cells().stream()
                            .filter(name -> Column.of(name).isPresent())
                            .count()
                    >= 2) return i;
        throw new InvalidRequestException(
                "No column headings were found on the first sheet. Download the sample file to see the format.");
    }
}

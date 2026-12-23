package com.incidentassistant.upload;

import java.util.List;

/** number: the row number as shown in Excel, so the user can find the mistake. */
record SheetRow(int number, List<String> cells) {
    String cell(int index) {
        return index < cells.size() ? cells.get(index) : "";
    }
}

package com.incidentassistant.upload;

import java.util.List;

/** number: Excel mein dikhne wala line number, taaki user galti dhoondh sake. */
record SheetRow(int number, List<String> cells) {
    String cell(int index) {
        return index < cells.size() ? cells.get(index) : "";
    }
}

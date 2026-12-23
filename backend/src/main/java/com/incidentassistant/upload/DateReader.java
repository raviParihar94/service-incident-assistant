package com.incidentassistant.upload;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/** Text mein likhi date. India ki tarah din pehle: 05/11/2026 yaani 5 November. */
final class DateReader {
    private static final List<DateTimeFormatter> FORMATS = Stream.of("uuuu-M-d", "d/M/uuuu", "d-M-uuuu", "d.M.uuuu", "d-MMM-uuuu", "d MMM uuuu")
        .map(p -> new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(p).toFormatter(Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT)).toList();

    private DateReader() {}

    static Optional<LocalDate> read(String text) {
        String day = text.split("[ T](?=\\d{1,2}:)", 2)[0].strip();
        for (DateTimeFormatter format : FORMATS) {
            try {
                return Optional.of(LocalDate.parse(day, format));
            } catch (DateTimeParseException e) {
                // agla format
            }
        }
        return Optional.empty();
    }
}

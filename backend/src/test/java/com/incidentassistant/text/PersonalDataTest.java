package com.incidentassistant.text;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PersonalDataTest {
    @ParameterizedTest
    @CsvSource({
        "gstin 29ABCDE1234F1Z5 wrong, gstin [GSTIN] wrong",
        "gstin 29abcde1234f1z5, gstin [GSTIN]",
        "call 9000000000 now, call [PHONE] now",
        "call +91 90000-00000, call [PHONE]",
        "mail a.b@example.com please, mail [EMAIL] please",
        "vin MA1AB2CD3EF456789 missing, vin [VIN] missing",
        "car MH12AB1234 claim, car [VEHICLE] claim",
        "car MH 12 AB 1234 claim, car [VEHICLE] claim"
    })
    void hidesPersonalData(String input, String expected) {
        assertThat(PersonalData.mask(input)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "error FE2083",
                "part 9C1320032 not registered",
                "ERR-200 on invoice",
                "ticket 1468974",
                "error on 22 dec 2026"
            })
    void keepsErrorCodesPartNumbersAndDates(String input) {
        assertThat(PersonalData.mask(input)).isEqualTo(input);
    }
}

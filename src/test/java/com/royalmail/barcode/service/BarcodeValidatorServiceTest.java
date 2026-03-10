package com.royalmail.barcode.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class BarcodeValidatorServiceTest {

    private final BarcodeValidatorServiceImpl service = new BarcodeValidatorServiceImpl();

    // Valid barcodes
    @ParameterizedTest
    @ValueSource(strings = {
        "AB473124829GB",
        "AA473124829GB",
        "ZZ000000005GB"
    })
    void validBarcodeIsAccepted(String barcode) {
        assertThat(service.validate(barcode)).isTrue();
    }

    // Invalid check digit
    @ParameterizedTest
    @ValueSource(strings = {
        "AB473124820GB", "AB473124821GB", "AB473124822GB",
        "AB473124823GB", "AB473124824GB", "AB473124825GB",
        "AB473124826GB", "AB473124827GB", "AB473124828GB"
    })
    void wrongCheckDigitIsInvalid(String barcode) {
        assertThat(service.validate(barcode)).isFalse();
    }

    // Invalid prefix
    @ParameterizedTest
    @ValueSource(strings = {
        "ab473124829GB",
        "1B473124829GB",
        " B473124829GB"
    })
    void invalidPrefixIsInvalid(String barcode) {
        assertThat(service.validate(barcode)).isFalse();
    }

    // Invalid serial
    @ParameterizedTest
    @ValueSource(strings = {
        "ABA7312482 GB",
        "AB47312489GB"
    })
    void invalidSerialIsInvalid(String barcode) {
        assertThat(service.validate(barcode)).isFalse();
    }

    // Invalid country code
    @ParameterizedTest
    @ValueSource(strings = {
        "AB473124829US",
        "AB473124829gb"
    })
    void invalidCountryCodeIsInvalid(String barcode) {
        assertThat(service.validate(barcode)).isFalse();
    }

    // Wrong total length
    @ParameterizedTest
    @ValueSource(strings = {
        "AB4731248291GB",  // 14 chars
        "AB47312482GB",    // 12 chars
        ""
    })
    void wrongLengthIsInvalid(String barcode) {
        assertThat(service.validate(barcode)).isFalse();
    }

    // Null input
    @Test
    void nullIsInvalid() {
        assertThat(service.validate(null)).isFalse();
    }

    // Check-digit algorithm edge cases
    @ParameterizedTest
    @CsvSource({
        "00000000, 5",   // sum=0  → 11-(0 mod 11)=11  → 5
        "02000000, 0",   // sum=12 → 11-(12 mod 11)=10 → 0
        "47312482, 9"    // specification example
    })
    void calculateCheckDigitReturnsExpected(String serial, int expected) {
        assertThat(service.calculateCheckDigit(serial)).isEqualTo(expected);
    }
}

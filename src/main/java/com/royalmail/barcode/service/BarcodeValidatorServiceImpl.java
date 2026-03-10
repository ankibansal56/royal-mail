package com.royalmail.barcode.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class BarcodeValidatorServiceImpl implements BarcodeValidatorService {

    private static final Logger log = LoggerFactory.getLogger(BarcodeValidatorServiceImpl.class);

    private static final Pattern S10_PATTERN = Pattern.compile("^([A-Z]{2})(\\d{8})(\\d)GB$");

    private static final int[] WEIGHTS = {8, 6, 4, 2, 3, 5, 9, 7};

    @Override
    public boolean validate(String barcode) {
        log.debug("Validating barcode: {}", barcode);

        if (barcode == null) {
            log.warn("Validation failed: barcode is null");
            return false;
        }

        Matcher matcher = S10_PATTERN.matcher(barcode);
        if (!matcher.matches()) {
            log.warn("Validation failed: barcode '{}' does not match S10 format", barcode);
            return false;
        }

        String serial = matcher.group(2);
        int providedCheckDigit = Character.getNumericValue(matcher.group(3).charAt(0));
        int expectedCheckDigit = calculateCheckDigit(serial);

        if (providedCheckDigit != expectedCheckDigit) {
            log.warn("Validation failed: barcode '{}' has invalid check digit (expected {}, got {})",
                    barcode, expectedCheckDigit, providedCheckDigit);
            return false;
        }

        log.debug("Barcode '{}' is valid", barcode);
        return true;
    }

    int calculateCheckDigit(String serial) {
        int sum = 0;
        for (int i = 0; i < 8; i++)
            sum += Character.getNumericValue(serial.charAt(i)) * WEIGHTS[i];

        int check = 11 - (sum % 11);

        if (check == 10) {
            return 0;
        }
        if (check == 11) {
            return 5;
        }
        return check;
    }

}

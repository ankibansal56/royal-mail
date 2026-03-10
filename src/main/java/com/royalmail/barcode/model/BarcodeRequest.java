package com.royalmail.barcode.model;

import jakarta.validation.constraints.NotBlank;

public record BarcodeRequest(
        @NotBlank(message = "barcode must not be blank") String barcode) {}

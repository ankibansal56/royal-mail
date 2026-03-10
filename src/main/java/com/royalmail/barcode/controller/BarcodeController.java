package com.royalmail.barcode.controller;

import com.royalmail.barcode.model.BarcodeRequest;
import com.royalmail.barcode.model.ValidationResponse;
import com.royalmail.barcode.service.BarcodeValidatorService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/validate")
public class BarcodeController {

    private final BarcodeValidatorService validatorService;

    public BarcodeController(BarcodeValidatorService validatorService) {
        this.validatorService = validatorService;
    }

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ValidationResponse> validate(@Valid @RequestBody BarcodeRequest request) {
        boolean result = validatorService.validate(request.barcode());
        return ResponseEntity.ok(new ValidationResponse(result));
    }
}

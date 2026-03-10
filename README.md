# Barcode Validator – Royal Mail S10

A small Spring Boot service I built to validate Royal Mail S10 barcodes. It exposes a single POST endpoint that takes a barcode string and tells you whether it's valid or not.

## What you need to run this

- Java 21
- Maven 3.8+

## Running it locally

```bash
cd barcode-validator
mvn spring-boot:run
```

Runs on http://localhost:8081.

## How to use it

Send a POST request to `/validate` with the barcode in the body:

```bash
curl -X POST http://localhost:8081/validate -H "Content-Type: application/json" -d "{\"barcode\": \"AA473124829GB\"}"
```

Response:

```json
{ "valid": true }
```

or

```json
{ "valid": false }
```

If the request is malformed (empty barcode, bad JSON, etc.) you'll get a `400` with a short error message explaining what went wrong.

## Running the tests

```bash
mvn test
```

There are two test classes:

- `BarcodeValidatorServiceTest` – unit tests for the check-digit logic and all the structural rules
- `BarcodeControllerIntegrationTest` – spins up the full Spring context with MockMvc and tests the HTTP layer

## Assumptions

### Barcode format
- **GB only.** Anything other than `GB` is rejected.
- **Prefix is any two uppercase letters.** Royal Mail uses a specific subset of service indicators in practice (e.g. `AA`, `AB`, `CA`), but I haven't enforced that — only the two-uppercase-letter structure is validated.

### Input handling
- **No trimming.** The barcode is validated as-is. A leading or trailing space will fail as a format error. I left this intentional so the caller has full control, but it's worth flagging if barcodes are being pasted in from user input.
- **Null is handled in the service.** The `@NotBlank` constraint on the request DTO catches blank/missing values at the HTTP layer, but the service also guards against null in case it's ever called directly.

### API design
- **POST instead of GET.** A `GET /validate?barcode=...` would be more conventional for a read-only query, but POST with a JSON body keeps the barcode out of URLs, browser history, and server access logs. Given barcodes are tied to customer parcels, that felt like the right trade-off.
- **HTTP 200 for both valid and invalid barcodes.** Invalid barcodes are a business result, not an error. `422 Unprocessable Entity` would be the alternative, but 200 keeps the response handling simple for callers.
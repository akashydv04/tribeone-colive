# Implementation Plan

## Overview
Fix the 500 error on `POST /api/payments/create-order` by moving Razorpay credentials out of hardcoded values in `RazorpayController.java` into environment variables (`.env`), adding proper error logging and standardized error responses, and ensuring Razorpay is only called when configured. All changes are backend-only; no frontend changes required.

## Types
No new types or type system changes required.

## Files

### New files
None required.

### Existing files to modify

1. **`src/main/resources/application.properties`**
   - Ensure `payment.razorpay.enabled`, `payment.razorpay.key-id`, `payment.razorpay.key-secret` use environment variable placeholders (already present at lines 39-41).
   - No changes needed — already configured correctly.

2. **`.env`** (at `/Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone-colive-backend/.env`)
   - Add `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, and `RAZORPAY_ENABLED=true` lines.

3. **`src/main/java/com/tribe/onecolive/controller/payment/RazorpayController.java`**
   - Replace hardcoded `RAZORPAY_KEY` and `RAZORPAY_SECRET` (lines 22-23) with values injected via `@Value` from `payment.razorpay.key-id` and `payment.razorpay.key-secret`.
   - Add a check for `payment.razorpay.enabled` (from `@Value("${payment.razorpay.enabled:false}")`) — if disabled, return a clear 503/500 error stating Razorpay is not configured.
   - In `createOrder` (lines 86-107): catch `RazorpayException`, log the full stack trace, and return `ResponseEntity.status(500).body(Map.of("error", ...))` — keep existing behavior but add `log.error()` for debugging.
   - Add SLF4J `Logger` for the class.
   - Optionally inject `RazorpayClient` as a Spring bean instead of instantiating per request (minimal change: keep per-request instantiation for now).

4. **`src/main/java/com/tribe/onecolive/exception/GlobalExceptionHandler.java`**
   - No changes required — `PaymentException` handler already exists at line 339.

### Files to delete or move
None.

### Configuration updates
- `.env`: Add Razorpay test credentials (user action required).

## Functions
No new functions required.

### Modified functions
- `RazorpayController.createOrder()` — add error logging for `RazorpayException`.
- `RazorpayController` constructor/field initialization — replace hardcoded keys with `@Value`-injected fields.

## Classes
### Modified classes
- `RazorpayController` — replace hardcoded Razorpay credentials with Spring `@Value` injection; add enabled-check; add error logging.

## Dependencies
No dependency changes required. `com.razorpay:razorpay-java:1.4.8` is already in `pom.xml` (line 150).

## Testing
- Manual test: call `POST /api/payments/create-order` with valid test amount and verify response.
- Verify that without Razorpay credentials, the endpoint returns a clear error instead of a cryptic 500.
- Existing tests (if any) under `src/test/` should still pass — run `./mvnw test` after changes.

## Implementation Order
1. User adds Razorpay test credentials to `.env` file.
2. Edit `RazorpayController.java` to use `@Value` for credentials and add enabled-check + logging.
3. Run `./mvnw clean compile` to verify compilation.
4. Run `./mvnw spring-boot:run` to start the application.
5. Test `POST /api/payments/create-order` endpoint.
6. (Optional) Run `./mvnw test` to ensure no regressions.
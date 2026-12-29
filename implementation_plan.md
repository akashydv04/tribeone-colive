# Backend Refactoring and Bug Fixes

This plan outlines the necessary refactoring and bug fixes in the Java backend (`tribeone-colive-backend`) to address issues identified during the frontend QA phase.

## User Review Required

The following changes involve logic updates that may affect existing API contracts.

### [PropertyController.java](file:///Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone-colive-backend/src/main/java/com/tribe/onecolive/controller/PropertyController.java)
- [NEW/MODIFY] Add an explicit DELETE endpoint for property hard-deletion.

### [TenantComplaintService.java](file:///Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone-colive-backend/src/main/java/com/tribe/onecolive/service/tenant/TenantComplaintService.java)
- [MODIFY] Remove hardcoded `findByPropertyOwnerId(12L)` and implement dynamic owner ID lookup.

### [TenantListResponseDTO.java](file:///Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone-colive-backend/src/main/java/com/tribe/onecolive/dto/tenant/TenantListResponseDTO.java)
- [MODIFY] Add missing fields: `userId`, `dateOfBirth`, `occupation`, `jobAddress`, `gender`, `addressProofType`, `propertyName`, and `ownerContact`.

### [DashboardService.java](file:///Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone-colive-backend/src/main/java/com/tribe/onecolive/service/DashboardService.java)
- [MODIFY] Fix null checks for `rent.getNotes()`.
- [MODIFY] Remove mutation of `totalPendingAmount` on `GET` requests.
- [MODIFY] Fix unchecked `.get()` calls to prevent HTTP 500 errors.

### [InvoiceController.java](file:///Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone-colive-backend/src/main/java/com/tribe/onecolive/controller/invoice/InvoiceController.java)
- [MODIFY] Implement actual invoice generation logic instead of the current stub.

## Verification Plan

### Automated Tests
- Run existing unit tests for the modified services.
- Add new unit tests to verify the fixes (e.g., dynamic owner ID lookup, proper invoice generation).

### Manual Verification
- Deploy to a test environment and verify the fixed endpoints using Postman or the frontend app.

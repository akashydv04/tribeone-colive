# Implementation Plan

## Overview

Complete the tenant image upload flow to a fully functional, production-ready state where the development environment requires only production credentials to be swapped. Investigation confirmed that the backend tenant image entities, repositories, services, and endpoints already exist and mirror the property image flow. Remaining gaps: (1) SecurityConfig does not permit public GET access to /api/files/tenants/** so tenant images cannot render in the app; (2) no unit or integration tests cover the tenant image service/controller methods; (3) Flutter add_tenant_screen.dart and tenant_edit_profile_screen.dart use the generic media-upload endpoint instead of the dedicated tenant upload endpoints; (4) .env contains hardcoded secrets that must be externalized per environment. This plan fixes security, adds test coverage, aligns Flutter to dedicated endpoints, and validates the dev environment builds and tests cleanly.

## Types

### Existing Types (no changes required)

- TenantImage (src/main/java/com/tribe/onecolive/model/tenant/response/TenantImage.java) — JPA entity with @Lob byte[] imageData, String contentType, Long userId, @ManyToOne TenantDetails tenant, getUrl() returning /api/files/tenants/image/{id}.
- TenantImageResponse (src/main/java/com/tribe/onecolive/model/tenant/response/TenantImageResponse.java) — DTO with Long id, String url, String contentType.
- TenantDetails (src/main/java/com/tribe/onecolive/model/tenant/response/TenantDetails.java) — keeps existing tenantImage String field for backward compatibility.
- AddTenantRequest (src/main/java/com/tribe/onecolive/model/tenant/request/AddTenantRequest.java) — keeps tenantImage String field; dedicated image upload uses multipart file separately.

### New Types

None required — all entity/DTO types already exist.

## Files

### New files

1. src/test/java/com/tribe/onecolive/service/tenant/TenantImageServiceTest.java
   - New unit test class for TenantService tenant image methods (uploadTenantImage, getTenantImages, getTenantImageData).

### Existing files to modify

1. src/main/java/com/tribe/onecolive/config/SecurityConfig.java
   - Add HttpMethod.GET permitAll for /api/files/tenants/** so tenant images can be served publicly to landlords and other tenants (mirrors existing /api/files/profiles/** and /api/files/properties/** rules).
   - Keep upload endpoints (POST /api/files/upload/tenant, POST /api/tenant/upload-image) behind authentication.

2. src/test/java/com/tribe/onecolive/service/tenant/TenantServiceTest.java
   - Add unit tests for uploadTenantImage, getTenantImages, getTenantImageData (mocking TenantImageRepository, TenantDetailsRepository).

3. src/test/java/com/tribe/onecolive/controller/tenant/TenantControllerIntegrationTest.java
   - Add integration tests for POST /api/tenant/upload-image and GET /api/tenant/images/{tenantId}.

4. /Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone_studio/lib/home/tenant/add_tenant_screen.dart
   - Switch image upload from generic media-upload endpoint to dedicated tenant upload endpoint (Endpoints.uploadTenantImage maps to tenant/upload-image).
   - Parse response per TenantImageResponse contract (id, url, contentType).

5. /Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone_studio/lib/home/tenant/tenant_edit_profile_screen.dart
   - Switch image upload from generic media-upload endpoint to dedicated tenant upload endpoint.
   - Parse response per TenantImageResponse contract.

6. /Users/akashyadav/AndroidStudioProjects/TribeOneBackend/tribeone_studio/lib/constants/endpoints.dart
   - Add static const String uploadTenantImage = 'tenant/upload-image'; and static const String getTenantImages = 'tenant/images/'; if not already present.

7. .env (gitignored — do not commit)
   - Replace hardcoded secrets (JWT_SECRET_KEY, MAIL_PASSWORD, RAZORPAY_KEY_SECRET) with placeholder values and document that production credentials must be injected at deploy time via environment variables or secret manager.

8. .env.example
   - Update to reflect required production credential placeholders and document the credential-swap-only deployment story.

### Files to delete or move
None.

### Configuration updates
- SecurityConfig: permit public GET for /api/files/tenants/**.
- application-test.properties: already configured with H2 in-memory DB; no changes needed.
- No new application dependencies required.

## Functions

### New functions

1. uploadTenantImage_WhenValidFile_ReturnsImageResponseWithUrl in TenantImageServiceTest.java (new test file)
   - Mock tenantDetailsRepository.findById returns a tenant; mock tenantImageRepository.save returns saved TenantImage.
   - Call tenantService.uploadTenantImage(mockMultipartFile, 1L).
   - Assert response id, url equals /api/files/tenants/image/{id}, contentType.

2. uploadTenantImage_WhenEmptyFile_ThrowsIllegalArgumentException in TenantImageServiceTest.java
   - Pass empty MultipartFile.
   - Assert IllegalArgumentException thrown.

3. getTenantImages_WhenImagesExist_ReturnsListOfResponses in TenantImageServiceTest.java
   - Mock tenantImageRepository.findByTenantId returns list of TenantImage.
   - Call tenantService.getTenantImages(1L).
   - Assert list size and url values.

4. getTenantImages_WhenNoImages_ReturnsEmptyList in TenantImageServiceTest.java
   - Mock empty list from tenantImageRepository.findByTenantId.
   - Assert empty list returned.

5. getTenantImageData_WhenImageExists_ReturnsByteArray in TenantImageServiceTest.java
   - Mock tenantImageRepository.findById returns TenantImage with imageData.
   - Call tenantService.getTenantImageData(1L).
   - Assert byte array equals imageData.

6. testUploadTenantImage_Success in TenantControllerIntegrationTest.java
   - POST /api/tenant/upload-image with multipart file + tenantId.
   - Assert HTTP 200 and response contains image url.

7. testGetTenantImages_Success in TenantControllerIntegrationTest.java
   - GET /api/tenant/images/{tenantId}.
   - Assert HTTP 200 and list of images.

### Modified functions

None on existing production functions — only additions. SecurityConfig securityFilterChain modified to add tenant image permit rule.

### Removed functions
None.

## Classes

### New classes

1. TenantImageServiceTest — unit test class in src/test/java/com/tribe/onecolive/service/tenant/.

### Modified classes

1. SecurityConfig — add requestMatchers(HttpMethod.GET, "/api/files/tenants/**").permitAll() to authorizeHttpRequests.
2. TenantServiceTest — add image method unit tests.
3. TenantControllerIntegrationTest — add image endpoint integration tests.

### Removed classes
None.

## Dependencies

No new dependencies. Backend uses existing spring-boot-starter-data-jpa, spring-boot-starter-web, MultipartFile, H2 test database. Flutter uses existing http, http_parser, image_picker dependencies already in pubspec.yaml. No version changes required.

## Testing

### Unit tests (new file: TenantImageServiceTest.java)
- uploadTenantImage_WhenValidFile_ReturnsImageResponseWithUrl
- uploadTenantImage_WhenEmptyFile_ThrowsIllegalArgumentException
- getTenantImages_WhenImagesExist_ReturnsListOfResponses
- getTenantImages_WhenNoImages_ReturnsEmptyList
- getTenantImageData_WhenImageExists_ReturnsByteArray

### Integration tests (TenantControllerIntegrationTest.java)
- testUploadTenantImage_Success — POST /api/tenant/upload-image with multipart file.
- testGetTenantImages_Success — GET /api/tenant/images/{tenantId}.

### Validation
- ./mvnw clean compile must succeed.
- ./mvnw test must pass all existing and new tests.
- Flutter: flutter analyze must pass with no errors on modified screens/endpoints.
- Dev environment: Docker Compose dev stack (docker-compose.dev.yml) must start MySQL, Redis, MailHog, and app; app must connect and endpoints reachable.

## Implementation Order

1. Security fix — Modify SecurityConfig.java to permit public GET for /api/files/tenants/** (unblocks image rendering).
2. Flutter endpoint alignment — Add dedicated tenant image endpoints to endpoints.dart; switch add_tenant_screen.dart and tenant_edit_profile_screen.dart from generic media-upload to dedicated tenant upload endpoint; parse TenantImageResponse contract.
3. Credential externalization — Update .env and .env.example to replace hardcoded secrets with placeholders; document production credential swap procedure.
4. Unit tests — Create TenantImageServiceTest.java with 5 tests covering image upload/list/retrieve.
5. Integration tests — Add 2 integration tests to TenantControllerIntegrationTest.java for tenant image endpoints.
6. Build & test verification — Run ./mvnw clean compile and ./mvnw test.
7. Flutter analysis — Run flutter analyze on modified Flutter files.
8. Dev environment validation — Bring up docker-compose.dev.yml and verify app starts and endpoints respond.
9. Final review — Confirm credential-swap-only story: only .env production values differ between dev and prod.
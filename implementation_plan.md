# Implementation Plan

## Overview

Fix the tenant image upload flow to work like the property image flow. Currently, tenant images are stored as a plain String URL in `TenantDetails` with no dedicated file upload mechanism, BLOB storage, or image serving endpoints. Properties have a complete flow: `PropertyImage` entity (BLOB `@Lob byte[]`), `PropertyImageRepository`, dedicated upload/download endpoints in `FileController` (`/api/files/properties/upload/{propertyId}` and `/api/files/properties/image/{id}`), and integration in `PropertyController`. The tenant flow lacks all of these. This plan creates a `TenantImage` entity, `TenantImageRepository`, dedicated upload/download endpoints, and integrates them into `TenantController`.

## Types

### New Type: `TenantImage` (entity)
- **File**: `src/main/java/com/tribe/onecolive/model/tenant/response/TenantImage.java`
- **Purpose**: JPA entity for storing tenant images as BLOBs, mirroring `PropertyImage`.
- **Fields**:
  - `Long id` — @Id, @GeneratedValue
  - `byte[] imageData` — @Lob, @Column(length = 16777215), @JsonIgnore
  - `String contentType` — @Column
  - `Long userId` — @Column, @JsonIgnore (the tenant's User id)
  - `TenantDetails tenant` — @ManyToOne, @JoinColumn(name = "tenant_id"), @JsonBackReference
- **Methods**:
  - `String getUrl()` — @JsonProperty("url"), returns `/api/files/tenants/image/{id}` or null
  - Getters/setters for all fields
  - Constructors: no-arg, all-args

### New Type: `TenantImageResponse` (response DTO)
- **File**: `src/main/java/com/tribe/onecolive/model/tenant/response/TenantImageResponse.java`
- **Purpose**: Response DTO for tenant image upload endpoints.
- **Fields**: `Long id`, `String url`, `String contentType`
- **Methods**: Getters/setters, constructors

### Modified Type: `AddTenantRequest`
- **File**: `src/main/java/com/tribe/onecolive/model/tenant/request/AddTenantRequest.java`
- **Changes**: Keep `tenantImage` String field for backward compatibility. Image upload flow uses multipart file + TenantImage entity instead.

## Files

### New files

1. **`src/main/java/com/tribe/onecolive/model/tenant/response/TenantImage.java`**
   - JPA entity for tenant image BLOB storage, modeled after `PropertyImage`.

2. **`src/main/java/com/tribe/onecolive/model/tenant/response/TenantImageResponse.java`**
   - Response DTO for image upload endpoints.

3. **`src/main/java/com/tribe/onecolive/repository/tenant/TenantImageRepository.java`**
   - JPA repository extending `JpaRepository<TenantImage, Long>`.
   - Query methods: `findByTenantId(Long tenantId)`, `findByUserIdAndTenantIsNull(Long userId)`.

### Existing files to modify

1. **`src/main/java/com/tribe/onecolive/controller/FileController.java`**
   - Add `TenantImageRepository` and `TenantDetailsRepository` autowired fields.
   - Add `@PostMapping("/upload/tenant")` endpoint — uploads tenant image as BLOB, saves to TenantImage entity.
   - Add `@GetMapping("/tenants/image/{id}")` endpoint — serves tenant image BLOB by id.
   - Add `@GetMapping("/tenants/{tenantId}")` endpoint — lists all images for a tenant.
   - Add imports for `TenantImage`, `TenantImageRepository`, `TenantDetailsRepository`.

2. **`src/main/java/com/tribe/onecolive/controller/tenant/TenantController.java`**
   - Add `@PostMapping("/api/tenant/upload-image")` endpoint — delegates to file upload logic.
   - Add `@GetMapping("/api/tenant/images/{tenantId}")` endpoint — lists tenant images.
   - Update `addTenant()` to work with the new image flow.
   - Add imports for `TenantImage`, `TenantImageRepository`, `MultipartFile`.

3. **`src/main/java/com/tribe/onecolive/service/tenant/TenantService.java`**
   - Inject `TenantImageRepository`.
   - Add method `TenantImageResponse uploadTenantImage(MultipartFile file, Long tenantId)` — saves image BLOB.
   - Add method `List<TenantImageResponse> getTenantImages(Long tenantId)` — lists images for a tenant.
   - Add method `byte[] getTenantImageData(Long imageId)` — retrieves image data for serving.

4. **`src/main/java/com/tribe/onecolive/model/tenant/response/TenantDetails.java`**
   - Keep existing `tenantImage` String field (backward compat). No changes needed.

### Files to delete or move
None.

### Configuration updates
None required.

## Functions

## Functions

### New functions

1. `TenantImageResponse uploadTenantImage(MultipartFile file, Long tenantId)` in `TenantService.java`
   - Validates file is not empty.
   - Converts MultipartFile to byte[].
   - Creates `TenantImage` entity with imageData, contentType, tenantId, userId.
   - Saves via `tenantImageRepository.save()`.
   - Returns `TenantImageResponse` with id, url, contentType.

2. `List<TenantImageResponse> getTenantImages(Long tenantId)` in `TenantService.java`
   - Calls `tenantImageRepository.findByTenantId(tenantId)`.
   - Maps each to `TenantImageResponse` (id, url, contentType).

3. `byte[] getTenantImageData(Long imageId)` in `TenantService.java`
   - Calls `tenantImageRepository.findById(imageId)`.
   - Returns imageData byte[].

4. `@PostMapping("/api/tenant/upload-image")` in `TenantController.java`
   - Accepts `MultipartFile file` and `Long tenantId` as request params.
   - Calls `tenantService.uploadTenantImage(file, tenantId)`.
   - Returns `ResponseEntity<APIResponse<TenantImageResponse>>`.

5. `@GetMapping("/api/tenant/images/{tenantId}")` in `TenantController.java`
   - Calls `tenantService.getTenantImages(tenantId)`.
   - Returns `ResponseEntity<APIResponse<List<TenantImageResponse>>>`.

### Modified functions
None on existing functions — only additions.

### Removed functions
None.

## Classes

### New classes

1. `TenantImage` — JPA entity in `model.tenant.response` package.
2. `TenantImageResponse` — Response DTO in `model.tenant.response` package.
3. `TenantImageRepository` — JPA repository in `repository.tenant` package.

### Modified classes

1. `TenantService` — add `TenantImageRepository` injection, add image upload/list/retrieve methods.
2. `TenantController` — add image upload and list endpoints.
3. `FileController` — add tenant image upload/download/list endpoints (mirrors property flow).

### Removed classes
None.

## Dependencies

No new dependencies. Uses existing `JpaRepository`, `MultipartFile`, `FileStorageService` patterns already in the project.

## Testing

## Testing

### Unit tests (TenantServiceTest)
- `uploadTenantImage_WhenValidFile_ReturnsImageResponseWithUrl`
- `uploadTenantImage_WhenEmptyFile_ThrowsIllegalArgumentException`
- `getTenantImages_WhenImagesExist_ReturnsListOfResponses`
- `getTenantImages_WhenNoImages_ReturnsEmptyList`
- `getTenantImageData_WhenImageExists_ReturnsByteArray`

### Integration tests (TenantControllerIntegrationTest)
- `testUploadTenantImage_Success` — POST `/api/tenant/upload-image` with multipart file.
- `testGetTenantImages_Success` — GET `/api/tenant/images/{tenantId}`.

### Validation
- `./mvnw clean compile` must succeed.
- `./mvnw test` must pass all existing and new tests.

## Implementation Order

1. Create `TenantImage.java` entity.
2. Create `TenantImageResponse.java` DTO.
3. Create `TenantImageRepository.java` repository.
4. Modify `TenantService.java`: inject `TenantImageRepository`, add `uploadTenantImage()`, `getTenantImages()`, `getTenantImageData()`.
5. Modify `TenantController.java`: add image upload and list endpoints.
6. Modify `FileController.java`: add tenant image upload/download/list endpoints (mirrors property flow).
7. Update `TenantServiceTest.java` with new unit tests.
8. Update `TenantControllerIntegrationTest.java` with new integration tests.
9. Run `./mvnw clean compile` and `./mvnw test` to verify.
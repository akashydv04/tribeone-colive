# API & Service Communication Contracts

The application exposes a REST API through multiple controllers in one deployable service. Requests use synchronous HTTP and are handled through the controller, service, and repository layers.

## Service Catalog

| Service | Port | Category | Purpose |
|---|---:|---|---|
| `keshavnest-colive` | 8005 by default; 8080 in production/staging | API Layer | Authentication, property, tenant, room, rent, payment, invoice, and user APIs in one Spring Boot deployment. |

## API Endpoints Inventory

The API has more than 30 route handlers. Routes are grouped by controller; placeholders such as `{id}` are path parameters.

| Service | Method | Path | Request Type | Response Type |
|---|---|---|---|---|
| `AuthenticationController` | POST | `/api/auth/signup`, `/login`, `/logout`, `/reset-password/request`, `/reset-password`, `/change-password`, `/google-signup`, `/google-login`, `/refresh-token`, `/validate-token` | Authentication request DTOs or token data | Authentication/token response |
| `UserController` | GET/POST/PUT/DELETE | `/api/users`, `/register`, `/{id}`, `/userInfo`, `/profile`, `/user_profile`, `/upload`, `/profile-image` | User request DTOs; multipart profile image for `/profile-image` | User/API response; image upload response |
| `PropertyController` (property package) | GET | `/api/property/amenities`, `/getPropertiesByUserId`, `/availability/{propertyId}`, `/rooms/{propertyId}`, `/dashboard/{propertyId}`, `/{propertyId}/images` | Path parameters; no body for catalogue and list requests | `APIResponse` with amenity definitions, properties, availability, rooms, dashboard, or image metadata |
| `PropertyController` (property package) | POST/PUT/DELETE | `/api/property/addProperty`, `/updateProperty`, `/update/{propertyId}`, `/status/{propertyId}`, `/room-status/{propertyId}/{roomId}`, `/{propertyId}/images`, `/{propertyId}/images/{imageId}` | `PropertyDetailsRequest`, status data, multipart image files, or path parameters | `APIResponse` containing property, room, or image results |
| `PropertyController` (v1) | PUT | `/api/v1/properties/{propertyId}/update-listing`, `/details-only` | `PropertyDetailsDTO` | `PropertyDetailsDTO` |
| `TenantController` | GET/POST/PUT/DELETE | `/api/tenant`, `/getAvailableRooms`, `/getPropertyList`, `/testMail`, `/self`, `/updateTenantRentDetails`, `/assign-room`, `/reassign-room`, `/vacate-room`, `/room-assignment/{tenantId}`, `/available-rooms-for-assignment`, `/comprehensive-dashboard` | Tenant/room assignment DTOs and path/query parameters | Tenant, room, dashboard, or `APIResponse` data |
| `TenantComplaintController` | GET/POST | `/api/tenant/raiseComplaint`, `/api/tenant/{tenantId}`, `/api/tenant/getComplaintListByTenant`, `/api/tenant/getComplaintListByOwner`, `/api/tenant/updateComplaint` | Complaint request DTOs and path/query parameters | Complaint/API response |
| `RoomController` | GET/PUT | `/api/room/{roomId}`, `/status/{status}`, `/available/{propertyId}`, `/{roomId}/occupancy`, `/bulk-status-update` | Room status DTOs and path parameters | Room, occupancy, or room list |
| `RentController` | GET/POST/PUT/DELETE | `/api/rent`, `/api/rent/{id}`, `/api/rent/tenant/{tenantId}` | Rent DTOs and path parameters | Rent or rent list |
| `InvoiceController` | GET/POST | `/api/invoices/{id}`, `/number/{invoiceNumber}`, `/tenant/{tenantId}`, `/rent/{rentId}`, `/download/{fileName}`, `/view/{fileName}`, `/generate/{rentId}`, `/send-email/{invoiceId}`, `/test-email` | Invoice/rent identifiers and request DTOs | Invoice DTO, file stream, or API response |
| `FileController` | GET/POST/DELETE | `/api/files/invoices/{fileName}`, `/invoices/{fileName}/download`, `/profiles/{fileName}`, `/profiles/user/{userId}`, `/properties/image/{imageId}`, `/documents/{fileName}`, `/info/{folder}/{fileName}`, `/upload/property`, `/upload/profile`, `/upload/document`, `/invoices/{fileName}` | Path parameters or multipart files | Raw file/image bytes or upload/delete metadata |
| `MediaController` | POST | `/api/media-upload` | Multipart media file | Upload metadata |
| `RazorpayController` | POST | `/api/payments/verify`, `/api/payments/create-order` | Payment order/verification DTOs | Payment API response |
| `PostController` | GET/POST/PUT/DELETE | `/api/posts`, `/api/posts/{id}`, `/api/posts/my-posts` | Post DTOs and path parameters | Post or post list |
| `ServiceRequestController` | GET/POST | `/api/serviceRequest`, `/api/serviceRequest/{tenantId}`, `/getServiceRequestsByTenant`, `/getServiceRequestsByOwner`, `/updateServiceRequest` | Service request DTOs and path parameters | Service request/API response |
| `BankingController` | GET/POST/PUT | `/api/bank/add`, `/api/bank/details`, `/api/bank/edit` | Banking DTOs | Banking/API response |
| `RoleController` | GET | `/api/roles` | None | Role list |
| `DashboardController` | GET | `/api/home/tenant/dashboard/{tenantId}` | Path parameter | Tenant dashboard response |
| `AdminController`, `ManagerController`, `OwnerController` | GET | `/api/admin/dashboard`, `/api/manager/dashboard`, `/api/owner/dashboard` | Authenticated principal | Dashboard/API response |
| `PropertyOwnerTransactionController` | GET | `/property-owner/transaction` | Authenticated principal/query data | Transaction response |
| `FileUploadController` | GET/POST | `/upload`, `/upload/{filename}`, `/upload/all` | Multipart file or path parameter | File metadata, file bytes, or file list |
| `AuthController` | POST | `/api/logout` | Authenticated token/session data | API response |
| `HomeController` | GET | `/` | None | HTML view |

## Management & Observability Endpoints

| Service | Endpoint | Custom Metrics |
|---|---|---|
| `keshavnest-colive` | `/actuator/health`, `/actuator/info` | No custom application metric names found |
| `keshavnest-colive` | `/actuator/metrics`, `/actuator/prometheus` where enabled by profile | Micrometer/Prometheus standard metrics |
| `keshavnest-colive` | `/swagger-ui.html`, `/v3/api-docs` where enabled by profile | OpenAPI documentation; no custom metrics |

## DTOs & Contracts

The API uses mutable Java POJOs such as `PropertyDetailsRequest`, `PropertyDetailsDTO`, `PropertyAmenityOption`, `APIResponse`, and the tenant, room, invoice, rent, and user request/response classes. `PropertyAmenityOption` is an immutable Java record returned by the new property amenities catalogue endpoint. There is no separate API gateway DTO aggregation layer; responses are composed within the application service/controller layers. Jackson handles JSON serialization; `PropertyAmenitiesConverter` stores amenity maps as JSON text and restores JSON boolean, number, and string scalar values.

Springdoc/OpenAPI annotations and configuration are present. Some controllers are hidden from generated Swagger output; the frontend amenity contract is documented separately in `docs/frontend/property-amenities-api.md`.

## Communication Patterns

- **Synchronous:** HTTP/REST from clients to Spring MVC controllers, followed by direct calls to Spring service beans and Spring Data repositories.
- **Asynchronous:** No message broker or asynchronous inter-service transport was found.
- **Resilience:** No application-level retry or circuit-breaker policy was found in the inspected source.
- **Service discovery/gateway:** No service discovery client or API gateway is configured; this is a single application service.
- **Security:** Spring Security with JWT authentication and role checks, including `@PreAuthorize` on protected controller methods. HTTPS is not enforced by the application itself; production TLS must be terminated by the hosting/reverse-proxy layer.
- **Availability:** Profile configuration varies database schema behavior. The API requires its configured database to serve persistence-backed requests.

## Service Technology Matrix

| Service | Web | Data Access | Discovery | Gateway | Actuator | Cache | Metrics |
|---|---|---|---|---|---|---|---|
| `keshavnest-colive` | Spring MVC | Spring Data JPA | None | None | Yes | No application cache found | Micrometer and Prometheus registry |

## Service Communication Sequence

<!-- mermaid-checked: every participant uses `participant Id as "Label"`, no \n in aliases/messages/notes, every alt/opt/loop closed by end, no `:` inside any alias -->
```mermaid
sequenceDiagram
    participant Client as "Property Owner Frontend"
    participant Security as "JWT and Role Security"
    participant Controller as "Property Controller"
    participant Catalog as "Amenity Catalog"
    participant Service as "Property Service"
    participant Database as "Property Database"

    Client->>Security: GET /api/property/amenities with access token
    Security->>Controller: Authorized catalogue request
    Controller->>Catalog: Read available amenity definitions
    Catalog-->>Controller: Definitions with key and valueType
    Controller-->>Client: 200 APIResponse with options
    Client->>Security: POST add or PUT update property
    Security->>Controller: Authorized property request
    Controller->>Catalog: Validate amenity keys and scalar types
    alt All submitted amenity values are valid
        Catalog-->>Controller: Validation succeeded
        Controller->>Service: Add or update property
        Service->>Database: Save property and amenity JSON
        Database-->>Service: Persisted property
        Service-->>Controller: APIResponse with property
        Controller-->>Client: 200 APIResponse with amenities
    else Unknown key or value type mismatch
        Catalog-->>Controller: Validation error
        Controller-->>Client: 400 APIResponse with validation message
    end
```

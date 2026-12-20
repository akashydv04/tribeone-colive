# Implementation Plan

## Overview
Fix the 404 error on `GET /api/tickets/chat/conversation/{conversationId}/messages` when Flutter sends `conversationId=0` (unset/placeholder). The `/messages` endpoint path only carries `conversationId` — it does not include `ticketId` or `ticketType` — so the backend cannot auto-create a conversation from this path alone. Flutter must first call `GET /api/tickets/chat/available/{ticketId}/{ticketType}` to obtain a valid conversation ID. The fix returns a clear HTTP 400 (instead of 404) for invalid conversation IDs (<= 0), with a message instructing the client to call `/available` first. Valid but non-existent conversation IDs (> 0) continue to return 404.

## Types
No new types or type system changes required.

## Files

### Existing files to modify

1. **`src/main/java/com/tribe/onecolive/service/chat/TicketChatService.java`**
   - In `getMessages(Long conversationId, int page, int size)`:
     - Add early validation at the top of the method: if `conversationId == null || conversationId <= 0`, throw `new IllegalArgumentException("Invalid conversation ID: must be a positive value. Call GET /api/tickets/chat/available/{ticketId}/{ticketType} first to create or obtain a conversation.")`.
     - The existing `conversationRepository.findById(conversationId).orElseThrow(() -> new ChatNotFoundException("Conversation not found"))` remains unchanged for valid IDs (> 0) that don't exist in the DB.

2. **`src/main/java/com/tribe/onecolive/controller/chat/TicketChatController.java`**
   - No changes required — the controller already delegates correctly to the service.

3. **`src/main/java/com/tribe/onecolive/exception/GlobalExceptionHandler.java`**
   - Add a new `@ExceptionHandler(IllegalArgumentException.class)` method that returns HTTP 400 with `ErrorResponse` containing message from the exception, error code `INVALID_ARGUMENT`, and status 400.

### Files to delete or move
None.

### Configuration updates
None.

## Functions

### Modified functions
- `TicketChatService.getMessages(Long conversationId, int page, int size)` — add input validation for `conversationId <= 0` throwing `IllegalArgumentException`.

### New functions
- `GlobalExceptionHandler.handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request)` — returns HTTP 400 with error code `INVALID_ARGUMENT`.

## Classes
### Modified classes
- `TicketChatService` — add early input validation in `getMessages`.
- `GlobalExceptionHandler` — add `IllegalArgumentException` handler.

## Dependencies
No dependency changes required.

## Testing
- Manual test: `GET /api/tickets/chat/conversation/0/messages` -> expect HTTP 400 with clear message instead of 404.
- Manual test: `GET /api/tickets/chat/conversation/{validId}/messages` -> expect 200 (unchanged).
- Manual test: `GET /api/tickets/chat/conversation/999999/messages` (non-existent valid ID) -> expect 404 (unchanged).
- Run `./mvnw clean compile` to verify compilation.
- Run `./mvnw test` to ensure no regressions.

## Implementation Order
1. Edit `TicketChatService.java` — add `conversationId <= 0` validation at top of `getMessages`.
2. Edit `GlobalExceptionHandler.java` — add `IllegalArgumentException` handler returning HTTP 400.
3. Run `./mvnw clean compile` to verify compilation.
4. Restart the Spring Boot server.
5. Test `GET /api/tickets/chat/conversation/0/messages` -> expect 400 with clear message.
6. Run `./mvnw test` to ensure no regressions.
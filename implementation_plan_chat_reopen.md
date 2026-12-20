# Implementation Plan: Ticket-Based Chat & Ticket Reopening System

## Overview

Implement a ticket-based chat functionality and ticket reopening feature for the existing Request and Complaint Management System. Every Request (ServiceRequest) and Complaint (TenantRaiseComplaintDetails) ticket will have its own dedicated chat conversation. Messages will be isolated by ticket. Ticket statuses will be standardized to OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED. Chat availability will be synchronized with ticket lifecycle. A Reopen Ticket feature will allow eligible users to reopen resolved/closed tickets while preserving conversation history and audit trail. Real-time communication will use REST-based polling (no existing WebSocket infrastructure).

## Types

### New Entities

**TicketConversation.java**
- Long id (PK)
- Long ticketId — references ServiceRequest.id or TenantRaiseComplaintDetails.id
- TicketType ticketType — SERVICE_REQUEST or COMPLAINT (enum)
- Boolean isActive — chat enabled/disabled based on ticket status
- LocalDateTime createdAt
- LocalDateTime updatedAt

**TicketMessage.java**
- Long id (PK)
- Long conversationId (FK to TicketConversation)
- Long senderId (FK to User.id)
- String messageText — text content (max 4000 chars)
- MessageType messageType — TEXT (extensible to FILE, IMAGE later)
- MessageStatus status — SENT, DELIVERED, READ
- LocalDateTime createdAt
- LocalDateTime readAt — null until read

**MessageReadStatus.java**
- Long id (PK)
- Long messageId (FK to TicketMessage)
- Long readerId (FK to User.id)
- LocalDateTime readAt

**TicketReopenHistory.java**
- Long id (PK)
- Long ticketId — references ticket
- TicketType ticketType — SERVICE_REQUEST or COMPLAINT
- String previousStatus — status before reopen (RESOLVED/CLOSED)
- String newStatus — REOPENED
- Long reopenedBy (FK to User.id)
- String reopenReason
- LocalDateTime reopenedAt

**UnreadMessageCount.java**
- Long ticketId
- TicketType ticketType
- Long userId
- Long unreadCount

### Modified Types

**ServiceRequest.java**
- String status — standardized values: OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED

**TenantRaiseComplaintDetails.java**
- String complaintStatus — standardized values: OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED

### New Enums

**TicketType.java** — SERVICE_REQUEST, COMPLAINT
**MessageType.java** — TEXT
**MessageStatus.java** — SENT, DELIVERED, READ

## Files

### New Files

1. `src/main/java/com/tribe/onecolive/model/chat/TicketConversation.java` — Ticket conversation entity
2. `src/main/java/com/tribe/onecolive/model/chat/TicketMessage.java` — Ticket message entity
3. `src/main/java/com/tribe/onecolive/model/chat/MessageReadStatus.java` — Message read tracking
4. `src/main/java/com/tribe/onecolive/model/chat/TicketReopenHistory.java` — Reopen audit trail
5. `src/main/java/com/tribe/onecolive/model/chat/UnreadMessageCount.java` — Unread message tracking
6. `src/main/java/com/tribe/onecolive/model/enums/TicketType.java` — Ticket type enum
7. `src/main/java/com/tribe/onecolive/model/enums/MessageType.java` — Message type enum
8. `src/main/java/com/tribe/onecolive/model/enums/MessageStatus.java` — Message status enum
9. `src/main/java/com/tribe/onecolive/repository/chat/TicketConversationRepository.java` — JPA repository
10. `src/main/java/com/tribe/onecolive/repository/chat/TicketMessageRepository.java` — JPA repository
11. `src/main/java/com/tribe/onecolive/repository/chat/MessageReadStatusRepository.java` — JPA repository
12. `src/main/java/com/tribe/onecolive/repository/chat/TicketReopenHistoryRepository.java` — JPA repository
13. `src/main/java/com/tribe/onecolive/service/chat/TicketChatService.java` — Chat business logic
14. `src/main/java/com/tribe/onecolive/service/chat/TicketReopenService.java` — Reopen business logic
15. `src/main/java/com/tribe/onecolive/controller/chat/TicketChatController.java` — REST endpoints for chat
16. `src/main/java/com/tribe/onecolive/controller/chat/TicketReopenController.java` — REST endpoints for reopen
17. `src/main/java/com/tribe/onecolive/dto/chat/TicketConversationDTO.java` — Conversation DTO
18. `src/main/java/com/tribe/onecolive/dto/chat/TicketMessageDTO.java` — Message DTO
19. `src/main/java/com/tribe/onecolive/dto/chat/SendMessageRequest.java` — Send message request DTO
20. `src/main/java/com/tribe/onecolive/dto/chat/ReopenTicketRequest.java` — Reopen ticket request DTO
21. `src/main/java/com/tribe/onecolive/exception/ChatNotFoundException.java` — Custom exception
22. `src/main/java/com/tribe/onecolive/exception/TicketNotFoundException.java` — Custom exception
23. `src/main/java/com/tribe/onecolive/exception/UnauthorizedChatAccessException.java` — Custom exception
24. `src/main/java/com/tribe/onecolive/exception/ChatDisabledException.java` — Custom exception

## Functions

### New Functions

**TicketChatService:**
- `TicketConversationDTO getOrCreateConversation(Long ticketId, TicketType ticketType, User user)` — Get existing or create new conversation, validate ticket access
- `List<TicketMessageDTO> getMessages(Long conversationId, int page, int size, User user)` — Paginated message retrieval
- `TicketMessageDTO sendMessage(Long conversationId, SendMessageRequest request, User user)` — Send a message
- `Map<String, Long> getUnreadCounts(Long userId)` — Unread counts per ticket
- `void markMessagesAsRead(Long conversationId, User user)` — Mark messages as read
- `boolean isChatAvailable(Long ticketId, TicketType ticketType)` — Check chat availability based on ticket status

**TicketReopenService:**
- `TicketReopenHistory reopenTicket(Long ticketId, TicketType ticketType, ReopenTicketRequest request, User user)` — Reopen a ticket
- `List<TicketReopenHistory> getReopenHistory(Long ticketId, TicketType ticketType)` — Audit trail

### Modified Functions

**ServiceRequestService:**
- `ServiceRequest updateRequestStatus(Long id, String status)` — Validate status transitions

**TenantComplaintService:**
- `TenantRaiseComplaintDetails updateComplaintStatus(Long id, String status)` — Validate status transitions

## Classes

### New Classes

- **TicketChatController** (`@RestController`, `/api/tickets/chat`) — Chat endpoints
- **TicketReopenController** (`@RestController`, `/api/tickets/reopen`) — Reopen endpoints
- **TicketChatService** (`@Service`) — Chat business logic
- **TicketReopenService** (`@Service`) — Reopen business logic

### Modified Classes

- **ServiceRequest** — Add validation for standardized statuses
- **TenantRaiseComplaintDetails** — Add validation for standardized statuses

## Dependencies

No new dependencies required. Uses existing:
- Spring Boot Starter Data JPA
- Spring Boot Starter Web
- Spring Security (existing JWT + `@PreAuthorize`)
- Jakarta Validation
25. `db/migration/V2__chat_and_reopen_tables.sql` — Database migration script

### Modified Files

26. `src/main/java/com/tribe/onecolive/service/tenant/TenantComplaintService.java` — Add standardized status validation
27. `src/main/java/com/tribe/onecolive/controller/serviceRequest/ServiceRequestController.java` — Add chat availability endpoint
28. `src/main/java/com/tribe/onecolive/exception/GlobalExceptionHandler.java` — Add handlers for new exceptions

### Configuration Updates

29. `src/main/resources/application.properties` — No changes needed (existing DB config applies)
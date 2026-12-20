package com.tribe.onecolive.controller.chat;

import com.tribe.onecolive.dto.chat.SendMessageRequest;
import com.tribe.onecolive.dto.chat.TicketConversationDTO;
import com.tribe.onecolive.dto.chat.TicketMessageDTO;
import com.tribe.onecolive.model.enums.TicketType;
import com.tribe.onecolive.service.chat.TicketChatService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/chat")
@PreAuthorize("hasAnyRole('TENANT', 'PROPERTY_OWNER', 'APP_ADMIN', 'APP_MANAGER')")
public class TicketChatController {

  private final TicketChatService ticketChatService;

  public TicketChatController(TicketChatService ticketChatService) {
    this.ticketChatService = ticketChatService;
  }

  @GetMapping("/conversation/{ticketId}/{ticketType}")
  public ResponseEntity<TicketConversationDTO> getOrCreateConversation(
      @PathVariable Long ticketId, @PathVariable TicketType ticketType) {
    TicketConversationDTO conversation =
        ticketChatService.getOrCreateConversation(ticketId, ticketType);
    return ResponseEntity.ok(conversation);
  }

  @GetMapping("/conversation/{conversationId}/messages")
  public ResponseEntity<List<TicketMessageDTO>> getMessages(
      @PathVariable Long conversationId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "50") int size) {
    List<TicketMessageDTO> messages = ticketChatService.getMessages(conversationId, page, size);
    return ResponseEntity.ok(messages);
  }

  @PostMapping("/conversation/{conversationId}/messages")
  public ResponseEntity<TicketMessageDTO> sendMessage(
      @PathVariable Long conversationId, @RequestBody SendMessageRequest request) {
    TicketMessageDTO message = ticketChatService.sendMessage(conversationId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(message);
  }

  @GetMapping("/unread-counts")
  public ResponseEntity<Map<String, Long>> getUnreadCounts() {
    Map<String, Long> counts = ticketChatService.getUnreadCounts();
    return ResponseEntity.ok(counts);
  }

  @PostMapping("/conversation/{conversationId}/read")
  public ResponseEntity<Void> markMessagesAsRead(@PathVariable Long conversationId) {
    ticketChatService.markMessagesAsRead(conversationId);
    return ResponseEntity.ok().build();
  }

  @GetMapping("/available/{ticketId}/{ticketType}")
  public ResponseEntity<Map<String, Object>> checkChatAvailability(
      @PathVariable Long ticketId, @PathVariable TicketType ticketType) {
    boolean available = ticketChatService.isChatAvailable(ticketId, ticketType);
    Map<String, Object> response =
        Map.of(
            "ticketId", ticketId,
            "ticketType", ticketType,
            "chatAvailable", available,
            "ticketStatus", available ? "OPEN_OR_IN_PROGRESS" : "OTHER");
    return ResponseEntity.ok(response);
  }
}
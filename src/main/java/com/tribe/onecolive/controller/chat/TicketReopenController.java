package com.tribe.onecolive.controller.chat;

import com.tribe.onecolive.dto.chat.ReopenTicketRequest;
import com.tribe.onecolive.model.enums.TicketType;
import com.tribe.onecolive.model.chat.TicketReopenHistory;
import com.tribe.onecolive.service.chat.TicketReopenService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/reopen")
@PreAuthorize("hasAnyRole('TENANT', 'PROPERTY_OWNER', 'APP_ADMIN', 'APP_MANAGER')")
public class TicketReopenController {

  private final TicketReopenService ticketReopenService;

  public TicketReopenController(TicketReopenService ticketReopenService) {
    this.ticketReopenService = ticketReopenService;
  }

  @PostMapping("/{ticketId}/{ticketType}")
  public ResponseEntity<TicketReopenHistory> reopenTicket(
      @PathVariable Long ticketId,
      @PathVariable TicketType ticketType,
      @RequestBody ReopenTicketRequest request) {
    TicketReopenHistory history = ticketReopenService.reopenTicket(ticketId, ticketType, request);
    return ResponseEntity.ok(history);
  }

  @GetMapping("/history/{ticketId}/{ticketType}")
  public ResponseEntity<List<TicketReopenHistory>> getReopenHistory(
      @PathVariable Long ticketId, @PathVariable TicketType ticketType) {
    List<TicketReopenHistory> history = ticketReopenService.getReopenHistory(ticketId, ticketType);
    return ResponseEntity.ok(history);
  }
}
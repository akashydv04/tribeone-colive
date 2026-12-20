package com.tribe.onecolive.service.chat;

import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.dto.chat.ReopenTicketRequest;
import com.tribe.onecolive.exception.TicketNotFoundException;
import com.tribe.onecolive.exception.UnauthorizedChatAccessException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.chat.TicketConversation;
import com.tribe.onecolive.model.chat.TicketReopenHistory;
import com.tribe.onecolive.model.enums.TicketType;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.chat.TicketConversationRepository;
import com.tribe.onecolive.repository.chat.TicketReopenHistoryRepository;
import com.tribe.onecolive.service.tenant.TenantComplaintService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TicketReopenService {

  private final TicketConversationRepository conversationRepository;
  private final TicketReopenHistoryRepository reopenHistoryRepository;
  private final UserRepository userRepository;
  private final ServiceRequestRepository serviceRequestRepository;
  private final TenantComplaintService tenantComplaintService;

  public TicketReopenService(
      TicketConversationRepository conversationRepository,
      TicketReopenHistoryRepository reopenHistoryRepository,
      UserRepository userRepository,
      ServiceRequestRepository serviceRequestRepository,
      TenantComplaintService tenantComplaintService) {
    this.conversationRepository = conversationRepository;
    this.reopenHistoryRepository = reopenHistoryRepository;
    this.userRepository = userRepository;
    this.serviceRequestRepository = serviceRequestRepository;
    this.tenantComplaintService = tenantComplaintService;
  }

  private Long getCurrentUserId() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email).map(User::getId).orElse(null);
  }

  public TicketReopenHistory reopenTicket(Long ticketId, TicketType ticketType, ReopenTicketRequest request) {
    Long currentUserId = getCurrentUserId();
    validateReopenAccess(ticketId, ticketType, currentUserId);

    String previousStatus;
    switch (ticketType) {
      case SERVICE_REQUEST:
        previousStatus = serviceRequestRepository
            .findById(ticketId)
            .map(sr -> {
              String current = sr.getStatus();
              if (!"RESOLVED".equals(current) && !"CLOSED".equals(current)) {
                throw new IllegalStateException(
                    "Ticket cannot be reopened from status: " + current);
              }
              sr.setStatus("REOPENED");
              serviceRequestRepository.save(sr);
              return current;
            })
            .orElseThrow(() -> new TicketNotFoundException("Service request not found"));
        break;
      case COMPLAINT:
        previousStatus = tenantComplaintService.reopenComplaint(ticketId, currentUserId, request.getReopenReason());
        break;
      default:
        throw new TicketNotFoundException("Invalid ticket type");
    }

    TicketReopenHistory history = new TicketReopenHistory();
    history.setTicketId(ticketId);
    history.setTicketType(ticketType);
    history.setPreviousStatus(previousStatus);
    history.setNewStatus("REOPENED");
    history.setReopenedBy(currentUserId);
    history.setReopenReason(request.getReopenReason());
    history = reopenHistoryRepository.save(history);

    reactivateChat(ticketId, ticketType);

    return history;
  }

  public List<TicketReopenHistory> getReopenHistory(Long ticketId, TicketType ticketType) {
    return reopenHistoryRepository.findReopenHistory(ticketId, ticketType);
  }

  private void validateReopenAccess(Long ticketId, TicketType ticketType, Long userId) {
    switch (ticketType) {
      case SERVICE_REQUEST:
        serviceRequestRepository
            .findById(ticketId)
            .ifPresentOrElse(
                sr -> {
                  if (!sr.getPropertyOwnerId().equals(userId)
                      && sr.getTenant() != null
                      && !sr.getTenant().getUserId().equals(userId)) {
                    throw new UnauthorizedChatAccessException(
                        "You are not authorized to reopen this ticket");
                  }
                },
                () -> {
                  throw new TicketNotFoundException("Service request not found");
                });
        break;
      case COMPLAINT:
        tenantComplaintService.getComplaintDetails(ticketId)
            .ifPresentOrElse(
                cd -> {
                  if (!cd.getPropertyOwnerId().equals(userId) && !cd.getTenantId().equals(userId)) {
                    throw new UnauthorizedChatAccessException(
                        "You are not authorized to reopen this ticket");
                  }
                },
                () -> {
                  throw new TicketNotFoundException("Complaint not found");
                });
        break;
      default:
        throw new TicketNotFoundException("Invalid ticket type");
    }
  }

  private void reactivateChat(Long ticketId, TicketType ticketType) {
    Optional<TicketConversation> conversation =
        conversationRepository.findByTicketIdAndTicketType(ticketId, ticketType);
    conversation.ifPresent(
        c -> {
          c.setIsActive(true);
          conversationRepository.save(c);
        });
  }
}
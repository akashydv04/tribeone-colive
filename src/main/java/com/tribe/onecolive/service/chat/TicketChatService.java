package com.tribe.onecolive.service.chat;

import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.dto.chat.ParticipantDTO;
import com.tribe.onecolive.dto.chat.SendMessageRequest;
import com.tribe.onecolive.dto.chat.TicketConversationDTO;
import com.tribe.onecolive.dto.chat.TicketMessageDTO;
import com.tribe.onecolive.exception.ChatDisabledException;
import com.tribe.onecolive.exception.ChatNotFoundException;
import com.tribe.onecolive.exception.TicketNotFoundException;
import com.tribe.onecolive.exception.UnauthorizedChatAccessException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.chat.TicketConversation;
import com.tribe.onecolive.model.chat.TicketMessage;
import com.tribe.onecolive.model.chat.UnreadMessageCount;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.enums.MessageStatus;
import com.tribe.onecolive.model.enums.MessageType;
import com.tribe.onecolive.model.enums.TicketType;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.chat.MessageReadStatusRepository;
import com.tribe.onecolive.repository.chat.TicketConversationRepository;
import com.tribe.onecolive.repository.chat.TicketMessageRepository;
import com.tribe.onecolive.repository.chat.UnreadMessageCountRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.service.tenant.TenantComplaintService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TicketChatService {

  private final TicketConversationRepository conversationRepository;
  private final TicketMessageRepository messageRepository;
  private final MessageReadStatusRepository readStatusRepository;
  private final UnreadMessageCountRepository unreadMessageCountRepository;
  private final UserRepository userRepository;
  private final ServiceRequestRepository serviceRequestRepository;
  private final TenantComplaintService tenantComplaintService;
  private final TenantRepository tenantDetailsRepository;

  public TicketChatService(
      TicketConversationRepository conversationRepository,
      TicketMessageRepository messageRepository,
      MessageReadStatusRepository readStatusRepository,
      UnreadMessageCountRepository unreadMessageCountRepository,
      UserRepository userRepository,
      ServiceRequestRepository serviceRequestRepository,
      TenantComplaintService tenantComplaintService,
      TenantRepository tenantDetailsRepository) {
    this.conversationRepository = conversationRepository;
    this.messageRepository = messageRepository;
    this.readStatusRepository = readStatusRepository;
    this.unreadMessageCountRepository = unreadMessageCountRepository;
    this.userRepository = userRepository;
    this.serviceRequestRepository = serviceRequestRepository;
    this.tenantComplaintService = tenantComplaintService;
    this.tenantDetailsRepository = tenantDetailsRepository;
  }

  private Long getCurrentUserId() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email).map(User::getId).orElse(null);
  }

  public TicketConversationDTO getOrCreateConversation(Long ticketId, TicketType ticketType) {
    Long currentUserId = getCurrentUserId();
    validateTicketAccess(ticketId, ticketType, currentUserId);

    Optional<TicketConversation> existing =
        conversationRepository.findByTicketIdAndTicketType(ticketId, ticketType);

    TicketConversation conversation;
    if (existing.isPresent()) {
      conversation = existing.get();
      // Sync chat availability with current ticket status — a ticket may have
      // transitioned to RESOLVED/CLOSED since the conversation was created.
      boolean chatAvailable = isChatAvailable(ticketId, ticketType);
      if (!Boolean.TRUE.equals(conversation.getIsActive()) && chatAvailable) {
        conversation.setIsActive(true);
        conversation = conversationRepository.save(conversation);
      } else if (Boolean.TRUE.equals(conversation.getIsActive()) && !chatAvailable) {
        conversation.setIsActive(false);
        conversation = conversationRepository.save(conversation);
      }
    } else {
      conversation = new TicketConversation();
      conversation.setTicketId(ticketId);
      conversation.setTicketType(ticketType);
      conversation.setIsActive(isChatAvailable(ticketId, ticketType));
      conversation = conversationRepository.save(conversation);
      initializeUnreadCounts(ticketId, ticketType);
    }

    return buildConversationDTO(conversation, currentUserId);
  }

  public List<TicketMessageDTO> getMessages(Long conversationId, int page, int size) {
    Long currentUserId = getCurrentUserId();
    TicketConversation conversation =
        conversationRepository
            .findById(conversationId)
            .orElseThrow(() -> new ChatNotFoundException("Conversation not found"));

    validateConversationAccess(conversation, currentUserId);

    Pageable pageable = PageRequest.of(page, size);
    Page<TicketMessage> messagePage =
        messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId, pageable);

    List<TicketMessageDTO> dtos =
        messagePage.getContent().stream().map(this::mapToDTO).collect(Collectors.toList());

    markMessagesAsRead(conversationId);

    return dtos;
  }

  public TicketMessageDTO sendMessage(Long conversationId, SendMessageRequest request) {
    Long currentUserId = getCurrentUserId();
    TicketConversation conversation =
        conversationRepository
            .findById(conversationId)
            .orElseThrow(() -> new ChatNotFoundException("Conversation not found"));

    if (!isChatAvailable(conversation.getTicketId(), conversation.getTicketType())) {
      if (Boolean.TRUE.equals(conversation.getIsActive())) {
        conversation.setIsActive(false);
        conversationRepository.save(conversation);
      }
      System.err.println("Chat disabled for ticket: " + conversation.getTicketId() + " type: " + conversation.getTicketType());
      throw new ChatDisabledException("Chat is disabled for this ticket (Status mismatch)");
    }

    validateConversationAccess(conversation, currentUserId);

    TicketMessage message = new TicketMessage();
    message.setConversationId(conversationId);
    message.setSenderId(currentUserId);
    message.setMessageText(request.getMessageText());
    message.setMessageType(
        request.getMessageType() != null ? request.getMessageType() : MessageType.TEXT);
    message.setStatus(MessageStatus.SENT);
    message = messageRepository.save(message);

    incrementUnreadCount(conversation.getTicketId(), conversation.getTicketType(), currentUserId);

    return mapToDTO(message);
  }

  public Map<String, Long> getUnreadCounts() {
    Long currentUserId = getCurrentUserId();
    List<UnreadMessageCount> counts = unreadMessageCountRepository.findByUserId(currentUserId);
    Map<String, Long> result = new HashMap<>();
    for (UnreadMessageCount count : counts) {
      result.put(count.getTicketId() + ":" + count.getTicketType(), count.getUnreadCount());
    }
    return result;
  }

  public void markMessagesAsRead(Long conversationId) {
    Long currentUserId = getCurrentUserId();
    TicketConversation conversation =
        conversationRepository
            .findById(conversationId)
            .orElseThrow(() -> new ChatNotFoundException("Conversation not found"));

    validateConversationAccess(conversation, currentUserId);

    List<TicketMessage> unreadMessages =
        messageRepository.findUnreadMessagesForUser(
            conversationId, currentUserId, MessageStatus.READ);

    LocalDateTime now = LocalDateTime.now();
    for (TicketMessage message : unreadMessages) {
      message.setStatus(MessageStatus.READ);
      message.setReadAt(now);
      messageRepository.save(message);

      Optional<com.tribe.onecolive.model.chat.MessageReadStatus> existing =
          readStatusRepository.findByMessageIdAndReaderId(message.getId(), currentUserId);
      if (existing.isEmpty()) {
        com.tribe.onecolive.model.chat.MessageReadStatus readStatus =
            new com.tribe.onecolive.model.chat.MessageReadStatus();
        readStatus.setMessageId(message.getId());
        readStatus.setReaderId(currentUserId);
        readStatus.setReadAt(now);
        readStatusRepository.save(readStatus);
      }
    }

    decrementUnreadCount(conversation.getTicketId(), conversation.getTicketType(), currentUserId);
  }

  public boolean isChatAvailable(Long ticketId, TicketType ticketType) {
    switch (ticketType) {
      case SERVICE_REQUEST:
        return serviceRequestRepository
            .findById(ticketId)
            .map(sr -> {
              String status = sr.getStatus();
              boolean available = "OPEN".equalsIgnoreCase(status)
                  || "IN_PROGRESS".equalsIgnoreCase(status)
                  || "PENDING".equalsIgnoreCase(status)
                  || "REOPENED".equalsIgnoreCase(status);
              System.err.println("isChatAvailable SERVICE_REQUEST ticket=" + ticketId + " status=" + status + " available=" + available);
              return available;
            })
            .orElse(false);
      case COMPLAINT:
        return tenantComplaintService.getComplaintStatus(ticketId)
            .map(status -> {
              boolean available = "OPEN".equalsIgnoreCase(status)
                  || "IN_PROGRESS".equalsIgnoreCase(status)
                  || "PENDING".equalsIgnoreCase(status)
                  || "REOPENED".equalsIgnoreCase(status);
              System.err.println("isChatAvailable COMPLAINT ticket=" + ticketId + " status=" + status + " available=" + available);
              return available;
            })
            .orElse(false);
      default:
        return false;
    }
  }

  /**
   * Enable chat for a ticket — sets isActive=true on the ticket's conversation.
   * Called when a ticket is reopened.
   */
  public void enableChatForTicket(Long ticketId, TicketType ticketType) {
    conversationRepository
        .findByTicketIdAndTicketType(ticketId, ticketType)
        .ifPresent(
            c -> {
              c.setIsActive(true);
              conversationRepository.save(c);
            });
  }

  /**
   * Disable chat for a ticket — sets isActive=false on the ticket's conversation.
   * Called when a ticket transitions to RESOLVED/CLOSED.
   */
  public void disableChatForTicket(Long ticketId, TicketType ticketType) {
    conversationRepository
        .findByTicketIdAndTicketType(ticketId, ticketType)
        .ifPresent(
            c -> {
              c.setIsActive(false);
              conversationRepository.save(c);
            });
  }

  private void validateTicketAccess(Long ticketId, TicketType ticketType, Long userId) {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    Long tenantDetailsId =
        tenantDetailsRepository
            .findByEmail(email)
            .map(TenantDetails::getId)
            .orElse(null);

    switch (ticketType) {
      case SERVICE_REQUEST:
        serviceRequestRepository
            .findById(ticketId)
            .ifPresentOrElse(
                sr -> {
                  boolean isOwner = sr.getPropertyOwnerId() != null && sr.getPropertyOwnerId().equals(userId);
                  boolean isTenant = false;
                  if (sr.getTenant() != null) {
                    if (userId != null && userId.equals(sr.getTenant().getUserId())) {
                      isTenant = true;
                    }
                    if (email != null && email.equalsIgnoreCase(sr.getTenant().getEmail())) {
                      isTenant = true;
                    }
                    if (tenantDetailsId != null && tenantDetailsId.equals(sr.getTenant().getId())) {
                      isTenant = true;
                    }
                  }
                  if (!isOwner && !isTenant) {
                    throw new UnauthorizedChatAccessException(
                        "You are not authorized to access this ticket");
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
                  boolean isOwner = cd.getPropertyOwnerId() != null && cd.getPropertyOwnerId().equals(userId);
                  boolean isTenant = false;
                  if (userId != null && userId.equals(cd.getTenantId())) {
                    isTenant = true;
                  }
                  if (tenantDetailsId != null && tenantDetailsId.equals(cd.getTenantId())) {
                    isTenant = true;
                  }
                  if (!isOwner && !isTenant) {
                    throw new UnauthorizedChatAccessException(
                        "You are not authorized to access this ticket");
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

  private void validateConversationAccess(TicketConversation conversation, Long userId) {
    validateTicketAccess(conversation.getTicketId(), conversation.getTicketType(), userId);
  }

  private TicketConversationDTO buildConversationDTO(
      TicketConversation conversation, Long currentUserId) {
    List<ParticipantDTO> participants =
        getParticipants(conversation.getTicketId(), conversation.getTicketType(), currentUserId);

    return new TicketConversationDTO(
        conversation.getId(),
        conversation.getTicketId(),
        conversation.getTicketType(),
        conversation.getIsActive(),
        conversation.getCreatedAt(),
        conversation.getUpdatedAt(),
        participants);
  }

  private List<ParticipantDTO> getParticipants(Long ticketId, TicketType ticketType, Long currentUserId) {
    switch (ticketType) {
      case SERVICE_REQUEST:
        return serviceRequestRepository
            .findById(ticketId)
            .map(
                sr -> List.of(
                    new ParticipantDTO(sr.getTenant().getUserId(), sr.getTenant().getTenantName(), "TENANT"),
                    new ParticipantDTO(sr.getPropertyOwnerId(), "Property Owner", "PROPERTY_OWNER")))
            .orElse(List.of());
      case COMPLAINT:
        return tenantComplaintService.getComplaintDetails(ticketId)
            .map(
                cd -> List.of(
                    new ParticipantDTO(cd.getTenantId(), "Tenant", "TENANT"),
                    new ParticipantDTO(cd.getPropertyOwnerId(), "Property Owner", "PROPERTY_OWNER")))
            .orElse(List.of());
      default:
        return List.of();
    }
  }

  private TicketMessageDTO mapToDTO(TicketMessage message) {
    User sender = userRepository.findById(message.getSenderId()).orElse(null);
    String senderName = sender != null && sender.getName() != null && !sender.getName().isBlank()
        ? sender.getName()
        : "Unknown";
    String senderRole = null;
    if (sender != null) {
      if (sender.getRoles() != null && !sender.getRoles().isEmpty()) {
        senderRole = sender.getRoles().iterator().next().name();
      } else if (sender.getLoggedInRole() != null) {
        senderRole = sender.getLoggedInRole();
      }
    }

    return new TicketMessageDTO(
        message.getId(),
        message.getConversationId(),
        message.getSenderId(),
        senderName,
        senderRole,
        message.getMessageText(),
        message.getMessageType(),
        message.getStatus(),
        message.getCreatedAt(),
        message.getReadAt());
  }

  private void incrementUnreadCount(Long ticketId, TicketType ticketType, Long senderId) {
    List<UnreadMessageCount> counts =
        unreadMessageCountRepository.findByTicketIdAndTicketType(ticketId, ticketType);
    for (UnreadMessageCount count : counts) {
      if (!count.getUserId().equals(senderId)) {
        count.setUnreadCount(count.getUnreadCount() + 1);
        unreadMessageCountRepository.save(count);
      }
    }
  }

  private void decrementUnreadCount(Long ticketId, TicketType ticketType, Long userId) {
    Optional<UnreadMessageCount> count =
        unreadMessageCountRepository.findByTicketIdAndTicketTypeAndUserId(ticketId, ticketType, userId);
    count.ifPresent(
        c -> {
          c.setUnreadCount(0L);
          unreadMessageCountRepository.save(c);
        });
  }

  private void initializeUnreadCounts(Long ticketId, TicketType ticketType) {
    switch (ticketType) {
      case SERVICE_REQUEST:
        serviceRequestRepository
            .findById(ticketId)
            .ifPresent(
                sr -> {
                  List<Long> participantIds =
                      List.of(sr.getTenant().getUserId(), sr.getPropertyOwnerId());
                  for (Long pid : participantIds) {
                    boolean exists =
                        unreadMessageCountRepository
                            .findByTicketIdAndTicketTypeAndUserId(ticketId, ticketType, pid)
                            .isPresent();
                    if (!exists) {
                      UnreadMessageCount count = new UnreadMessageCount();
                      count.setTicketId(ticketId);
                      count.setTicketType(ticketType);
                      count.setUserId(pid);
                      count.setUnreadCount(0L);
                      unreadMessageCountRepository.save(count);
                    }
                  }
                });
        break;
      case COMPLAINT:
        tenantComplaintService.getComplaintDetails(ticketId)
            .ifPresent(
                cd -> {
                  List<Long> participantIds = List.of(cd.getTenantId(), cd.getPropertyOwnerId());
                  for (Long pid : participantIds) {
                    boolean exists =
                        unreadMessageCountRepository
                            .findByTicketIdAndTicketTypeAndUserId(ticketId, ticketType, pid)
                            .isPresent();
                    if (!exists) {
                      UnreadMessageCount count = new UnreadMessageCount();
                      count.setTicketId(ticketId);
                      count.setTicketType(ticketType);
                      count.setUserId(pid);
                      count.setUnreadCount(0L);
                      unreadMessageCountRepository.save(count);
                    }
                  }
                });
        break;
      default:
        break;
      }
    }
  }
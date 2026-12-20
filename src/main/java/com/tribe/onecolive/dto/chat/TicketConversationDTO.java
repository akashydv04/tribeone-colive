package com.tribe.onecolive.dto.chat;

import com.tribe.onecolive.model.enums.TicketType;
import java.time.LocalDateTime;
import java.util.List;

public class TicketConversationDTO {

  private Long conversationId;
  private Long ticketId;
  private TicketType ticketType;
  private Boolean isActive;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private List<ParticipantDTO> participants;

  public TicketConversationDTO() {}

  public TicketConversationDTO(
      Long conversationId,
      Long ticketId,
      TicketType ticketType,
      Boolean isActive,
      LocalDateTime createdAt,
      LocalDateTime updatedAt,
      List<ParticipantDTO> participants) {
    this.conversationId = conversationId;
    this.ticketId = ticketId;
    this.ticketType = ticketType;
    this.isActive = isActive;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
    this.participants = participants;
  }

  public Long getConversationId() {
    return conversationId;
  }

  public void setConversationId(Long conversationId) {
    this.conversationId = conversationId;
  }

  public Long getTicketId() {
    return ticketId;
  }

  public void setTicketId(Long ticketId) {
    this.ticketId = ticketId;
  }

  public TicketType getTicketType() {
    return ticketType;
  }

  public void setTicketType(TicketType ticketType) {
    this.ticketType = ticketType;
  }

  public Boolean getIsActive() {
    return isActive;
  }

  public void setIsActive(Boolean isActive) {
    this.isActive = isActive;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }

  public List<ParticipantDTO> getParticipants() {
    return participants;
  }

  public void setParticipants(List<ParticipantDTO> participants) {
    this.participants = participants;
  }
}
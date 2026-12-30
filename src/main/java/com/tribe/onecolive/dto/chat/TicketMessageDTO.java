package com.tribe.onecolive.dto.chat;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tribe.onecolive.model.enums.MessageStatus;
import com.tribe.onecolive.model.enums.MessageType;
import java.time.LocalDateTime;

public class TicketMessageDTO {

  private Long id;
  private Long conversationId;
  private Long senderId;
  private String senderName;
  private String senderRole;
  private String messageText;
  private MessageType messageType;
  private MessageStatus status;
  private LocalDateTime createdAt;
  private LocalDateTime readAt;

  public TicketMessageDTO() {}

  public TicketMessageDTO(
      Long id,
      Long conversationId,
      Long senderId,
      String senderName,
      String senderRole,
      String messageText,
      MessageType messageType,
      MessageStatus status,
      LocalDateTime createdAt,
      LocalDateTime readAt) {
    this.id = id;
    this.conversationId = conversationId;
    this.senderId = senderId;
    this.senderName = senderName;
    this.senderRole = senderRole;
    this.messageText = messageText;
    this.messageType = messageType;
    this.status = status;
    this.createdAt = createdAt;
    this.readAt = readAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getConversationId() {
    return conversationId;
  }

  public void setConversationId(Long conversationId) {
    this.conversationId = conversationId;
  }

  public Long getSenderId() {
    return senderId;
  }

  public void setSenderId(Long senderId) {
    this.senderId = senderId;
  }

  public String getSenderName() {
    return senderName;
  }

  public void setSenderName(String senderName) {
    this.senderName = senderName;
  }

  public String getSenderRole() {
    return senderRole;
  }

  public void setSenderRole(String senderRole) {
    this.senderRole = senderRole;
  }

  public String getMessageText() {
    return messageText;
  }

  @JsonProperty("content")
  public String getContent() {
    return messageText;
  }

  public void setMessageText(String messageText) {
    this.messageText = messageText;
  }

  public MessageType getMessageType() {
    return messageType;
  }

  public void setMessageType(MessageType messageType) {
    this.messageType = messageType;
  }

  public MessageStatus getStatus() {
    return status;
  }

  public void setStatus(MessageStatus status) {
    this.status = status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getReadAt() {
    return readAt;
  }

  public void setReadAt(LocalDateTime readAt) {
    this.readAt = readAt;
  }
}

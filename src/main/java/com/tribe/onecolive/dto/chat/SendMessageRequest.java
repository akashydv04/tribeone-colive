package com.tribe.onecolive.dto.chat;

import com.tribe.onecolive.model.enums.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SendMessageRequest {

  @NotBlank(message = "Message text is mandatory")
  @Size(max = 4000, message = "Message text must not exceed 4000 characters")
  private String messageText;

  private MessageType messageType = MessageType.TEXT;

  public SendMessageRequest() {}

  public SendMessageRequest(String messageText, MessageType messageType) {
    this.messageText = messageText;
    this.messageType = messageType;
  }

  public String getMessageText() {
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
}
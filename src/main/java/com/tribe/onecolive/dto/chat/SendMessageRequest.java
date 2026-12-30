package com.tribe.onecolive.dto.chat;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tribe.onecolive.model.enums.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SendMessageRequest {

  @NotBlank(message = "Message text is mandatory")
  @Size(max = 4000, message = "Message text must not exceed 4000 characters")
  @JsonProperty("messageText")
  private String messageText;

  private MessageType messageType = MessageType.TEXT;

  public SendMessageRequest() {}

  public SendMessageRequest(String messageText, MessageType messageType) {
    this.messageText = messageText;
    this.messageType = messageType;
  }

  @JsonProperty("content")
  public void setContent(String content) {
    this.messageText = content;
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
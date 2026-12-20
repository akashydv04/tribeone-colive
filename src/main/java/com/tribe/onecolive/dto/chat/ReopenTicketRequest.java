package com.tribe.onecolive.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReopenTicketRequest {

  @NotBlank(message = "Reopen reason is mandatory")
  @Size(max = 1000, message = "Reopen reason must not exceed 1000 characters")
  private String reopenReason;

  public ReopenTicketRequest() {}

  public ReopenTicketRequest(String reopenReason) {
    this.reopenReason = reopenReason;
  }

  public String getReopenReason() {
    return reopenReason;
  }

  public void setReopenReason(String reopenReason) {
    this.reopenReason = reopenReason;
  }
}
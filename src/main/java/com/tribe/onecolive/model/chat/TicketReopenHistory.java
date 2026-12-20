package com.tribe.onecolive.model.chat;

import com.tribe.onecolive.model.enums.TicketType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "ticket_reopen_history",
    indexes = {
      @Index(name = "idx_reopen_ticket_id_type", columnList = "ticketId,ticketType")
    })
public class TicketReopenHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "ticket_id", nullable = false)
  private Long ticketId;

  @Enumerated(EnumType.STRING)
  @Column(name = "ticket_type", nullable = false, length = 30)
  private TicketType ticketType;

  @Column(name = "previous_status", nullable = false, length = 30)
  private String previousStatus;

  @Column(name = "new_status", nullable = false, length = 30)
  private String newStatus;

  @Column(name = "reopen_reason", length = 1000)
  private String reopenReason;

  @Column(name = "reopened_by")
  private Long reopenedBy;

  @Column(name = "reopened_at", nullable = false)
  private LocalDateTime reopenedAt;

  public TicketReopenHistory() {
    this.reopenedAt = LocalDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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

  public String getPreviousStatus() {
    return previousStatus;
  }

  public void setPreviousStatus(String previousStatus) {
    this.previousStatus = previousStatus;
  }

  public String getNewStatus() {
    return newStatus;
  }

  public void setNewStatus(String newStatus) {
    this.newStatus = newStatus;
  }

  public String getReopenReason() {
    return reopenReason;
  }

  public void setReopenReason(String reopenReason) {
    this.reopenReason = reopenReason;
  }

  public Long getReopenedBy() {
    return reopenedBy;
  }

  public void setReopenedBy(Long reopenedBy) {
    this.reopenedBy = reopenedBy;
  }

  public LocalDateTime getReopenedAt() {
    return reopenedAt;
  }

  public void setReopenedAt(LocalDateTime reopenedAt) {
    this.reopenedAt = reopenedAt;
  }
}
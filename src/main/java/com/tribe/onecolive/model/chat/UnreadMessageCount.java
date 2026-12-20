package com.tribe.onecolive.model.chat;

import com.tribe.onecolive.model.enums.TicketType;
import jakarta.persistence.*;

@Entity
@Table(
    name = "unread_message_counts",
    uniqueConstraints = {
      @UniqueConstraint(
          columnNames = {"ticket_id", "ticket_type", "user_id"})
    },
    indexes = {
      @Index(name = "idx_unread_ticket_type", columnList = "ticketId,ticketType"),
      @Index(name = "idx_unread_user_id", columnList = "userId")
    })
public class UnreadMessageCount {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "ticket_id", nullable = false)
  private Long ticketId;

  @Enumerated(EnumType.STRING)
  @Column(name = "ticket_type", nullable = false, length = 30)
  private TicketType ticketType;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(name = "unread_count", nullable = false)
  private Long unreadCount = 0L;

  public UnreadMessageCount() {}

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

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public Long getUnreadCount() {
    return unreadCount;
  }

  public void setUnreadCount(Long unreadCount) {
    this.unreadCount = unreadCount;
  }
}
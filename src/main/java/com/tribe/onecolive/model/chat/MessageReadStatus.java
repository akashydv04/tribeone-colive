package com.tribe.onecolive.model.chat;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "message_read_statuses",
    indexes = {
      @Index(name = "idx_read_status_message_id", columnList = "messageId"),
      @Index(name = "idx_read_status_reader_id", columnList = "readerId")
    })
public class MessageReadStatus {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "message_id", nullable = false)
  private Long messageId;

  @Column(name = "reader_id", nullable = false)
  private Long readerId;

  @Column(name = "read_at", nullable = false)
  private LocalDateTime readAt;

  public MessageReadStatus() {}

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getMessageId() {
    return messageId;
  }

  public void setMessageId(Long messageId) {
    this.messageId = messageId;
  }

  public Long getReaderId() {
    return readerId;
  }

  public void setReaderId(Long readerId) {
    this.readerId = readerId;
  }

  public LocalDateTime getReadAt() {
    return readAt;
  }

  public void setReadAt(LocalDateTime readAt) {
    this.readAt = readAt;
  }
}
package com.tribe.onecolive.repository.chat;

import com.tribe.onecolive.model.chat.TicketMessage;
import com.tribe.onecolive.model.enums.MessageStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {

  List<TicketMessage> findByConversationId(Long conversationId);

  Page<TicketMessage> findByConversationIdOrderByCreatedAtAsc(
      Long conversationId, Pageable pageable);

  List<TicketMessage> findByConversationIdAndStatus(
      Long conversationId, MessageStatus status);

  @Query(
      "SELECT m FROM TicketMessage m WHERE m.conversationId = :conversationId ORDER BY m.createdAt ASC")
  List<TicketMessage> findAllByConversationIdOrderByCreatedAtAsc(Long conversationId);

  @Query(
      "SELECT m FROM TicketMessage m WHERE m.conversationId = :conversationId AND m.senderId != :userId AND m.status != :status")
  List<TicketMessage> findUnreadMessagesForUser(
      Long conversationId, Long userId, MessageStatus status);
}
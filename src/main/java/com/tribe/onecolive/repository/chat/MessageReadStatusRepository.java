package com.tribe.onecolive.repository.chat;

import com.tribe.onecolive.model.chat.MessageReadStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageReadStatusRepository extends JpaRepository<MessageReadStatus, Long> {

  List<MessageReadStatus> findByMessageId(Long messageId);

  Optional<MessageReadStatus> findByMessageIdAndReaderId(Long messageId, Long readerId);

  @Query(
      "SELECT m FROM MessageReadStatus m WHERE m.messageId = :messageId AND m.readerId = :readerId")
  boolean existsByMessageIdAndReaderId(Long messageId, Long readerId);

  @Query(
      "DELETE FROM MessageReadStatus m WHERE m.messageId = :messageId")
  void deleteByMessageId(Long messageId);
}
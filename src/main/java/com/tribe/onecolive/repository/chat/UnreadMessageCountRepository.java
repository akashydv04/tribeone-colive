package com.tribe.onecolive.repository.chat;

import com.tribe.onecolive.model.chat.UnreadMessageCount;
import com.tribe.onecolive.model.enums.TicketType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UnreadMessageCountRepository extends JpaRepository<UnreadMessageCount, Long> {

  List<UnreadMessageCount> findByUserId(Long userId);

  List<UnreadMessageCount> findByTicketIdAndTicketType(Long ticketId, TicketType ticketType);

  Optional<UnreadMessageCount> findByTicketIdAndTicketTypeAndUserId(
      Long ticketId, TicketType ticketType, Long userId);

  @Query(
      "SELECT u FROM UnreadMessageCount u WHERE u.userId = :userId")
  List<UnreadMessageCount> findAllByUserId(Long userId);
}
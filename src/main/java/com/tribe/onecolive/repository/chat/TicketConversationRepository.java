package com.tribe.onecolive.repository.chat;

import com.tribe.onecolive.model.chat.TicketConversation;
import com.tribe.onecolive.model.enums.TicketType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketConversationRepository extends JpaRepository<TicketConversation, Long> {

  Optional<TicketConversation> findByTicketIdAndTicketType(Long ticketId, TicketType ticketType);

  List<TicketConversation> findByTicketIdAndTicketTypeAndIsActiveTrue(Long ticketId, TicketType ticketType);

  @Query(
      "SELECT tc FROM TicketConversation tc WHERE tc.ticketId = :ticketId AND tc.ticketType = :ticketType")
  Optional<TicketConversation> findByTicketIdAndTicketTypeQuery(Long ticketId, TicketType ticketType);
}
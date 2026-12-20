package com.tribe.onecolive.repository.chat;

import com.tribe.onecolive.model.chat.TicketReopenHistory;
import com.tribe.onecolive.model.enums.TicketType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketReopenHistoryRepository extends JpaRepository<TicketReopenHistory, Long> {

  List<TicketReopenHistory> findByTicketIdAndTicketTypeOrderByReopenedAtDesc(
      Long ticketId, TicketType ticketType);

  @Query(
      "SELECT r FROM TicketReopenHistory r WHERE r.ticketId = :ticketId AND r.ticketType = :ticketType ORDER BY r.reopenedAt DESC")
  List<TicketReopenHistory> findReopenHistory(Long ticketId, TicketType ticketType);
}
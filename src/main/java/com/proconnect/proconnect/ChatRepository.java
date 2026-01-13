package com.proconnect.proconnect;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ChatRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findBySenderIdAndRecipientId(Long senderId, Long recipientId);

    @Query("SELECT DISTINCT c.senderId FROM ChatMessage c WHERE c.recipientId = :userId")
    List<Long> findDistinctSenders(@Param("userId") Long userId);

    @Query("SELECT DISTINCT c.recipientId FROM ChatMessage c WHERE c.senderId = :userId")
    List<Long> findDistinctRecipients(@Param("userId") Long userId);
}

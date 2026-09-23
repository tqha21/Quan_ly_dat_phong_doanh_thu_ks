package com.example.hotel.repository;

import com.example.hotel.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByCustomerIdOrderByTimestampAsc(String customerId);

    // Get all distinct customer IDs who have sent or received messages
    @Query("SELECT DISTINCT c.customerId FROM ChatMessage c")
    List<String> findDistinctCustomerIds();
}

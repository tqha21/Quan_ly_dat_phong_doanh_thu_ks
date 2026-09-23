package com.example.hotel.repository;

import com.example.hotel.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface PromotionRepository extends JpaRepository<Promotion, String> {
    Optional<Promotion> findByCode(String code);

    @Query("SELECT p FROM Promotion p WHERE p.code = :code AND p.status = 'ACTIVE' " +
           "AND p.startDate <= :date AND p.endDate >= :date")
    Optional<Promotion> findActivePromotionByCodeAndDate(@Param("code") String code, @Param("date") LocalDate date);
}

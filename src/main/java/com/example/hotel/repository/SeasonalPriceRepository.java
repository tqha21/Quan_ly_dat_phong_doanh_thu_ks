package com.example.hotel.repository;

import com.example.hotel.entity.SeasonalPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeasonalPriceRepository extends JpaRepository<SeasonalPrice, Long> {
}

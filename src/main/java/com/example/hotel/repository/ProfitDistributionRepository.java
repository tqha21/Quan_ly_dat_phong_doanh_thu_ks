package com.example.hotel.repository;

import com.example.hotel.entity.ProfitDistribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfitDistributionRepository extends JpaRepository<ProfitDistribution, Long> {
}

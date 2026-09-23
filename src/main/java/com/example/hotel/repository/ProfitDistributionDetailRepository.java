package com.example.hotel.repository;

import com.example.hotel.entity.ProfitDistributionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfitDistributionDetailRepository extends JpaRepository<ProfitDistributionDetail, Long> {
}

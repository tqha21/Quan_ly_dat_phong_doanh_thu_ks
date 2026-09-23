package com.example.hotel.repository;

import com.example.hotel.entity.InvestmentShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvestmentShareRepository extends JpaRepository<InvestmentShare, Long> {
}

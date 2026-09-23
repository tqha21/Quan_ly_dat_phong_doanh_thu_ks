package com.example.hotel.repository;

import com.example.hotel.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, String> {
    Optional<Booking> findByBookingCode(String bookingCode);
    List<Booking> findByCustomer_IdOrderByCreatedAtDesc(String customerId);
    List<Booking> findByStatusOrderByCreatedAtDesc(String status);
    
    long countByStatus(String status);
    
    List<Booking> findAllByOrderByCreatedAtDesc();

    @Query("SELECT new com.example.hotel.dto.RevenueDataDTO(DATE_FORMAT(b.createdAt, '%Y-%m-%d'), SUM(b.totalAmount)) " +
           "FROM Booking b WHERE b.status IN ('CHECKED_OUT', 'CONFIRMED') " +
           "GROUP BY DATE_FORMAT(b.createdAt, '%Y-%m-%d') ORDER BY DATE_FORMAT(b.createdAt, '%Y-%m-%d') ASC")
    List<com.example.hotel.dto.RevenueDataDTO> getDailyRevenue();

    @Query("SELECT new com.example.hotel.dto.RevenueDataDTO(DATE_FORMAT(b.createdAt, '%Y-%m'), SUM(b.totalAmount)) " +
           "FROM Booking b WHERE b.status IN ('CHECKED_OUT', 'CONFIRMED') " +
           "GROUP BY DATE_FORMAT(b.createdAt, '%Y-%m') ORDER BY DATE_FORMAT(b.createdAt, '%Y-%m') ASC")
    List<com.example.hotel.dto.RevenueDataDTO> getMonthlyRevenue();

    @Query("SELECT new com.example.hotel.dto.RevenueDataDTO(rt.name, SUM(bd.subtotal)) " +
           "FROM BookingDetail bd JOIN bd.booking b JOIN bd.room r JOIN r.roomType rt " +
           "WHERE b.status IN ('CHECKED_OUT', 'CONFIRMED') " +
           "GROUP BY rt.name")
    List<com.example.hotel.dto.RevenueDataDTO> getRevenueByRoomType();
}

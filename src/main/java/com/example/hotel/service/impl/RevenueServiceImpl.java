package com.example.hotel.service.impl;

import com.example.hotel.dto.RevenueDataDTO;
import com.example.hotel.entity.Booking;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.service.RevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RevenueServiceImpl implements RevenueService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    private List<RevenueDataDTO> mapRawToDTO(List<Object[]> rawData) {
        return rawData.stream().map(obj -> {
            String label = obj[0] != null ? obj[0].toString() : "";
            BigDecimal revenue = obj[1] != null ? new BigDecimal(obj[1].toString()) : BigDecimal.ZERO;
            return new RevenueDataDTO(label, revenue);
        }).toList();
    }

    @Override
    public List<RevenueDataDTO> getDailyRevenue() {
        return mapRawToDTO(bookingRepository.getDailyRevenueRaw());
    }

    @Override
    public List<RevenueDataDTO> getMonthlyRevenue() {
        return mapRawToDTO(bookingRepository.getMonthlyRevenueRaw());
    }

    @Override
    public List<RevenueDataDTO> getRevenueByRoomType() {
        return mapRawToDTO(bookingRepository.getRevenueByRoomTypeRaw());
    }

    @Override
    public Map<String, Object> getDashboardKPIs() {
        Map<String, Object> kpis = new HashMap<>();

        List<Booking> allBookings = bookingRepository.findAll();
        
        long totalBookings = allBookings.size();
        
        long activeBookings = bookingRepository.countByStatus("CHECKED_IN") + bookingRepository.countByStatus("CONFIRMED");
        
        BigDecimal totalRevenue = allBookings.stream()
                .filter(b -> "CHECKED_OUT".equals(b.getStatus()) || "CONFIRMED".equals(b.getStatus()))
                .map(Booking::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        long totalRooms = roomRepository.count();
        long occupiedRooms = roomRepository.countByStatus("OCCUPIED");
        
        double occupancyRate = 0;
        if (totalRooms > 0) {
            occupancyRate = (double) occupiedRooms / totalRooms * 100;
        }

        kpis.put("totalRevenue", totalRevenue);
        kpis.put("totalBookings", totalBookings);
        kpis.put("activeBookings", activeBookings);
        kpis.put("occupiedRooms", occupiedRooms);
        kpis.put("occupancyRate", Math.round(occupancyRate * 10.0) / 10.0);

        return kpis;
    }
}

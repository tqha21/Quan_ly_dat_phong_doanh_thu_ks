package com.example.hotel.repository;

import com.example.hotel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RoomRepository extends JpaRepository<Room, String> {
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room> findByRoomType_IdAndStatus(String roomTypeId, String status);
    
    long countByStatus(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") String id);

    /**
     * TRUY VẤN TÌM PHÒNG TRỐNG TRONG KHOẢNG THỜI GIAN
     * Logic: Tìm tất cả các phòng (status = AVAILABLE) 
     * KHÔNG NẰM TRONG danh sách các phòng đã được đặt (booking không bị hủy/check-out)
     * có khoảng thời gian [checkIn, checkOut] giao nhau (overlap) với ngày khách yêu cầu.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.status = 'AVAILABLE' AND r.roomType.capacity >= :minCapacity AND r.id NOT IN (" +
           "SELECT bd.room.id FROM BookingDetail bd JOIN bd.booking b " +
           "WHERE b.status NOT IN ('CANCELLED', 'CHECKED_OUT') " +
           "AND (b.checkInDate < :checkOut AND b.checkOutDate > :checkIn))")
    List<Room> findAvailableRooms(@Param("checkIn") LocalDate checkIn, @Param("checkOut") LocalDate checkOut, @Param("minCapacity") int minCapacity);

    @Query("SELECT r FROM Room r WHERE r.status = 'AVAILABLE' " +
           "AND r.roomType.capacity >= :minCapacity " +
           "AND (:roomType IS NULL OR :roomType = 'all' OR LOWER(r.roomType.name) LIKE LOWER(CONCAT('%', :roomType, '%'))) " +
           "AND (:destination IS NULL OR :destination = '' OR LOWER(r.location) LIKE LOWER(CONCAT('%', :destination, '%'))) " +
           "AND (:minPrice IS NULL OR r.roomType.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR r.roomType.price <= :maxPrice) " +
           "AND (:amenityWifi IS NULL OR :amenityWifi = false OR EXISTS (SELECT 1 FROM r.roomType.amenities a WHERE a.name = 'Free Wi-Fi' OR a.name = 'WiFi miễn phí')) " +
           "AND (:amenityPool IS NULL OR :amenityPool = false OR EXISTS (SELECT 1 FROM r.roomType.amenities a WHERE a.name = 'Swimming Pool' OR a.name = 'Hồ bơi ngoài trời')) " +
           "AND (:amenityParking IS NULL OR :amenityParking = false OR EXISTS (SELECT 1 FROM r.roomType.amenities a WHERE a.name = 'Parking' OR a.name = 'Bãi đỗ xe an toàn')) " +
           "AND (:amenityBreakfast IS NULL OR :amenityBreakfast = false OR EXISTS (SELECT 1 FROM r.roomType.amenities a WHERE a.name = 'Breakfast' OR a.name = 'Bao gồm bữa sáng')) " +
           "AND r.id NOT IN (" +
           "SELECT bd.room.id FROM BookingDetail bd JOIN bd.booking b " +
           "WHERE b.status NOT IN ('CANCELLED', 'CHECKED_OUT') " +
           "AND (b.checkInDate < :checkOut AND b.checkOutDate > :checkIn))")
    Page<Room> searchRoomsWithFilters(@Param("checkIn") LocalDate checkIn, 
                                      @Param("checkOut") LocalDate checkOut, 
                                      @Param("minCapacity") int minCapacity,
                                      @Param("roomType") String roomType,
                                      @Param("destination") String destination,
                                      @Param("minPrice") java.math.BigDecimal minPrice,
                                      @Param("maxPrice") java.math.BigDecimal maxPrice,
                                      @Param("amenityWifi") Boolean amenityWifi,
                                      @Param("amenityPool") Boolean amenityPool,
                                      @Param("amenityParking") Boolean amenityParking,
                                      @Param("amenityBreakfast") Boolean amenityBreakfast,
                                      Pageable pageable);

    /**
     * Truy vấn kiểm tra cụ thể 1 danh sách ID phòng có trống trong khoảng thời gian hay không
     * Trả về danh sách ID các phòng BỊ TRÙNG LỊCH (để ném Exception nếu danh sách này > 0).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bd.room.id FROM BookingDetail bd JOIN bd.booking b " +
           "WHERE bd.room.id IN :roomIds " +
           "AND b.status NOT IN ('CANCELLED', 'CHECKED_OUT') " +
           "AND (b.checkInDate < :checkOut AND b.checkOutDate > :checkIn)")
    List<String> findConflictingRoomIds(@Param("roomIds") List<String> roomIds, 
                                        @Param("checkIn") LocalDate checkIn, 
                                        @Param("checkOut") LocalDate checkOut);
}

package com.example.hotel.service.impl;

import com.example.hotel.dto.BookingDTO;
import com.example.hotel.dto.BookingRequest;
import com.example.hotel.entity.Booking;
import com.example.hotel.entity.BookingDetail;
import com.example.hotel.entity.Room;
import com.example.hotel.entity.User;
import com.example.hotel.entity.HotelService;
import com.example.hotel.entity.BookingServiceDetail;
import com.example.hotel.repository.BookingDetailRepository;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.BookingServiceDetailRepository;
import com.example.hotel.repository.HotelServiceRepository;
import com.example.hotel.repository.PaymentRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.repository.UserRepository;
import com.example.hotel.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import com.example.hotel.exception.RoomAlreadyBookedException;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;
    private final BookingServiceDetailRepository bookingServiceDetailRepository;
    private final HotelServiceRepository hotelServiceRepository;
    private final PaymentRepository paymentRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final RedissonClient redissonClient;
    
    private static final String BOOKING_LOCK_KEY_PREFIX = "booking:lock:room:";

    @Override
    @Transactional
    public BookingDTO createBooking(BookingRequest request, String customerEmail) {
        if (request.getCheckOutDate().isBefore(request.getCheckInDate()) || request.getCheckOutDate().isEqual(request.getCheckInDate())) {
            throw new IllegalArgumentException("Ngày trả phòng phải sau ngày nhận phòng.");
        }

        String lockKey = BOOKING_LOCK_KEY_PREFIX + request.getRoomId();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // Thử lấy lock trong 3 giây, tự động nhả lock sau 10 giây nếu server crash
            boolean isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                // Trả về ngay lập tức nếu hệ thống đang xử lý request của người khác (Fast-fail)
                throw new RoomAlreadyBookedException("Phòng đang có người khác thực hiện giao dịch, vui lòng thử lại sau giây lát.");
            }

            User customer = userRepository.findByEmail(customerEmail)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin khách hàng"));

            // Double check chống race-condition (trùng lịch do đặt cùng lúc)
            List<String> conflicts = roomRepository.findConflictingRoomIds(
                    Collections.singletonList(request.getRoomId()), request.getCheckInDate(), request.getCheckOutDate()
            );
            if (!conflicts.isEmpty()) {
                throw new RoomAlreadyBookedException("Phòng này đã được đặt trong khoảng thời gian bạn chọn. Vui lòng chọn ngày khác hoặc phòng khác.");
            }

            Room room = roomRepository.findByIdForUpdate(request.getRoomId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));

            // Tính tiền = số đêm * giá phòng
            long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
            BigDecimal pricePerNight = room.getRoomType().getPrice();
            BigDecimal roomTotal = pricePerNight.multiply(new BigDecimal(nights));
            
            // Tính tiền dịch vụ
            BigDecimal servicesTotal = BigDecimal.ZERO;
            List<HotelService> selectedServices = null;
            if (request.getServiceIds() != null && !request.getServiceIds().isEmpty()) {
                selectedServices = hotelServiceRepository.findAllById(request.getServiceIds());
                for (HotelService hs : selectedServices) {
                    servicesTotal = servicesTotal.add(hs.getPrice());
                }
            }
            
            BigDecimal totalAmount = roomTotal.add(servicesTotal);

            // --- HTD EXCLUSIVE DISCOUNT & VOUCHER LOGIC ---
            // 51% discount as defined in the UI
            BigDecimal discountPercent = new BigDecimal("0.51");
            BigDecimal discountAmount = totalAmount.multiply(discountPercent);
            
            // Voucher HTDSTARTUP = 50,000 VND
            BigDecimal voucherAmount = new BigDecimal("50000");
            
            // Tính tổng tiền cần thanh toán
            totalAmount = totalAmount.subtract(discountAmount).subtract(voucherAmount);
            if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
                totalAmount = BigDecimal.ZERO;
            }
            
            // Cập nhật tổng giảm giá (để lưu vào DB)
            discountAmount = discountAmount.add(voucherAmount);
            // ----------------------------------------------

            // Lưu thông tin Booking
            Booking booking = new Booking();
            booking.setId("B" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            booking.setCustomer(customer);
            booking.setBookingCode("BK" + System.currentTimeMillis() % 1000000); // Mã hóa đơn đẹp BKxxxxxx
            booking.setCheckInDate(request.getCheckInDate());
            booking.setCheckOutDate(request.getCheckOutDate());
            booking.setTotalAmount(totalAmount);
            booking.setDiscountAmount(discountAmount);
            booking.setStatus("PENDING"); // Đợi lễ tân xác nhận
            booking.setCustomerAddress(request.getAddress());
            booking.setNote(request.getNote());
            booking = bookingRepository.save(booking);

            // Update room status to OCCUPIED since it's now booked
            room.setStatus("OCCUPIED");
            roomRepository.save(room);

            // Lưu thông tin Booking Detail
            BookingDetail detail = new BookingDetail();
            detail.setId("BD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            detail.setBooking(booking);
            detail.setRoom(room);
            detail.setPrice(pricePerNight);
            detail.setQuantity(1);
            detail.setSubtotal(roomTotal);
            bookingDetailRepository.save(detail);

            // Lưu thông tin Booking Service Detail
            if (selectedServices != null) {
                for (HotelService hs : selectedServices) {
                    BookingServiceDetail bsd = new BookingServiceDetail();
                    bsd.setId("BS" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    bsd.setBooking(booking);
                    bsd.setHotelService(hs);
                    bsd.setQuantity(1);
                    bsd.setPrice(hs.getPrice());
                    bsd.setSubtotal(hs.getPrice());
                    bookingServiceDetailRepository.save(bsd);
                }
            }

            // Tạo Payment record
            com.example.hotel.entity.Payment payment = new com.example.hotel.entity.Payment();
            payment.setId("P" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            payment.setBooking(booking);
            payment.setAmount(totalAmount);
            payment.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CASH");
            payment.setPaymentStatus("PENDING");
            paymentRepository.save(payment);

            // Gửi thông báo WebSocket
            try {
                messagingTemplate.convertAndSend("/topic/admin-notifications", 
                    "{\"title\": \"Đơn đặt phòng mới\", \"message\": \"Khách hàng " + customer.getFullName() + " vừa đặt phòng " + room.getRoomNumber() + "\"}");
            } catch (Exception e) {
                log.error("Failed to send websocket message: {}", e.getMessage(), e);
            }

            return mapToDTO(booking);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Tiến trình đặt phòng bị gián đoạn", e);
        } catch (ObjectOptimisticLockingFailureException e) {
            // Xử lý ngoại lệ tranh chấp Optimistic Lock của JPA
            throw new RoomAlreadyBookedException("Rất tiếc! Phòng đã được một khách hàng khác đặt thành công trước đó 1 tích tắc.");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public List<BookingDTO> getMyBookings(String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail).orElseThrow();
        return bookingRepository.findByCustomer_IdOrderByCreatedAtDesc(customer.getId())
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public BookingDTO getBookingById(String bookingId) {
        return bookingRepository.findById(bookingId).map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã đặt phòng"));
    }

    @Override
    @Transactional
    public void cancelBooking(String bookingId, String customerEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã đặt phòng"));
        
        if (!booking.getCustomer().getEmail().equals(customerEmail)) {
            throw new RuntimeException("Bạn không có quyền hủy đơn này");
        }

        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Chỉ có thể hủy phòng ở trạng thái CHỜ XÁC NHẬN");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        if (booking.getBookingDetails() != null && !booking.getBookingDetails().isEmpty()) {
            Room room = booking.getBookingDetails().get(0).getRoom();
            room.setStatus("AVAILABLE");
            roomRepository.save(room);
        }
    }

    @Override
    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateBookingStatus(String bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã đặt phòng"));
                
        // Add valid transitions if needed. For now just update
        if (List.of("PENDING", "CONFIRMED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED").contains(status)) {
            // --- LOYALTY POINTS LOGIC ---
            if ("CHECKED_OUT".equals(status) && !"CHECKED_OUT".equals(booking.getStatus())) {
                User customer = booking.getCustomer();
                int earnedPoints = booking.getTotalAmount().divide(new BigDecimal("100000"), java.math.RoundingMode.DOWN).intValue();
                int currentPoints = customer.getLoyaltyPoints() != null ? customer.getLoyaltyPoints() : 0;
                int newPoints = currentPoints + earnedPoints;
                customer.setLoyaltyPoints(newPoints);
                
                if (newPoints >= 1000) {
                    customer.setTier("PLATINUM");
                } else if (newPoints >= 500) {
                    customer.setTier("GOLD");
                } else if (newPoints >= 100) {
                    customer.setTier("SILVER");
                } else {
                    customer.setTier("BRONZE");
                }
                userRepository.save(customer);
            }
            // ----------------------------
            
            // --- AUTO CANCEL OVERLAPPING PENDING BOOKINGS WHEN CONFIRMED ---
            if ("CONFIRMED".equals(status) && !"CONFIRMED".equals(booking.getStatus())) {
                try {
                    Room thisRoom = booking.getBookingDetails().get(0).getRoom();
                    List<Booking> allBookings = bookingRepository.findAll();
                    for (Booking other : allBookings) {
                        if (other.getId().equals(booking.getId()) || !"PENDING".equals(other.getStatus())) {
                            continue;
                        }
                        if (other.getBookingDetails() != null && !other.getBookingDetails().isEmpty()) {
                            Room otherRoom = other.getBookingDetails().get(0).getRoom();
                            if (thisRoom.getId().equals(otherRoom.getId())) {
                                // Overlap logic: StartA < EndB and EndA > StartB
                                if (booking.getCheckInDate().isBefore(other.getCheckOutDate()) && 
                                    booking.getCheckOutDate().isAfter(other.getCheckInDate())) {
                                    other.setStatus("CANCELLED");
                                    other.setNote((other.getNote() != null ? other.getNote() + " | " : "") + "Hệ thống tự động hủy do trùng lịch với mã " + booking.getBookingCode());
                                    bookingRepository.save(other);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("Error auto-canceling overlapping bookings: {}", e.getMessage(), e);
                }
            }
            // ---------------------------------------------------------------
            
            booking.setStatus(status);
            bookingRepository.save(booking);
            
            // Update room status based on booking status
            if (booking.getBookingDetails() != null && !booking.getBookingDetails().isEmpty()) {
                Room room = booking.getBookingDetails().get(0).getRoom();
                if ("CANCELLED".equals(status)) {
                    room.setStatus("AVAILABLE");
                    roomRepository.save(room);
                } else if ("CHECKED_OUT".equals(status)) {
                    room.setStatus("CLEANING");
                    roomRepository.save(room);
                } else if ("CONFIRMED".equals(status) || "CHECKED_IN".equals(status)) {
                    room.setStatus("OCCUPIED");
                    roomRepository.save(room);
                }
            }
        } else {
            throw new IllegalArgumentException("Trạng thái không hợp lệ: " + status);
        }
    }

    private BookingDTO mapToDTO(Booking booking) {
        BookingDTO dto = new BookingDTO();
        dto.setId(booking.getId());
        dto.setBookingCode(booking.getBookingCode());
        dto.setCustomerName(booking.getCustomer().getFullName());
        dto.setCustomerPhone(booking.getCustomer().getPhone());
        dto.setCheckInDate(booking.getCheckInDate());
        dto.setCheckOutDate(booking.getCheckOutDate());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setDiscountAmount(booking.getDiscountAmount());
        dto.setStatus(booking.getStatus());
        dto.setNote(booking.getNote());
        dto.setCreatedAt(booking.getCreatedAt());

        if (booking.getBookingDetails() != null && !booking.getBookingDetails().isEmpty()) {
            Room r = booking.getBookingDetails().get(0).getRoom();
            dto.setRoomNumber(r.getRoomNumber());
            dto.setRoomTypeName(r.getRoomType().getName());
        }
        return dto;
    }
}

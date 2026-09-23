package com.example.hotel.service.impl;

import com.example.hotel.dto.BookingDTO;
import com.example.hotel.dto.BookingRequest;
import com.example.hotel.entity.Booking;
import com.example.hotel.entity.Room;
import com.example.hotel.entity.RoomType;
import com.example.hotel.entity.User;
import com.example.hotel.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingDetailRepository bookingDetailRepository;
    @Mock
    private BookingServiceDetailRepository bookingServiceDetailRepository;
    @Mock
    private HotelServiceRepository hotelServiceRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User mockUser;
    private Room mockRoom;
    private RoomType mockRoomType;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId("U1");
        mockUser.setEmail("test@gmail.com");
        mockUser.setFullName("Test User");
        mockUser.setTier("GOLD"); // 10% discount

        mockRoomType = new RoomType();
        mockRoomType.setPrice(new BigDecimal("1000000")); // 1 million/night

        mockRoom = new Room();
        mockRoom.setId("R1");
        mockRoom.setRoomNumber("101");
        mockRoom.setRoomType(mockRoomType);
    }

    @Test
    void createBooking_Success_WithDiscount() {
        // Arrange
        BookingRequest request = new BookingRequest();
        request.setRoomId("R1");
        request.setCheckInDate(LocalDate.now().plusDays(1));
        request.setCheckOutDate(LocalDate.now().plusDays(3)); // 2 nights => 2 mil
        request.setServiceIds(Collections.emptyList());

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(mockUser));
        when(roomRepository.findByIdForUpdate("R1")).thenReturn(Optional.of(mockRoom));
        when(roomRepository.findConflictingRoomIds(any(), any(), any())).thenReturn(Collections.emptyList());
        
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId("B123");
            return b;
        });

        // Act
        BookingDTO result = bookingService.createBooking(request, "test@gmail.com");

        // Assert
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        // 2 nights * 1 mil = 2 mil. Gold tier = 10% off (200k). Total = 1.8 mil.
        assertEquals(new BigDecimal("1800000.00"), result.getTotalAmount().setScale(2));
        assertEquals(new BigDecimal("200000.00"), result.getDiscountAmount().setScale(2));
    }
}

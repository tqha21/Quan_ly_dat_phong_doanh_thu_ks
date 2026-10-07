package com.example.hotel.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;

@Data
public class RoomSearchRequest {
    @FutureOrPresent(message = "Ngày check-in không được ở quá khứ")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkIn;

    @Future(message = "Ngày check-out phải ở tương lai")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOut;

    private String destination;

    @Min(value = 1, message = "Số lượng người lớn tối thiểu là 1")
    private Integer adults = 2;
    @Min(value = 0, message = "Số lượng trẻ em không hợp lệ")
    private Integer children = 0;
    @Min(value = 1, message = "Số lượng phòng tối thiểu là 1")
    private Integer roomCount = 1;

    private java.math.BigDecimal minPrice;
    private java.math.BigDecimal maxPrice;
    private String roomType;
    private String promoCode;

    // Filter by Amenities
    private Boolean amenityWifi;
    private Boolean amenityPool;
    private Boolean amenityParking;
    private Boolean amenityBreakfast;
}

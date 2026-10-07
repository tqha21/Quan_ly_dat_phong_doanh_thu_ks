package com.example.hotel.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import java.time.LocalDate;

@Data
public class BookingRequest {
    @NotBlank(message = "Thiếu thông tin phòng")
    private String roomId;

    @NotNull(message = "Thiếu ngày nhận phòng")
    @FutureOrPresent(message = "Ngày nhận phòng không được ở quá khứ")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkInDate;

    @NotNull(message = "Thiếu ngày trả phòng")
    @Future(message = "Ngày trả phòng phải ở tương lai")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;

    private Integer roomsCount;
    private Integer adults;
    private Integer children;

    private String note;
    
    private java.util.List<String> serviceIds;
    
    @NotBlank(message = "Thiếu phương thức thanh toán")
    private String paymentMethod;
    
    @NotBlank(message = "Vui lòng nhập địa chỉ")
    private String address;
}

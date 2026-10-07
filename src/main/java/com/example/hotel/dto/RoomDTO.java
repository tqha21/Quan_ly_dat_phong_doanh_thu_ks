package com.example.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class RoomDTO {
    private String id;

    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    @NotNull(message = "Tầng không được để trống")
    private Integer floor;

    @NotBlank(message = "Vui lòng chọn loại phòng")
    private String roomTypeId;
    
    private String roomTypeName; // Chỉ để hiển thị trên UI
    
    private java.math.BigDecimal price;
    private Integer capacity;

    private String description;
    
    private String location;
    
    private String status = "AVAILABLE"; // AVAILABLE, OCCUPIED, MAINTENANCE, INACTIVE
    
    private java.math.BigDecimal area;
    private java.util.List<String> imageUrls;
    private java.util.List<AmenityDTO> amenities;
    private java.util.List<MultipartFile> imageFiles;

    // Các trường phục vụ hiển thị khuyến mãi
    private java.math.BigDecimal originalPrice;
    private java.math.BigDecimal discountAmount;
    private String promoMessage;
}

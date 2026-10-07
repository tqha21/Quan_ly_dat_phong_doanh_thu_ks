package com.example.hotel.service.impl;

import com.example.hotel.dto.RoomDTO;
import com.example.hotel.entity.Room;
import com.example.hotel.entity.RoomType;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.repository.RoomTypeRepository;
import com.example.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.hotel.dto.RoomSearchRequest;
import com.example.hotel.entity.Promotion;
import com.example.hotel.repository.PromotionRepository;
import com.example.hotel.entity.RoomImage;
import com.example.hotel.repository.RoomImageRepository;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final PromotionRepository promotionRepository;
    private final RoomImageRepository roomImageRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RoomDTO> getAllRooms() {
        return roomRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDTO getRoomById(String id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));
        return mapToDTO(room);
    }

    @Override
    @Transactional
    public void saveRoom(RoomDTO dto) {
        // Validation: Kiểm tra trùng số phòng
        roomRepository.findByRoomNumber(dto.getRoomNumber()).ifPresent(existing -> {
            if (dto.getId() == null || !existing.getId().equals(dto.getId())) {
                throw new IllegalArgumentException("Số phòng đã tồn tại trong hệ thống!");
            }
        });

        RoomType type = roomTypeRepository.findById(dto.getRoomTypeId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy loại phòng"));

        Room entity;
        if (dto.getId() == null || dto.getId().isEmpty()) {
            entity = new Room();
            entity.setId("R" + UUID.randomUUID().toString().substring(0, 7).toUpperCase());
        } else {
            entity = roomRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));
        }

        entity.setRoomNumber(dto.getRoomNumber());
        entity.setFloor(dto.getFloor());
        entity.setRoomType(type);
        entity.setDescription(dto.getDescription());
        entity.setLocation(dto.getLocation());
        entity.setStatus(dto.getStatus());

        roomRepository.save(entity);

        // Xử lý upload ảnh
        if (dto.getImageFiles() != null && !dto.getImageFiles().isEmpty()) {
            String uploadDir = "src/main/resources/static/images/rooms/";
            Path uploadPath = Paths.get(uploadDir);
            
            try {
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                
                boolean isFirst = roomImageRepository.count() == 0 || entity.getImages() == null || entity.getImages().isEmpty();

                for (MultipartFile file : dto.getImageFiles()) {
                    if (!file.isEmpty()) {
                        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                        Path filePath = uploadPath.resolve(fileName);
                        Files.copy(file.getInputStream(), filePath);
                        
                        RoomImage roomImage = new RoomImage();
                        roomImage.setId("IMG" + UUID.randomUUID().toString().substring(0, 7).toUpperCase());
                        roomImage.setRoom(entity);
                        roomImage.setImageUrl("/images/rooms/" + fileName);
                        roomImage.setIsPrimary(isFirst);
                        
                        roomImageRepository.save(roomImage);
                        isFirst = false;
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Lỗi khi lưu file ảnh: " + e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public void deleteRoom(String id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));
        
        if ("OCCUPIED".equals(room.getStatus())) {
            throw new IllegalArgumentException("Không thể xóa phòng đang có khách!");
        }
        
        room.setStatus("INACTIVE"); // Soft delete
        roomRepository.save(room);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDTO> searchAvailableRooms(java.time.LocalDate checkIn, java.time.LocalDate checkOut, int minCapacity) {
        if (checkIn == null || checkOut == null) return java.util.Collections.emptyList();
        if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
            throw new IllegalArgumentException("Ngày trả phòng phải lớn hơn ngày nhận phòng");
        }
        return roomRepository.findAvailableRooms(checkIn, checkOut, minCapacity)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoomDTO> searchAvailableRoomsWithFilters(RoomSearchRequest request, Pageable pageable) {
        if (request.getCheckIn() == null || request.getCheckOut() == null) {
            return Page.empty();
        }
        if (request.getCheckOut().isBefore(request.getCheckIn()) || request.getCheckOut().isEqual(request.getCheckIn())) {
            throw new IllegalArgumentException("Ngày trả phòng phải lớn hơn ngày nhận phòng");
        }

        int totalGuests = (request.getAdults() != null ? request.getAdults() : 2) + 
                          (request.getChildren() != null ? request.getChildren() : 0);
        int roomsNeeded = (request.getRoomCount() != null && request.getRoomCount() > 0) ? request.getRoomCount() : 1;
        int minCapacity = (int) Math.ceil((double) totalGuests / roomsNeeded);

        Page<Room> roomPage = roomRepository.searchRoomsWithFilters(
            request.getCheckIn(),
            request.getCheckOut(),
            minCapacity,
            request.getRoomType(),
            request.getDestination(),
            request.getMinPrice(),
            request.getMaxPrice(),
            request.getAmenityWifi(),
            request.getAmenityPool(),
            request.getAmenityParking(),
            request.getAmenityBreakfast(),
            pageable
        );

        Promotion activePromotion = null;
        if (request.getPromoCode() != null && !request.getPromoCode().trim().isEmpty()) {
            // Dùng ngày checkIn để xem promo có hiệu lực không
            activePromotion = promotionRepository.findActivePromotionByCodeAndDate(request.getPromoCode().trim(), request.getCheckIn())
                    .orElse(null);
        }

        final Promotion promo = activePromotion; // effectively final
        return roomPage.map(room -> {
            RoomDTO dto = mapToDTO(room);
            if (promo != null) {
                java.math.BigDecimal originalPrice = dto.getPrice();
                java.math.BigDecimal discount = java.math.BigDecimal.ZERO;
                
                if (promo.getDiscountPercentage() != null && promo.getDiscountPercentage().compareTo(java.math.BigDecimal.ZERO) > 0) {
                    discount = originalPrice.multiply(promo.getDiscountPercentage()).divide(new java.math.BigDecimal("100"));
                } else if (promo.getDiscountAmount() != null && promo.getDiscountAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                    discount = promo.getDiscountAmount();
                }

                if (discount.compareTo(originalPrice) > 0) {
                    discount = originalPrice; // Không giảm quá giá gốc
                }

                if (discount.compareTo(java.math.BigDecimal.ZERO) > 0) {
                    dto.setOriginalPrice(originalPrice);
                    dto.setDiscountAmount(discount);
                    dto.setPrice(originalPrice.subtract(discount));
                    dto.setPromoMessage("🔥 Khuyến mãi: " + promo.getDescription());
                }
            }
            return dto;
        });
    }

    private RoomDTO mapToDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getId());
        dto.setRoomNumber(room.getRoomNumber());
        dto.setFloor(room.getFloor());
        dto.setRoomTypeId(room.getRoomType().getId());
        dto.setRoomTypeName(room.getRoomType().getName());
        dto.setPrice(room.getRoomType().getPrice());
        dto.setCapacity(room.getRoomType().getCapacity());
        dto.setDescription(room.getDescription());
        dto.setStatus(room.getStatus());
        dto.setArea(room.getRoomType().getArea());
        dto.setLocation(room.getLocation());
        
        if (room.getImages() != null && !room.getImages().isEmpty()) {
            dto.setImageUrls(room.getImages().stream().map(img -> img.getImageUrl()).collect(Collectors.toList()));
        }
        
        if (room.getRoomType().getAmenities() != null && !room.getRoomType().getAmenities().isEmpty()) {
            dto.setAmenities(room.getRoomType().getAmenities().stream()
                .map(a -> new com.example.hotel.dto.AmenityDTO(a.getId(), a.getName(), a.getIcon()))
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
}

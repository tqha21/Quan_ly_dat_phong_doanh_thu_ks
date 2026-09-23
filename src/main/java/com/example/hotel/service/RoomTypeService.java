package com.example.hotel.service;

import com.example.hotel.dto.RoomTypeDTO;
import java.util.List;

public interface RoomTypeService {
    List<RoomTypeDTO> getAllRoomTypes();
    org.springframework.data.domain.Page<RoomTypeDTO> getRoomTypesPaginated(String search, org.springframework.data.domain.Pageable pageable);
    RoomTypeDTO getRoomTypeById(String id);
    void saveRoomType(RoomTypeDTO roomTypeDTO);
    void deleteRoomType(String id);
}

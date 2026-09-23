package com.example.hotel.controller.admin;

import com.example.hotel.dto.RoomTypeDTO;
import com.example.hotel.service.RoomTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/admin/room-types")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RoomTypeController {

    private final RoomTypeService roomTypeService;

    @GetMapping
    public String listRoomTypes(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        org.springframework.data.domain.Page<RoomTypeDTO> roomTypesPage = roomTypeService.getRoomTypesPaginated(search, pageable);
        model.addAttribute("roomTypes", roomTypesPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roomTypesPage.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("totalElements", roomTypesPage.getTotalElements());
        return "admin/room-types/index";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("roomTypeDTO", new RoomTypeDTO());
        return "admin/room-types/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        model.addAttribute("roomTypeDTO", roomTypeService.getRoomTypeById(id));
        return "admin/room-types/form";
    }

    @PostMapping("/save")
    public String saveRoomType(@Valid @ModelAttribute("roomTypeDTO") RoomTypeDTO roomTypeDTO,
                               BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "admin/room-types/form";
        }
        roomTypeService.saveRoomType(roomTypeDTO);
        return "redirect:/admin/room-types?success";
    }

    @PostMapping("/delete/{id}")
    public String deleteRoomType(@PathVariable String id) {
        roomTypeService.deleteRoomType(id);
        return "redirect:/admin/room-types?deleted";
    }
}

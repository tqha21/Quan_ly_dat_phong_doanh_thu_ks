package com.example.hotel.controller;

import com.example.hotel.dto.RoomDTO;
import com.example.hotel.dto.RoomSearchRequest;
import com.example.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PublicController {

    private final RoomService roomService;
    private final com.example.hotel.repository.ReviewRepository reviewRepository;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        RoomSearchRequest request = new RoomSearchRequest();
        request.setCheckIn(LocalDate.now());
        request.setCheckOut(LocalDate.now().plusDays(1)); // Mặc định 1 đêm
        model.addAttribute("searchRequest", request);
        
        // Fetch some rooms for the homepage
        List<com.example.hotel.dto.RoomDTO> allRooms = roomService.getAllRooms();
        List<com.example.hotel.dto.RoomDTO> featuredRooms = allRooms.size() > 3 ? allRooms.subList(0, 3) : allRooms;
        model.addAttribute("featuredRooms", featuredRooms);
        
        return "customer/home";
    }

    @GetMapping("/rooms")
    public String searchRooms(@ModelAttribute("searchRequest") RoomSearchRequest request, 
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "10") int size,
                              Model model) {
        try {
            if (request.getCheckIn() == null) request.setCheckIn(LocalDate.now());
            if (request.getCheckOut() == null) request.setCheckOut(LocalDate.now().plusDays(1));
            
            Pageable pageable = PageRequest.of(page, size);
            Page<RoomDTO> roomPage = roomService.searchAvailableRoomsWithFilters(request, pageable);
            
            long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
            if (nights < 1) nights = 1;
            int roomsNeeded = (request.getRoomCount() != null && request.getRoomCount() > 0) ? request.getRoomCount() : 1;
            
            model.addAttribute("nights", nights);
            model.addAttribute("roomsNeeded", roomsNeeded);
            model.addAttribute("roomPage", roomPage);
            model.addAttribute("rooms", roomPage.getContent());
            model.addAttribute("searchRequest", request);
            return "customer/rooms";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "customer/home";
        }
    }

    @GetMapping("/rooms/{id}")
    public String roomDetail(@org.springframework.web.bind.annotation.PathVariable("id") String roomId, Model model) {
        RoomDTO room = roomService.getRoomById(roomId);
        model.addAttribute("room", room);
        
        List<com.example.hotel.entity.Review> reviews = reviewRepository.findByRoom_IdAndStatus(roomId, "APPROVED");
        model.addAttribute("reviews", reviews);
        
        return "customer/room-detail";
    }

    @org.springframework.web.bind.annotation.RequestMapping("/403")
    public String accessDenied() {
        return "403";
    }

    @GetMapping("/offers")
    public String offers() {
        return "customer/offers";
    }

    @GetMapping("/experience")
    public String experience() {
        return "customer/experience";
    }

    @GetMapping("/about")
    public String about() {
        return "customer/about";
    }

    @GetMapping("/debug/users")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.List<com.example.hotel.entity.User> debugUsers(com.example.hotel.repository.UserRepository userRepo) {
        return userRepo.findAll();
    }

    @GetMapping("/book-offer")
    public String bookOffer(@RequestParam("roomType") String roomType,
                            @RequestParam("checkIn") String checkIn,
                            @RequestParam("checkOut") String checkOut,
                            @RequestParam(value = "adults", defaultValue = "2") Integer adults,
                            @RequestParam(value = "children", defaultValue = "0") Integer children,
                            @RequestParam(value = "roomCount", defaultValue = "1") Integer roomCount,
                            RedirectAttributes redirectAttributes) {
        RoomSearchRequest req = new RoomSearchRequest();
        req.setRoomType(roomType);
        req.setCheckIn(LocalDate.parse(checkIn));
        req.setCheckOut(LocalDate.parse(checkOut));
        req.setAdults(adults);
        req.setChildren(children);
        req.setRoomCount(roomCount);
        
        Page<RoomDTO> rooms = roomService.searchAvailableRoomsWithFilters(req, PageRequest.of(0, 1));
        if (rooms != null && !rooms.isEmpty()) {
            RoomDTO room = rooms.getContent().get(0);
            return "redirect:/customer/bookings/create?roomId=" + room.getId() + 
                   "&checkIn=" + checkIn + "&checkOut=" + checkOut +
                   "&adults=" + adults + "&children=" + children + "&roomsCount=" + roomCount;
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy phòng trống phù hợp với ưu đãi này trong thời gian đã chọn.");
            return "redirect:/offers";
        }
    }
}

package com.example.hotel.controller.customer;

import com.example.hotel.dto.BookingRequest;
import com.example.hotel.dto.RoomDTO;
import com.example.hotel.service.BookingService;
import com.example.hotel.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

import com.example.hotel.repository.HotelServiceRepository;

@Controller
@RequestMapping("/customer/bookings")
@RequiredArgsConstructor
public class CustomerBookingController {

    private final BookingService bookingService;
    private final RoomService roomService;
    private final HotelServiceRepository hotelServiceRepository;
    private final com.example.hotel.service.PaymentService paymentService;

    @GetMapping("/create")
    public String showBookingForm(@RequestParam String roomId,
                                  @RequestParam String checkIn,
                                  @RequestParam String checkOut,
                                  @RequestParam(required = false, defaultValue = "1") Integer roomsCount,
                                  @RequestParam(required = false, defaultValue = "2") Integer adults,
                                  @RequestParam(required = false, defaultValue = "0") Integer children,
                                  Model model) {
        RoomDTO room = roomService.getRoomById(roomId);
        
        BookingRequest request = new BookingRequest();
        request.setRoomId(roomId);
        request.setCheckInDate(java.time.LocalDate.parse(checkIn));
        request.setCheckOutDate(java.time.LocalDate.parse(checkOut));
        request.setRoomsCount(roomsCount);
        request.setAdults(adults);
        request.setChildren(children);
        request.setAddress("Vietnam"); // Set default address to pass validation

        model.addAttribute("room", room);
        model.addAttribute("bookingRequest", request);
        model.addAttribute("services", hotelServiceRepository.findByStatus("ACTIVE"));
        return "customer/booking-form";
    }

    @PostMapping("/create")
    public String submitBooking(@Valid @ModelAttribute("bookingRequest") BookingRequest request,
                                BindingResult bindingResult,
                                Principal principal,
                                jakarta.servlet.http.HttpServletRequest httpRequest,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("room", roomService.getRoomById(request.getRoomId()));
            return "customer/booking-form";
        }

        try {
            com.example.hotel.dto.BookingDTO bookingDTO = bookingService.createBooking(request, principal.getName());
            
            if ("VNPAY".equals(request.getPaymentMethod()) || "MOMO".equals(request.getPaymentMethod()) || "STRIPE".equals(request.getPaymentMethod())) {
                return "redirect:/api/v1/payment/mock-sandbox?bookingId=" + bookingDTO.getId() + "&method=" + request.getPaymentMethod();
            } else {
                // CASH or others
                return "redirect:/api/v1/payment/cash-return?bookingId=" + bookingDTO.getId();
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("room", roomService.getRoomById(request.getRoomId()));
            return "customer/booking-form";
        }
    }

    @GetMapping("/history")
    public String bookingHistory(Principal principal, Model model) {
        model.addAttribute("bookings", bookingService.getMyBookings(principal.getName()));
        return "customer/booking-history";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable String id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelBooking(id, principal.getName());
            return "redirect:/customer/bookings/history?cancelled";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/bookings/history";
        }
    }
}

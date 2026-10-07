package com.example.hotel.controller;

import com.example.hotel.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final com.example.hotel.repository.BookingRepository bookingRepository;

    @GetMapping("/vnpay-return")
    public String vnpayReturn(HttpServletRequest request, Model model) {
        boolean isSuccess = paymentService.processVNPayReturn(request);
        String vnp_TxnRef = request.getParameter("vnp_TxnRef");
        String bookingId = vnp_TxnRef != null ? vnp_TxnRef.split("_")[0] : null;

        if (bookingId != null) {
            bookingRepository.findById(bookingId).ifPresent(booking -> model.addAttribute("booking", booking));
        }

        if (isSuccess) {
            model.addAttribute("message", "Thanh toán thành công! Cảm ơn bạn đã sử dụng dịch vụ.");
            model.addAttribute("status", "success");
        } else {
            model.addAttribute("message", "Thanh toán thất bại hoặc giao dịch bị hủy.");
            model.addAttribute("status", "error");
        }
        return "customer/payment-result";
    }

    @GetMapping("/cash-return")
    public String cashReturn(@org.springframework.web.bind.annotation.RequestParam("bookingId") String bookingId, Model model) {
        try {
            paymentService.processCashReturn(bookingId);
            bookingRepository.findById(bookingId).ifPresent(booking -> model.addAttribute("booking", booking));

            model.addAttribute("message", "Đặt phòng thành công! Thanh toán sẽ được thực hiện tại khách sạn.");
            model.addAttribute("status", "success");
        } catch (Exception e) {
            model.addAttribute("message", "Lỗi: " + e.getMessage());
            model.addAttribute("status", "error");
        }
        return "customer/payment-result";
    }

    @GetMapping("/mock-sandbox")
    public String mockSandbox(@org.springframework.web.bind.annotation.RequestParam("bookingId") String bookingId,
                              @org.springframework.web.bind.annotation.RequestParam("method") String method,
                              Model model) {
        model.addAttribute("bookingId", bookingId);
        model.addAttribute("method", method);
        bookingRepository.findById(bookingId).ifPresent(booking -> model.addAttribute("booking", booking));
        return "customer/mock-sandbox";
    }

    @GetMapping("/mock-return")
    public String mockReturn(@org.springframework.web.bind.annotation.RequestParam("bookingId") String bookingId,
                             @org.springframework.web.bind.annotation.RequestParam("status") String status,
                             Model model) {
        if ("success".equals(status)) {
            try {
                // Tái sử dụng logic processCashReturn để xác nhận đơn hàng, gửi email và chuyển trạng thái CONFIRMED
                paymentService.processCashReturn(bookingId);
                
                // Đồng thời cập nhật payment status thành PAID
                bookingRepository.findById(bookingId).ifPresent(booking -> {
                    if (booking.getPayments() != null && !booking.getPayments().isEmpty()) {
                        com.example.hotel.entity.Payment payment = booking.getPayments().get(0);
                        payment.setPaymentStatus("PAID");
                        payment.setPaidAt(java.time.LocalDateTime.now());
                        bookingRepository.save(booking);
                    }
                    model.addAttribute("booking", booking);
                });
                
                model.addAttribute("message", "Thanh toán thành công qua Sandbox! Đơn hàng đã được xác nhận.");
                model.addAttribute("status", "success");
            } catch (Exception e) {
                model.addAttribute("message", "Lỗi: " + e.getMessage());
                model.addAttribute("status", "error");
            }
        } else {
            bookingRepository.findById(bookingId).ifPresent(booking -> model.addAttribute("booking", booking));
            model.addAttribute("message", "Thanh toán thất bại hoặc người dùng hủy giao dịch trong Sandbox.");
            model.addAttribute("status", "error");
        }
        return "customer/payment-result";
    }
}

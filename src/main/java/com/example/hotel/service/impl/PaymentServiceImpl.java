package com.example.hotel.service.impl;

import com.example.hotel.config.VNPayConfig;
import com.example.hotel.entity.Booking;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.service.PaymentService;
import com.example.hotel.util.VNPayUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final VNPayConfig vnPayConfig;
    private final BookingRepository bookingRepository;
    private final com.example.hotel.service.EmailService emailService;

    @Override
    public String createVNPayPaymentUrl(String bookingId, long amount, HttpServletRequest request) {
        long amountInVNPayFormat = amount * 100L;
        Map<String, String> vnpParamsMap = vnPayConfig.getVNPayConfig(bookingId);
        vnpParamsMap.put("vnp_Amount", String.valueOf(amountInVNPayFormat));
        vnpParamsMap.put("vnp_IpAddr", VNPayUtil.getIpAddress(request));

        String queryUrl = VNPayUtil.getPaymentURL(vnpParamsMap, true);
        String hashData = VNPayUtil.getPaymentURL(vnpParamsMap, false);
        String vnpSecureHash = VNPayUtil.hmacSHA512(vnPayConfig.getSecretKey(), hashData);
        
        queryUrl += "&vnp_SecureHash=" + vnpSecureHash;
        return vnPayConfig.getVnp_PayUrl() + "?" + queryUrl;
    }

    @Override
    @Transactional
    public boolean processVNPayReturn(HttpServletRequest request) {
        Map<String, String> fields = new HashMap<>();
        for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();) {
            String fieldName = params.nextElement();
            String fieldValue = request.getParameter(fieldName);
            if (fieldValue != null && fieldValue.length() > 0) {
                fields.put(fieldName, fieldValue);
            }
        }

        String vnp_SecureHash = request.getParameter("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");
        fields.remove("vnp_SecureHash");

        // Check checksum
        String signValue = VNPayUtil.hmacSHA512(vnPayConfig.getSecretKey(), VNPayUtil.getPaymentURL(fields, false));
        if (signValue.equals(vnp_SecureHash)) {
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String bookingId = vnp_TxnRef.split("_")[0]; // Remove random suffix

            if ("00".equals(vnp_ResponseCode)) {
                // Payment success
                Booking booking = bookingRepository.findById(bookingId).orElse(null);
                if (booking != null && !"CONFIRMED".equals(booking.getStatus())) {
                    booking.setStatus("CONFIRMED"); // OR PAID if you have PAID status
                    bookingRepository.save(booking);

                    // Update Payment record
                    if (booking.getPayments() != null && !booking.getPayments().isEmpty()) {
                        com.example.hotel.entity.Payment payment = booking.getPayments().get(0);
                        payment.setPaymentStatus("PAID");
                        payment.setPaidAt(java.time.LocalDateTime.now());
                        payment.setTransactionCode(vnp_TxnRef);
                        // Can't easily autowire PaymentRepository here if not added, wait, I can just rely on Cascade if mapped correctly?
                        // Booking has: @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true) private List<Payment> payments;
                        // So saving booking will save payment!
                    }
                    bookingRepository.save(booking);
                    
                    // Gửi email xác nhận
                    try {
                        com.example.hotel.dto.BookingDTO dto = new com.example.hotel.dto.BookingDTO();
                        dto.setId(booking.getId());
                        dto.setCheckInDate(booking.getCheckInDate());
                        dto.setCheckOutDate(booking.getCheckOutDate());
                        dto.setTotalAmount(booking.getTotalAmount());
                        if (booking.getBookingDetails() != null && !booking.getBookingDetails().isEmpty()) {
                            com.example.hotel.entity.Room r = booking.getBookingDetails().get(0).getRoom();
                            dto.setRoomNumber(r.getRoomNumber());
                            dto.setRoomTypeName(r.getRoomType().getName());
                        }
                        emailService.sendBookingConfirmation(booking.getCustomer().getEmail(), dto);
                    } catch (Exception e) {
                        System.err.println("Failed to send email: " + e.getMessage());
                    }
                    
                    return true;
                } else if (booking != null && "CONFIRMED".equals(booking.getStatus())) {
                    return true; // Already processed by IPN
                }
            }
        }
        return false;
    }

    @Override
    @Transactional
    public void processCashReturn(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!"CONFIRMED".equals(booking.getStatus())) {
            booking.setStatus("CONFIRMED");
            bookingRepository.save(booking);

            try {
                com.example.hotel.dto.BookingDTO dto = new com.example.hotel.dto.BookingDTO();
                dto.setId(booking.getId());
                dto.setCheckInDate(booking.getCheckInDate());
                dto.setCheckOutDate(booking.getCheckOutDate());
                dto.setTotalAmount(booking.getTotalAmount());
                if (booking.getBookingDetails() != null && !booking.getBookingDetails().isEmpty()) {
                    com.example.hotel.entity.Room r = booking.getBookingDetails().get(0).getRoom();
                    dto.setRoomNumber(r.getRoomNumber());
                    dto.setRoomTypeName(r.getRoomType().getName());
                }
                emailService.sendBookingConfirmation(booking.getCustomer().getEmail(), dto);
            } catch (Exception e) {
                System.err.println("Failed to send email: " + e.getMessage());
            }
        }
    }
}

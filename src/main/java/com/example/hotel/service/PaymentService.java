package com.example.hotel.service;

import jakarta.servlet.http.HttpServletRequest;

public interface PaymentService {
    String createVNPayPaymentUrl(String bookingId, long amount, HttpServletRequest request);
    boolean processVNPayReturn(HttpServletRequest request);
    void processCashReturn(String bookingId);
}

package com.example.hotel.service;

import com.example.hotel.dto.BookingDTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    public void sendBookingConfirmation(String to, BookingDTO booking) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom("no-reply@hotel.com");
            helper.setTo(to);
            helper.setSubject("Xác nhận đặt phòng thành công - Mã đơn: " + booking.getId());
            
            String htmlMsg = "<h3>Kính chào Quý khách,</h3>"
                    + "<p>Cảm ơn Quý khách đã tin tưởng và lựa chọn khách sạn của chúng tôi.</p>"
                    + "<p>Đơn đặt phòng của Quý khách đã được xác nhận với các thông tin sau:</p>"
                    + "<ul>"
                    + "<li>Mã đặt phòng: <b>" + booking.getId() + "</b></li>"
                    + "<li>Phòng: <b>" + booking.getRoomTypeName() + " (Phòng " + booking.getRoomNumber() + ")</b></li>"
                    + "<li>Ngày nhận phòng: <b>" + booking.getCheckInDate() + "</b></li>"
                    + "<li>Ngày trả phòng: <b>" + booking.getCheckOutDate() + "</b></li>"
                    + "<li>Tổng tiền: <b>" + String.format("%,d", booking.getTotalAmount().longValue()) + " đ</b></li>"
                    + "</ul>"
                    + "<p>Chúng tôi rất mong được đón tiếp Quý khách.</p>"
                    + "<br><p>Trân trọng,<br>Ban quản lý Khách sạn</p>";
            
            helper.setText(htmlMsg, true);
            javaMailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
            System.err.println("Gửi email thất bại: " + e.getMessage());
        }
    }
}

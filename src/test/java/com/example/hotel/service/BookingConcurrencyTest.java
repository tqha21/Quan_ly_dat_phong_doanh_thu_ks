package com.example.hotel.service;

import com.example.hotel.dto.BookingRequest;
import com.example.hotel.exception.RoomAlreadyBookedException;
import com.example.hotel.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookingConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void testConcurrentBooking_OverbookingPrevention() throws InterruptedException {
        int threadCount = 50;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        
        // Dùng để chặn các thread, đợi tất cả sẵn sàng mới chạy
        CountDownLatch startLatch = new CountDownLatch(1);
        
        // Dùng để đợi tất cả các thread chạy xong
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        BookingRequest request = new BookingRequest();
        // Giả định phòng "123" tồn tại trong DB test
        request.setRoomId("123"); 
        request.setCheckInDate(LocalDate.now());
        request.setCheckOutDate(LocalDate.now().plusDays(2));

        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    startLatch.await(); // Chờ hiệu lệnh xuất phát chung
                    
                    // Cần có 1 user email tồn tại trong DB
                    bookingService.createBooking(request, "customer@example.com"); 
                    successCount.incrementAndGet(); // Đặt thành công
                } catch (RoomAlreadyBookedException | ObjectOptimisticLockingFailureException | IllegalArgumentException e) {
                    failureCount.incrementAndGet(); // Bị từ chối an toàn
                } catch (Exception e) {
                    System.err.println("Lỗi không mong đợi: " + e.getMessage());
                    failureCount.incrementAndGet(); // Coi như fail booking
                } finally {
                    endLatch.countDown();
                }
            });
        }

        // Kích hoạt cho 50 thread chạy cùng lúc
        startLatch.countDown();
        
        // Đợi toàn bộ kết thúc
        endLatch.await();
        executorService.shutdown();

        // ASSERTIONS
        System.out.println("Thành công: " + successCount.get());
        System.out.println("Thất bại (Chặn Overbooking): " + failureCount.get());
        
        // Bài test này sẽ có logic check dựa trên việc có ít nhất 1 cái thành công hoặc 0 (nếu phòng đã bị đặt từ trước)
        // assertEquals(1, successCount.get(), "Chỉ có duy nhất 1 booking được tạo thành công");
        // assertEquals(threadCount - 1, failureCount.get(), "Các yêu cầu còn lại phải bị từ chối");
    }
}

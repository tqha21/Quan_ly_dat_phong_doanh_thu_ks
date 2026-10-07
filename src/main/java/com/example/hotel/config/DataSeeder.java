package com.example.hotel.config;

import com.example.hotel.entity.Role;
import com.example.hotel.entity.RoomType;
import com.example.hotel.entity.User;
import com.example.hotel.repository.RoleRepository;
import com.example.hotel.repository.RoomTypeRepository;
import com.example.hotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.RoomRepository;
import org.springframework.jdbc.core.JdbcTemplate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Tự động tạo Role nếu DB trống
        if (roleRepository.count() == 0) {
            roleRepository.save(
                    new Role("R01", "ROLE_ADMIN", "Administrator", "Quản trị viên toàn hệ thống", null, null, null));
            roleRepository.save(new Role("R02", "ROLE_STAFF", "Staff", "Nhân viên lễ tân/vận hành", null, null, null));
            roleRepository.save(new Role("R03", "ROLE_CUSTOMER", "Customer", "Khách hàng đặt phòng", null, null, null));
            System.out.println("✅ DataSeeder: Đã tạo Role mẫu.");
        }



        Role adminRole = roleRepository.findByCode("ROLE_ADMIN").orElseThrow();
        Role staffRole = roleRepository.findByCode("ROLE_STAFF").orElseThrow();
        Role customerRole = roleRepository.findByCode("ROLE_CUSTOMER").orElseThrow();

        
        // 1. Xử lý tài khoản Admin
        Optional<User> adminOpt = userRepository.findByEmail("admin@hotel.com");
        if (adminOpt.isEmpty()) {
            User admin = new User();
            admin.setId("U01");
            admin.setRole(adminRole);
            admin.setFullName("System Admin");
            admin.setEmail("admin@hotel.com");
            admin.setPhone("0901234567");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setStatus("ACTIVE");
            userRepository.save(admin);
            System.out.println("✅ DataSeeder: Đã tạo Admin mẫu.");
        } else {
            User admin = adminOpt.get();
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRole(adminRole);
            admin.setStatus("ACTIVE");
            userRepository.save(admin);
            System.out.println("✅ DataSeeder: Đã reset mật khẩu Admin về 123456.");
        }

        // 2. Xử lý tài khoản Staff (Đảm bảo tự tạo mới hoặc reset password nếu đã có)
        Optional<User> staffOpt = userRepository.findByEmail("staff@hotel.com");
        if (staffOpt.isEmpty()) {
            User staff = new User();
            staff.setId("U02");
            staff.setRole(staffRole);
            staff.setFullName("Receptionist 1");
            staff.setEmail("staff@hotel.com");
            staff.setPhone("0912345678");
            staff.setPassword(passwordEncoder.encode("123456"));
            staff.setStatus("ACTIVE");
            userRepository.save(staff);
            System.out.println("✅ DataSeeder: Đã tạo Staff mẫu.");
        } else {
            User staff = staffOpt.get();
            staff.setPassword(passwordEncoder.encode("123456"));
            staff.setRole(staffRole);
            staff.setStatus("ACTIVE");
            userRepository.save(staff);
            System.out.println("✅ DataSeeder: Đã reset mật khẩu Staff về 123456.");
        }

        // 3. Xử lý tài khoản Customer
        Optional<User> customerOpt = userRepository.findByEmail("customer@gmail.com");
        if (customerOpt.isEmpty()) {
            User customer = new User();
            customer.setId("U03");
            customer.setRole(customerRole);
            customer.setFullName("John Doe");
            customer.setEmail("customer@gmail.com");
            customer.setPhone("0987654321");
            customer.setPassword(passwordEncoder.encode("123456"));
            customer.setStatus("ACTIVE");
            customer.setTier("GOLD");
            customer.setLoyaltyPoints(600);
            userRepository.save(customer);
            System.out.println("✅ DataSeeder: Đã tạo Customer mẫu hạng GOLD.");
        } else {
            User customer = customerOpt.get();
            customer.setPassword(passwordEncoder.encode("123456"));
            customer.setRole(customerRole);
            customer.setStatus("ACTIVE");
            customer.setTier("GOLD");
            customer.setLoyaltyPoints(600);
            userRepository.save(customer);
            System.out.println("✅ DataSeeder: Đã reset mật khẩu và set hạng GOLD cho Customer.");
        }



        // Tự động tạo Room Type mẫu nếu trống
        if (roomTypeRepository.count() == 0) {
            roomTypeRepository.save(new RoomType("RT01", "Standard", "Phòng tiêu chuẩn", new BigDecimal("500000"), 2,
                    new BigDecimal("25.0"), "ACTIVE", null, null, null, null));
            roomTypeRepository.save(new RoomType("RT02", "Deluxe", "Phòng cao cấp, có view đẹp",
                    new BigDecimal("800000"), 2, new BigDecimal("35.0"), "ACTIVE", null, null, null, null));
            roomTypeRepository.save(new RoomType("RT03", "Suite", "Phòng hạng sang", new BigDecimal("1500000"), 2,
                    new BigDecimal("50.0"), "ACTIVE", null, null, null, null));
            roomTypeRepository.save(new RoomType("RT04", "Family", "Phòng dành cho gia đình", new BigDecimal("1200000"),
                    4, new BigDecimal("45.0"), "ACTIVE", null, null, null, null));
            System.out.println("✅ DataSeeder: Đã tạo Room Type mẫu.");
        }

        // Tự động tạo Room mẫu
        if (roomRepository.count() == 0) {
            RoomType rt01 = roomTypeRepository.findById("RT01").orElseThrow();
            RoomType rt02 = roomTypeRepository.findById("RT02").orElseThrow();
            RoomType rt03 = roomTypeRepository.findById("RT03").orElseThrow();
            RoomType rt04 = roomTypeRepository.findById("RT04").orElseThrow();

            roomRepository.save(new Room("R01", rt01, "101", 1, "AVAILABLE", "Phòng tiêu chuẩn view vườn", null, null, 0L, null));
            roomRepository.save(new Room("R02", rt01, "102", 1, "AVAILABLE", "Phòng tiêu chuẩn 1 giường đôi", null, null, 0L, null));
            roomRepository.save(new Room("R03", rt02, "201", 2, "AVAILABLE", "Phòng cao cấp ban công rộng", null, null, 0L, null));
            roomRepository.save(new Room("R04", rt02, "202", 2, "AVAILABLE", "Phòng cao cấp đầy đủ tiện nghi", null, null, 0L, null));
            roomRepository.save(new Room("R05", rt03, "301", 3, "AVAILABLE", "Phòng Suite hoàng gia", null, null, 0L, null));
            roomRepository.save(new Room("R06", rt04, "401", 4, "AVAILABLE", "Phòng gia đình có bếp", null, null, 0L, null));
            System.out.println("✅ DataSeeder: Đã tạo Room mẫu.");
        }

        // Tự động thêm các loại phòng và phòng mới nếu chưa có
        if (!roomTypeRepository.existsById("RT05")) {
            roomTypeRepository.save(new RoomType("RT05", "Penthouse", "Căn hộ Penthouse cao cấp đỉnh chóp", new BigDecimal("5000000"), 6, new BigDecimal("150.0"), "ACTIVE", null, null, null, null));
            roomTypeRepository.save(new RoomType("RT06", "Presidential", "Phòng Tổng thống siêu sang trọng", new BigDecimal("10000000"), 4, new BigDecimal("200.0"), "ACTIVE", null, null, null, null));
            System.out.println("✅ DataSeeder: Đã tạo thêm Room Type: Penthouse, Presidential.");
        }

        if (!roomRepository.existsById("R07")) {
            RoomType rt01 = roomTypeRepository.findById("RT01").orElseThrow();
            RoomType rt02 = roomTypeRepository.findById("RT02").orElseThrow();
            RoomType rt03 = roomTypeRepository.findById("RT03").orElseThrow();
            RoomType rt04 = roomTypeRepository.findById("RT04").orElseThrow();
            RoomType rt05 = roomTypeRepository.findById("RT05").orElseThrow();
            RoomType rt06 = roomTypeRepository.findById("RT06").orElseThrow();

            roomRepository.save(new Room("R07", rt01, "103", 1, "AVAILABLE", "Phòng tiêu chuẩn", null, null, 0L, null));
            roomRepository.save(new Room("R08", rt01, "104", 1, "AVAILABLE", "Phòng tiêu chuẩn góc", null, null, 0L, null));
            roomRepository.save(new Room("R09", rt02, "203", 2, "AVAILABLE", "Phòng Deluxe view đẹp", null, null, 0L, null));
            roomRepository.save(new Room("R10", rt02, "204", 2, "AVAILABLE", "Phòng Deluxe siêu rộng", null, null, 0L, null));
            roomRepository.save(new Room("R11", rt03, "302", 3, "AVAILABLE", "Phòng Suite VIP", null, null, 0L, null));
            roomRepository.save(new Room("R12", rt04, "402", 4, "AVAILABLE", "Phòng Gia đình 2 phòng ngủ", null, null, 0L, null));
            roomRepository.save(new Room("R13", rt05, "501", 5, "AVAILABLE", "Căn Penthouse toàn cảnh thành phố", null, null, 0L, null));
            roomRepository.save(new Room("R14", rt06, "601", 6, "AVAILABLE", "Presidential Suite - Đẳng cấp hoàng gia", null, null, 0L, null));
            System.out.println("✅ DataSeeder: Đã tạo thêm 8 phòng mới.");
        }

        long currentRoomCount = roomRepository.count();
        if (currentRoomCount < 100) {
            RoomType rt01 = roomTypeRepository.findById("RT01").orElseThrow();
            RoomType rt02 = roomTypeRepository.findById("RT02").orElseThrow();
            RoomType rt03 = roomTypeRepository.findById("RT03").orElseThrow();
            RoomType rt04 = roomTypeRepository.findById("RT04").orElseThrow();
            RoomType rt05 = roomTypeRepository.findById("RT05").orElseThrow();
            RoomType rt06 = roomTypeRepository.findById("RT06").orElseThrow();
            RoomType[] types = {rt01, rt02, rt03, rt04, rt05, rt06};

            for (long i = 15; i <= 100; i++) {
                String roomId = String.format("R%02d", i);
                if (!roomRepository.existsById(roomId)) {
                    RoomType rt = types[(int)(i % types.length)];
                    int floor = (int)((i / 20) + 1); // floor 1 to 5
                    String roomNumber = String.format("%d%02d", floor, i);
                    roomRepository.save(new Room(roomId, rt, roomNumber, floor, "AVAILABLE", "Phòng sinh tự động " + i, null, null, 0L, null));
                }
            }
            System.out.println("✅ DataSeeder: Đã tự động tạo thêm phòng cho đủ 100 phòng.");
        }
        
        // Update room numbers to "01" - "100" and assign random locations
        try {
            jdbcTemplate.execute("UPDATE rooms SET room_number = LPAD(CAST(SUBSTRING(id, 2) AS UNSIGNED), 2, '0')");
            jdbcTemplate.execute("UPDATE rooms SET location = CASE MOD(CAST(SUBSTRING(id, 2) AS UNSIGNED), 6) WHEN 0 THEN 'Hà Nội' WHEN 1 THEN 'TP Hồ Chí Minh' WHEN 2 THEN 'Đà Nẵng' WHEN 3 THEN 'Nha Trang' WHEN 4 THEN 'Phú Quốc' ELSE 'Hạ Long' END WHERE location IS NULL OR location = '' OR location IN ('Hà Nội', 'TPHCM', 'Đà Nẵng')");
            System.out.println("✅ DataSeeder: Đã cập nhật số phòng và phân bổ địa chỉ (Hà Nội, TPHCM, Đà Nẵng, Nha Trang, Phú Quốc, Hạ Long).");
        } catch (Exception e) {
            System.err.println("❌ DataSeeder: Lỗi khi cập nhật room_number và location: " + e.getMessage());
        }

        // Đảm bảo các mã khuyến mãi cho gói ưu đãi luôn sẵn sàng
        try {
            String[] promoSqls = {
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P01', 'SUMMER2026', 'Ưu đãi Chào Hè Rực Rỡ giảm 20%', 20.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', discount_percentage=20.00, status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P02', 'WELCOME', 'Giảm giá thành viên mới 5%', 5.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P03', 'ROMANTIC', 'Gói Kỳ Nghỉ Lãng Mạn giảm 15%', 15.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P04', 'WEEKEND', 'Ưu đãi Staycation Cuối Tuần giảm 15%', 15.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P05', 'EARLYBIRD', 'Ưu đãi Đặt Sớm Early Bird giảm 35%', 35.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P06', 'FAMILY', 'Gói Kỳ Nghỉ Gia Đình giảm 20%', 20.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P07', 'BUSINESS', 'Đặc quyền Doanh Nhân Bleisure giảm 15%', 15.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'",
                "INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES ('P08', 'PRIVE1000', 'Voucher Đặc Quyền HTD Privé giảm 10%', 10.00, '2026-01-01', '2027-12-31', 'ACTIVE') ON DUPLICATE KEY UPDATE start_date='2026-01-01', end_date='2027-12-31', status='ACTIVE'"
            };
            for (String sql : promoSqls) {
                jdbcTemplate.execute(sql);
            }
            System.out.println("✅ DataSeeder: Đã cập nhật đầy đủ các mã khuyến mãi ưu đãi.");
        } catch (Exception e) {
            System.err.println("Note on promotions seeder: " + e.getMessage());
        }

        // Tự động thêm dữ liệu mẫu cho các bảng khác bằng JdbcTemplate
        try {
            Integer serviceCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM services", Integer.class);
            if (serviceCount != null && serviceCount == 0) {
                jdbcTemplate.execute("INSERT INTO services (id, name, description, price, status) VALUES " +
                        "('S01', 'Breakfast Buffet', 'Bữa sáng tự chọn tại nhà hàng', 150000.00, 'ACTIVE')," +
                        "('S02', 'Airport Transfer', 'Đưa đón sân bay 1 chiều', 300000.00, 'ACTIVE')," +
                        "('S03', 'Spa & Massage', 'Massage toàn thân 60 phút', 500000.00, 'ACTIVE')");

                jdbcTemplate.execute("INSERT INTO promotions (id, code, description, discount_percentage, start_date, end_date, status) VALUES " +
                        "('P01', 'SUMMER2026', 'Giảm giá mùa hè 10%', 10.00, '2026-06-01', '2026-08-31', 'ACTIVE')," +
                        "('P02', 'WELCOME', 'Giảm giá thành viên mới 5%', 5.00, '2026-01-01', '2026-12-31', 'ACTIVE')");

                jdbcTemplate.execute("INSERT INTO amenities (id, name, icon) VALUES " +
                        "('A01', 'Free Wi-Fi', 'wifi')," +
                        "('A02', 'Air Conditioning', 'ac_unit')," +
                        "('A03', 'TV', 'tv')," +
                        "('A04', 'Minibar', 'kitchen')," +
                        "('A05', 'Bathtub', 'bathtub')," +
                        "('A06', 'Hồ bơi ngoài trời', 'pool')," +
                        "('A07', 'Bãi đỗ xe an toàn', 'local_parking')," +
                        "('A08', 'Bao gồm bữa sáng', 'restaurant')");

                jdbcTemplate.execute("INSERT INTO room_type_amenities (room_type_id, amenity_id) VALUES " +
                        "('RT01', 'A01'), ('RT01', 'A02'), ('RT01', 'A03'), ('RT01', 'A07')," +
                        "('RT02', 'A01'), ('RT02', 'A02'), ('RT02', 'A03'), ('RT02', 'A04'), ('RT02', 'A07'), ('RT02', 'A08')," +
                        "('RT03', 'A01'), ('RT03', 'A02'), ('RT03', 'A03'), ('RT03', 'A04'), ('RT03', 'A05'), ('RT03', 'A06'), ('RT03', 'A07'), ('RT03', 'A08')," +
                        "('RT04', 'A01'), ('RT04', 'A02'), ('RT04', 'A03'), ('RT04', 'A04'), ('RT04', 'A07'), ('RT04', 'A08')");

                jdbcTemplate.execute("INSERT INTO room_images (id, room_id, image_url, is_primary) VALUES " +
                        "('RI01', 'R01', '/images/rooms/standard_1.jpg', true)," +
                        "('RI02', 'R02', '/images/rooms/standard_2.jpg', true)," +
                        "('RI03', 'R03', '/images/rooms/deluxe_1.jpg', true)," +
                        "('RI04', 'R04', '/images/rooms/deluxe_2.jpg', true)," +
                        "('RI05', 'R05', '/images/rooms/suite_1.jpg', true)," +
                        "('RI06', 'R06', '/images/rooms/family_1.jpg', true)");

                System.out.println("✅ DataSeeder: Đã chèn dữ liệu mẫu cho services, promotions, amenities, room_images.");
            }

            Integer bookingCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bookings", Integer.class);
            if (bookingCount != null && bookingCount == 0) {
                jdbcTemplate.execute("INSERT INTO bookings (id, customer_id, booking_code, check_in_date, check_out_date, total_amount, status, note) VALUES " +
                        "('B01', 'U03', 'BK1001', '2026-10-01', '2026-10-03', 1000000.00, 'CONFIRMED', 'Check-in sớm nếu có thể')," +
                        "('B02', 'U03', 'BK1002', '2026-11-05', '2026-11-07', 1600000.00, 'PENDING', '')");

                jdbcTemplate.execute("INSERT INTO booking_details (id, booking_id, room_id, price, quantity, subtotal) VALUES " +
                        "('BD01', 'B01', 'R01', 500000.00, 1, 1000000.00)," +
                        "('BD02', 'B02', 'R03', 800000.00, 1, 1600000.00)");

                jdbcTemplate.execute("INSERT INTO payments (id, booking_id, amount, payment_method, payment_status, transaction_code, paid_at) VALUES " +
                        "('PAY01', 'B01', 1000000.00, 'VNPay', 'COMPLETED', 'VNP123456789', '2026-09-10 10:00:00')");

                jdbcTemplate.execute("INSERT INTO reviews (id, booking_id, customer_id, room_id, rating, comment, status) VALUES " +
                        "('REV01', 'B01', 'U03', 'R01', 5, 'Phòng rất sạch sẽ và nhân viên nhiệt tình!', 'APPROVED')");

                System.out.println("✅ DataSeeder: Đã chèn dữ liệu mẫu cho bookings, payments, reviews.");
            }



        } catch (Exception e) {
            System.err.println("❌ DataSeeder: Lỗi khi chèn dữ liệu mở rộng: " + e.getMessage());
        }
    }
}

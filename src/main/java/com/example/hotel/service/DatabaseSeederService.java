package com.example.hotel.service;

import com.example.hotel.entity.*;
import com.example.hotel.repository.*;
import net.datafaker.Faker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeederService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AmenityRepository amenityRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final RoomImageRepository roomImageRepository;
    private final HotelServiceRepository hotelServiceRepository;
    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;
    private final BookingServiceDetailRepository bookingServiceDetailRepository;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;
    private final PromotionRepository promotionRepository;
    private final SeasonalPriceRepository seasonalPriceRepository;
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final ExpenseRepository expenseRepository;
    private final InvestmentShareRepository investmentShareRepository;
    private final ProfitDistributionRepository profitDistributionRepository;
    private final ProfitDistributionDetailRepository profitDistributionDetailRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final NotificationRepository notificationRepository;

    private final Faker faker = new Faker(new Locale("vi"));
    private static final int BATCH_SIZE = 1000;

    @Transactional
    public void seedDatabase() {
        log.info("Starting database seeding process...");
        try {
            seedRolesAndUsers();
            seedAmenitiesAndRoomTypes();
            seedRoomsAndImages();
            seedHotelServices();
            seedBookingsAndDetails();
            seedPayments();
            seedReviews();
            seedPromotions();
            seedSeasonalPrices();
            seedExpenses();
            seedInvestmentsAndProfits();
            seedChatAndNotifications();
            log.info("Database seeding completed successfully!");
        } catch (Exception e) {
            log.error("Error during database seeding: ", e);
            throw new RuntimeException("Seeding failed", e);
        }
    }

    private String generateId() {
        return UUID.randomUUID().toString();
    }

    private void seedRolesAndUsers() {
        if (roleRepository.count() > 0) return;
        log.info("Seeding Roles and Users...");
        
        Role adminRole = new Role();
        adminRole.setId(generateId());
        adminRole.setCode("ROLE_ADMIN");
        adminRole.setName("Quản trị viên");
        adminRole.setCreatedAt(LocalDateTime.now());
        roleRepository.save(adminRole);

        Role userRole = new Role();
        userRole.setId(generateId());
        userRole.setCode("ROLE_USER");
        userRole.setName("Khách hàng");
        userRole.setCreatedAt(LocalDateTime.now());
        roleRepository.save(userRole);

        List<User> users = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            User user = new User();
            user.setId(generateId());
            user.setRole(i < 50 ? adminRole : userRole);
            user.setFullName(faker.name().fullName());
            user.setEmail(faker.internet().emailAddress() + i);
            user.setPhone(faker.phoneNumber().cellPhone());
            user.setPassword("$2a$10$xyz123"); // Dummy BCrypt hash
            user.setCreatedAt(LocalDateTime.now());
            users.add(user);
        }
        userRepository.saveAll(users);
    }

    private void seedAmenitiesAndRoomTypes() {
        if (amenityRepository.count() > 0) return;
        log.info("Seeding Amenities and Room Types...");

        List<Amenity> amenities = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Amenity amenity = new Amenity();
            amenity.setId(generateId());
            amenity.setName("Tiện ích " + i);
            amenity.setIcon("icon-" + i);
            amenities.add(amenity);
        }
        amenityRepository.saveAll(amenities);

        List<RoomType> roomTypes = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            RoomType rt = new RoomType();
            rt.setId(generateId());
            rt.setName("Loại phòng " + i);
            rt.setPrice(BigDecimal.valueOf(faker.number().numberBetween(500000, 5000000)));
            rt.setCapacity(faker.number().numberBetween(1, 4));
            rt.setArea(BigDecimal.valueOf(faker.number().numberBetween(20, 100)));
            rt.setCreatedAt(LocalDateTime.now());
            roomTypes.add(rt);
        }
        roomTypeRepository.saveAll(roomTypes);
    }

    private void seedRoomsAndImages() {
        if (roomRepository.count() > 0) return;
        log.info("Seeding Rooms and Images...");
        List<RoomType> types = roomTypeRepository.findAll();
        
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Room room = new Room();
            room.setId(generateId());
            room.setRoomNumber("P" + i);
            room.setFloor(i % 10 + 1);
            room.setRoomType(types.get(faker.number().numberBetween(0, types.size())));
            room.setCreatedAt(LocalDateTime.now());
            rooms.add(room);
        }
        roomRepository.saveAll(rooms);

        List<RoomImage> images = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            RoomImage img = new RoomImage();
            img.setId(generateId());
            img.setRoom(rooms.get(faker.number().numberBetween(0, rooms.size())));
            img.setImageUrl("https://example.com/img" + i + ".jpg");
            img.setIsPrimary(i % 2 == 0);
            images.add(img);
        }
        roomImageRepository.saveAll(images);
    }

    private void seedHotelServices() {
        if (hotelServiceRepository.count() > 0) return;
        log.info("Seeding Hotel Services...");
        List<HotelService> services = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            HotelService s = new HotelService();
            s.setId(generateId());
            s.setName("Dịch vụ " + i);
            s.setPrice(BigDecimal.valueOf(faker.number().numberBetween(50000, 500000)));
            s.setCreatedAt(LocalDateTime.now());
            services.add(s);
        }
        hotelServiceRepository.saveAll(services);
    }

    private void seedBookingsAndDetails() {
        if (bookingRepository.count() > 0) return;
        log.info("Seeding Bookings...");
        List<User> users = userRepository.findAll();
        List<Room> rooms = roomRepository.findAll();
        List<HotelService> services = hotelServiceRepository.findAll();

        List<Booking> bookings = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Booking b = new Booking();
            b.setId(generateId());
            b.setCustomer(users.get(faker.number().numberBetween(0, users.size())));
            b.setBookingCode("BK" + i);
            b.setCheckInDate(LocalDate.now().plusDays(faker.number().numberBetween(1, 30)));
            b.setCheckOutDate(b.getCheckInDate().plusDays(faker.number().numberBetween(1, 5)));
            b.setTotalAmount(BigDecimal.valueOf(faker.number().numberBetween(1000000, 10000000)));
            b.setCreatedAt(LocalDateTime.now());
            bookings.add(b);
        }
        bookingRepository.saveAll(bookings);

        List<BookingDetail> bDetails = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            BookingDetail bd = new BookingDetail();
            bd.setId(generateId());
            bd.setBooking(bookings.get(faker.number().numberBetween(0, bookings.size())));
            bd.setRoom(rooms.get(faker.number().numberBetween(0, rooms.size())));
            bd.setPrice(BigDecimal.valueOf(1000000));
            bDetails.add(bd);
        }
        bookingDetailRepository.saveAll(bDetails);

        List<BookingServiceDetail> bsDetails = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            BookingServiceDetail bsd = new BookingServiceDetail();
            bsd.setId(generateId());
            bsd.setBooking(bookings.get(faker.number().numberBetween(0, bookings.size())));
            bsd.setHotelService(services.get(faker.number().numberBetween(0, services.size())));
            bsd.setPrice(BigDecimal.valueOf(100000));
            bsDetails.add(bsd);
        }
        bookingServiceDetailRepository.saveAll(bsDetails);
    }

    private void seedPayments() {
        if (paymentRepository.count() > 0) return;
        log.info("Seeding Payments...");
        List<Booking> bookings = bookingRepository.findAll();
        List<Payment> payments = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Payment p = new Payment();
            p.setId(generateId());
            p.setBooking(bookings.get(faker.number().numberBetween(0, bookings.size())));
            p.setAmount(BigDecimal.valueOf(1000000));
            p.setPaymentMethod(i % 2 == 0 ? "CASH" : "ONLINE");
            p.setCreatedAt(LocalDateTime.now());
            payments.add(p);
        }
        paymentRepository.saveAll(payments);
    }

    private void seedReviews() {
        if (reviewRepository.count() > 0) return;
        log.info("Seeding Reviews...");
        List<Booking> bookings = bookingRepository.findAll();
        List<User> users = userRepository.findAll();
        List<Room> rooms = roomRepository.findAll();
        List<Review> reviews = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Review r = new Review();
            r.setId(generateId());
            r.setBooking(bookings.get(faker.number().numberBetween(0, bookings.size())));
            r.setCustomer(users.get(faker.number().numberBetween(0, users.size())));
            r.setRoom(rooms.get(faker.number().numberBetween(0, rooms.size())));
            r.setRating(faker.number().numberBetween(1, 5));
            r.setComment(faker.lorem().sentence());
            r.setCreatedAt(LocalDateTime.now());
            reviews.add(r);
        }
        reviewRepository.saveAll(reviews);
    }

    private void seedPromotions() {
        if (promotionRepository.count() > 0) return;
        log.info("Seeding Promotions...");
        List<Promotion> promos = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Promotion p = new Promotion();
            p.setId(generateId());
            p.setCode("PROMO" + i);
            p.setDiscountPercentage(BigDecimal.valueOf(10));
            p.setStartDate(LocalDate.now());
            p.setEndDate(LocalDate.now().plusMonths(1));
            p.setCreatedAt(LocalDateTime.now());
            promos.add(p);
        }
        promotionRepository.saveAll(promos);
    }

    private void seedSeasonalPrices() {
        if (seasonalPriceRepository.count() > 0) return;
        log.info("Seeding Seasonal Prices...");
        List<RoomType> types = roomTypeRepository.findAll();
        List<SeasonalPrice> prices = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            SeasonalPrice sp = new SeasonalPrice();
            sp.setRoomType(types.get(faker.number().numberBetween(0, types.size())));
            sp.setPrice(1500000.0);
            sp.setStartDate(LocalDate.now());
            sp.setEndDate(LocalDate.now().plusDays(10));
            sp.setCreatedAt(LocalDateTime.now());
            prices.add(sp);
        }
        seasonalPriceRepository.saveAll(prices);
    }

    private void seedExpenses() {
        if (expenseCategoryRepository.count() > 0) return;
        log.info("Seeding Expenses...");
        List<ExpenseCategory> cats = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            ExpenseCategory ec = new ExpenseCategory();
            ec.setName("Chi phí " + i);
            ec.setCreatedAt(LocalDateTime.now());
            cats.add(ec);
        }
        expenseCategoryRepository.saveAll(cats);

        List<User> users = userRepository.findAll();
        List<Expense> expenses = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Expense e = new Expense();
            e.setCategory(cats.get(faker.number().numberBetween(0, cats.size())));
            e.setCreatedBy(users.get(faker.number().numberBetween(0, users.size())));
            e.setAmount(500000.0);
            e.setExpenseDate(LocalDate.now());
            e.setCreatedAt(LocalDateTime.now());
            expenses.add(e);
        }
        expenseRepository.saveAll(expenses);
    }

    private void seedInvestmentsAndProfits() {
        if (investmentShareRepository.count() > 0) return;
        log.info("Seeding Investments...");
        List<User> users = userRepository.findAll();
        List<InvestmentShare> shares = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            InvestmentShare inv = new InvestmentShare();
            inv.setUser(users.get(faker.number().numberBetween(0, users.size())));
            inv.setPercentage(1.0);
            inv.setStartDate(LocalDate.now().minusMonths(6));
            inv.setStatus("ACTIVE");
            inv.setCreatedAt(LocalDateTime.now());
            shares.add(inv);
        }
        investmentShareRepository.saveAll(shares);

        List<ProfitDistribution> dists = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            ProfitDistribution pd = new ProfitDistribution();
            pd.setPeriod("2024-" + (i%12 + 1));
            pd.setTotalRevenue(100000000.0);
            pd.setTotalExpense(50000000.0);
            pd.setNetProfit(50000000.0);
            pd.setStatus("DISTRIBUTED");
            pd.setCreatedAt(LocalDateTime.now());
            dists.add(pd);
        }
        profitDistributionRepository.saveAll(dists);

        List<ProfitDistributionDetail> pdds = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            ProfitDistributionDetail pdd = new ProfitDistributionDetail();
            pdd.setDistribution(dists.get(faker.number().numberBetween(0, dists.size())));
            pdd.setInvestor(users.get(faker.number().numberBetween(0, users.size())));
            pdd.setPercentageApplied(1.0);
            pdd.setAmountDistributed(500000.0);
            pdds.add(pdd);
        }
        profitDistributionDetailRepository.saveAll(pdds);
    }

    private void seedChatAndNotifications() {
        if (chatMessageRepository.count() > 0) return;
        log.info("Seeding Chats and Notifications...");
        List<User> users = userRepository.findAll();
        List<ChatMessage> chats = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            ChatMessage cm = new ChatMessage();
            cm.setCustomerId("CUST" + i);
            cm.setSenderId("SENDER" + i);
            cm.setContent(faker.lorem().sentence());
            cm.setTimestamp(LocalDateTime.now());
            chats.add(cm);
        }
        chatMessageRepository.saveAll(chats);

        List<Notification> notifs = new ArrayList<>();
        for (int i = 0; i < BATCH_SIZE; i++) {
            Notification n = new Notification();
            n.setId(generateId());
            n.setUser(users.get(faker.number().numberBetween(0, users.size())));
            n.setTitle("Thông báo " + i);
            n.setContent(faker.lorem().sentence());
            n.setCreatedAt(LocalDateTime.now());
            notifs.add(n);
        }
        notificationRepository.saveAll(notifs);
    }
}

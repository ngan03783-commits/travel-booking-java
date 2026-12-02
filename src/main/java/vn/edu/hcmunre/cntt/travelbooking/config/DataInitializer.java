package vn.edu.hcmunre.cntt.travelbooking.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository,
                           BookingRepository bookingRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsersAndBookings();
        }
    }

    private void seedUsersAndBookings() {
        // ==========================================
        // 1. KHỞI TẠO BẢNG 1: USERS (Khách hàng, Nhân viên quầy vé & Quản trị)
        // Phân quyền 3 vai trò: ROLE_USER, ROLE_STAFF và ROLE_ADMIN
        // ==========================================
        User admin = new User("admin", passwordEncoder.encode("admin123"), "Quản Trị Viên Hệ Thống", "admin@travel.com", "0901234567", RoleType.ROLE_ADMIN);
        User staff = new User("staff", passwordEncoder.encode("staff123"), "Nhân Viên Quầy Vé & Soát Vé", "staff@travel.com", "0912345678", RoleType.ROLE_STAFF);
        User user = new User("user", passwordEncoder.encode("user123"), "Khách Hàng Nguyễn Văn An", "user@travel.com", "0934567890", RoleType.ROLE_USER);

        // Tài khoản nhóm sinh viên thực hiện đồ án
        User ngan = new User("nganthi", passwordEncoder.encode("1350080165"), "Ngô Thị Ngân", "ngan.ngo@hcmunre.edu.vn", "0945678165", RoleType.ROLE_ADMIN);
        User nhu = new User("nhudang", passwordEncoder.encode("1350080193"), "Đặng Khánh Nhu", "nhu.dang@hcmunre.edu.vn", "0945678193", RoleType.ROLE_ADMIN);
        User xuan = new User("xuanbui", passwordEncoder.encode("1350080365"), "Bùi Thị Thanh Xuân", "xuan.bui@hcmunre.edu.vn", "0945678365", RoleType.ROLE_ADMIN);

        userRepository.save(admin);
        userRepository.save(staff);
        userRepository.save(user);
        userRepository.save(ngan);
        userRepository.save(nhu);
        userRepository.save(xuan);

        // ==========================================
        // 2. KHỞI TẠO BẢNG 2: BOOKINGS (Vé máy bay & Vé xe khách)
        // Gồm cả 2 loại phương tiện: AIR và BUS
        // ==========================================
        LocalDateTime now = LocalDateTime.now();

        // Đơn 1: Vé máy bay Vietnam Airlines (SGN -> HAN) - Đã xác nhận
        Booking air1 = new Booking();
        air1.setBookingCode("AIR-261116-VN210");
        air1.setUser(user);
        air1.setTransportType(TransportType.AIR);
        air1.setVehicleName("Vietnam Airlines (Boeing 787-9 Dreamliner)");
        air1.setDepartureLocation("TP. Hồ Chí Minh (SGN)");
        air1.setArrivalLocation("Hà Nội (HAN)");
        air1.setDepartureTime(now.plusDays(2).withHour(8).withMinute(0));
        air1.setSeatCode("18A");
        air1.setSeatClass("Economy Flex");
        air1.setPassengerName("Nguyễn Văn An");
        air1.setPassengerIdCard("079099001234");
        air1.setPassengerPhone("0934567890");
        air1.setPassengerType("ADULT");
        air1.setExtraBaggageKg(10);
        air1.setBasePrice(new BigDecimal("1850000"));
        air1.setExtraFee(new BigDecimal("270000")); // Thuế sân bay 120k + 150k hành lý
        air1.setTotalAmount(new BigDecimal("2120000"));
        air1.setStatus(ReservationStatus.CONFIRMED);
        air1.setPaymentMethod("VNPAY");
        air1.setNote("Vé đã thanh toán thành công qua VNPAY, đã xuất vé điện tử");
        air1.setCreatedAt(now.minusHours(3));
        air1.setPaidAt(now.minusHours(3).plusMinutes(2));
        bookingRepository.save(air1);

        // Đơn 2: Vé xe khách Phương Trang (SGN -> Đà Lạt) - Đang giữ chỗ
        Booking bus1 = new Booking();
        bus1.setBookingCode("BUS-261116-FUTA");
        bus1.setUser(user);
        bus1.setTransportType(TransportType.BUS);
        bus1.setVehicleName("Phương Trang FUTA Bus Lines (Limousine 34 Phòng)");
        bus1.setDepartureLocation("TP. Hồ Chí Minh");
        bus1.setArrivalLocation("Đà Lạt");
        bus1.setDepartureTime(now.plusDays(1).withHour(23).withMinute(0));
        bus1.setSeatCode("B04");
        bus1.setSeatClass("Phòng VIP");
        bus1.setPassengerName("Nguyễn Văn An");
        bus1.setPassengerIdCard("079099001234");
        bus1.setPassengerPhone("0934567890");
        bus1.setPickupPoint("Bến xe Miền Đông mới - Quầy 12");
        bus1.setDropoffPoint("Bến xe liên tỉnh Đà Lạt");
        bus1.setExtraBaggageKg(0);
        bus1.setBasePrice(new BigDecimal("310000"));
        bus1.setExtraFee(BigDecimal.ZERO);
        bus1.setTotalAmount(new BigDecimal("310000"));
        bus1.setStatus(ReservationStatus.CREATED);
        bus1.setPaymentMethod("VNPAY");
        bus1.setNote("Đang giữ chỗ 15 phút, chờ thanh toán trực tuyến");
        bus1.setCreatedAt(now.minusMinutes(5));
        bus1.setExpiresAt(now.plusMinutes(10));
        bookingRepository.save(bus1);

        // Đơn 3: Vé máy bay Vietjet Air (HAN -> DAD) - Đã xác nhận
        Booking air2 = new Booking();
        air2.setBookingCode("AIR-261116-VJ152");
        air2.setUser(xuan);
        air2.setTransportType(TransportType.AIR);
        air2.setVehicleName("Vietjet Air (Airbus A321neo)");
        air2.setDepartureLocation("Hà Nội (HAN)");
        air2.setArrivalLocation("Đà Nẵng (DAD)");
        air2.setDepartureTime(now.plusDays(3).withHour(12).withMinute(30));
        air2.setSeatCode("05C");
        air2.setSeatClass("Eco Standard");
        air2.setPassengerName("Bùi Thị Thanh Xuân");
        air2.setPassengerIdCard("079099003651");
        air2.setPassengerPhone("0945678365");
        air2.setPassengerType("ADULT");
        air2.setExtraBaggageKg(0);
        air2.setBasePrice(new BigDecimal("980000"));
        air2.setExtraFee(new BigDecimal("120000")); // Thuế sân bay 120k
        air2.setTotalAmount(new BigDecimal("1100000"));
        air2.setStatus(ReservationStatus.CONFIRMED);
        air2.setPaymentMethod("MOMO");
        air2.setNote("Thanh toán thành công qua ví điện tử MoMo");
        air2.setCreatedAt(now.minusHours(5));
        bookingRepository.save(air2);

        // Đơn 4: Vé xe khách Thành Bưởi (SGN -> Cần Thơ) - Đã xác nhận
        Booking bus2 = new Booking();
        bus2.setBookingCode("BUS-261116-TB505");
        bus2.setUser(ngan);
        bus2.setTransportType(TransportType.BUS);
        bus2.setVehicleName("Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)");
        bus2.setDepartureLocation("TP. Hồ Chí Minh");
        bus2.setArrivalLocation("Cần Thơ");
        bus2.setDepartureTime(now.plusDays(2).withHour(7).withMinute(30));
        bus2.setSeatCode("A08");
        bus2.setSeatClass("Giường Nằm Tiêu Chuẩn");
        bus2.setPassengerName("Ngô Thị Ngân");
        bus2.setPassengerIdCard("079099001652");
        bus2.setPassengerPhone("0945678165");
        bus2.setPickupPoint("Bến xe Miền Tây - Cổng B2");
        bus2.setDropoffPoint("Bến xe 91B Cần Thơ");
        bus2.setExtraBaggageKg(0);
        bus2.setBasePrice(new BigDecimal("180000"));
        bus2.setExtraFee(BigDecimal.ZERO);
        bus2.setTotalAmount(new BigDecimal("180000"));
        bus2.setStatus(ReservationStatus.CONFIRMED);
        bus2.setPaymentMethod("BANKING");
        bus2.setNote("Chuyển khoản Vietcombank thành công");
        bus2.setCreatedAt(now.minusHours(8));
        bookingRepository.save(bus2);
    }
}

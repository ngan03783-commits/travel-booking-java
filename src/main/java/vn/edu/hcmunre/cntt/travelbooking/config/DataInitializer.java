package vn.edu.hcmunre.cntt.travelbooking.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.edu.hcmunre.cntt.travelbooking.constant.AppointmentStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Appointment;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.Ticket;
import vn.edu.hcmunre.cntt.travelbooking.entity.TransDetail;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.AppointmentRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.TicketRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.TransDetailRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.UserRepository;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;
    private final TransDetailRepository transDetailRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository,
                           TicketRepository ticketRepository,
                           BookingRepository bookingRepository,
                           TransDetailRepository transDetailRepository,
                           AppointmentRepository appointmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.bookingRepository = bookingRepository;
        this.transDetailRepository = transDetailRepository;
        this.appointmentRepository = appointmentRepository;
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
        // 1. KHỞI TẠO BẢNG 1: USERS (Đủ 4 vai trò chuẩn RBAC)
        // ROLE_TRAVELER, ROLE_AGENT, ROLE_OPERATOR, ROLE_ADMIN
        // ==========================================
        User admin = new User("admin", passwordEncoder.encode("admin123"), "Quản Trị Viên Hệ Thống", "admin@travel.com", "0901234567", RoleType.ROLE_ADMIN);
        User operator = new User("operator", passwordEncoder.encode("operator123"), "Điều Hành Viên Quầy Vé", "operator@travel.com", "0912345678", RoleType.ROLE_OPERATOR);
        User agent = new User("agent", passwordEncoder.encode("agent123"), "Đại Lý Du Lịch Sài Gòn", "agent@travel.com", "0923456789", RoleType.ROLE_AGENT);
        User traveler = new User("traveler", passwordEncoder.encode("traveler123"), "Khách Hàng Nguyễn Văn An", "traveler@travel.com", "0934567890", RoleType.ROLE_TRAVELER);

        // Tài khoản nhóm sinh viên thực hiện đồ án
        User ngan = new User("nganthi", passwordEncoder.encode("1350080165"), "Ngô Thị Ngân", "ngan.ngo@hcmunre.edu.vn", "0945678165", RoleType.ROLE_ADMIN);
        User nhu = new User("nhudang", passwordEncoder.encode("1350080193"), "Đặng Khánh Nhu", "nhu.dang@hcmunre.edu.vn", "0945678193", RoleType.ROLE_ADMIN);
        User xuan = new User("xuanbui", passwordEncoder.encode("1350080365"), "Bùi Thị Thanh Xuân", "xuan.bui@hcmunre.edu.vn", "0945678365", RoleType.ROLE_ADMIN);

        userRepository.save(admin);
        userRepository.save(operator);
        userRepository.save(agent);
        userRepository.save(traveler);
        userRepository.save(ngan);
        userRepository.save(nhu);
        userRepository.save(xuan);

        // ==========================================
        // 2. KHỞI TẠO KHO VÉ (TICKETS: 4 CHUYẾN BAY & 4 CHUYẾN XE)
        // ==========================================
        LocalDate today = LocalDate.now();
        Ticket tAir1 = ticketRepository.save(new Ticket("VN210", TransportType.AIR,
                "Vietnam Airlines (Boeing 787-9 Dreamliner)", "VN",
                "TP. Hồ Chí Minh (SGN)", "Hà Nội (HAN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(8, 0)),
                "2g 05p", "Economy Flex", new BigDecimal("1850000"), null, null, 24));

        ticketRepository.save(new Ticket("VJ152", TransportType.AIR,
                "Vietjet Air (Airbus A321neo)", "VJ",
                "TP. Hồ Chí Minh (SGN)", "Đà Nẵng (DAD)",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(10, 30)),
                "1g 20p", "Eco Standard", new BigDecimal("980000"), null, null, 24));

        ticketRepository.save(new Ticket("QH242", TransportType.AIR,
                "Bamboo Airways (Airbus A320neo)", "QH",
                "Hà Nội (HAN)", "TP. Hồ Chí Minh (SGN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(14, 15)),
                "2g 10p", "Economy Smart", new BigDecimal("1620000"), null, null, 24));

        ticketRepository.save(new Ticket("VN1264", TransportType.AIR,
                "Vietnam Airlines (Airbus A321)", "VN",
                "TP. Hồ Chí Minh (SGN)", "Phú Quốc (PQC)",
                LocalDateTime.of(today.plusDays(3), LocalTime.of(9, 45)),
                "1g 05p", "Business Flex", new BigDecimal("2450000"), null, null, 24));

        Ticket tBus1 = ticketRepository.save(new Ticket("FUTA-DL01", TransportType.BUS,
                "Phương Trang FUTA Bus Lines (Limousine 34 Phòng)", "FUTA",
                "TP. Hồ Chí Minh", "Đà Lạt",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(23, 0)),
                "7g 00p", "Phòng VIP", new BigDecimal("310000"),
                "Bến xe Miền Đông mới - Quầy 12", "Bến xe liên tỉnh Đà Lạt", 16));

        Ticket tBus2 = ticketRepository.save(new Ticket("TB-CT02", TransportType.BUS,
                "Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)", "TB",
                "TP. Hồ Chí Minh", "Cần Thơ",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(7, 30)),
                "3g 30p", "Giường Nằm Tiêu Chuẩn", new BigDecimal("180000"),
                "Bến xe Miền Tây - Cổng B2", "Bến xe 91B Cần Thơ", 16));

        ticketRepository.save(new Ticket("KS-NT03", TransportType.BUS,
                "Kumho Samco (Limousine Cabin Đôi 22 Phòng)", "KS",
                "TP. Hồ Chí Minh", "Nha Trang",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(21, 30)),
                "8g 00p", "Cabin VIP Đơn", new BigDecimal("420000"),
                "292 Đinh Bộ Lĩnh, Bình Thạnh", "Bến xe phía Nam Nha Trang", 16));

        ticketRepository.save(new Ticket("FUTA-VT04", TransportType.BUS,
                "Phương Trang FUTA Bus Lines (Ghế Ngồi Limousine)", "FUTA",
                "TP. Hồ Chí Minh", "Vũng Tàu",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(8, 30)),
                "2g 15p", "Ghế Limousine", new BigDecimal("190000"),
                "Bến xe Miền Đông mới", "Bến xe Vũng Tàu", 16));

        // Bổ sung đa dạng điểm khởi hành (AIR & BUS)
        ticketRepository.save(new Ticket("VN118", TransportType.AIR,
                "Vietnam Airlines (Airbus A321)", "VN",
                "Đà Nẵng (DAD)", "TP. Hồ Chí Minh (SGN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(11, 15)),
                "1g 25p", "Economy Flex", new BigDecimal("1250000"), null, null, 24));

        ticketRepository.save(new Ticket("VJ512", TransportType.AIR,
                "Vietjet Air (Airbus A321neo)", "VJ",
                "Đà Nẵng (DAD)", "Hà Nội (HAN)",
                LocalDateTime.of(today.plusDays(3), LocalTime.of(15, 40)),
                "1g 20p", "Eco Standard", new BigDecimal("950000"), null, null, 24));

        ticketRepository.save(new Ticket("VN1372", TransportType.AIR,
                "Vietnam Airlines (Airbus A321)", "VN",
                "Huế (HUI)", "TP. Hồ Chí Minh (SGN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(16, 30)),
                "1g 30p", "Economy Smart", new BigDecimal("1320000"), null, null, 24));

        ticketRepository.save(new Ticket("VJ456", TransportType.AIR,
                "Vietjet Air (Airbus A320)", "VJ",
                "Phú Quốc (PQC)", "TP. Hồ Chí Minh (SGN)",
                LocalDateTime.of(today.plusDays(3), LocalTime.of(13, 20)),
                "1g 05p", "Eco Standard", new BigDecimal("1180000"), null, null, 24));

        ticketRepository.save(new Ticket("QH154", TransportType.AIR,
                "Bamboo Airways (Airbus A320neo)", "QH",
                "Nha Trang (CXR)", "Hà Nội (HAN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(17, 45)),
                "1g 50p", "Economy Smart", new BigDecimal("1490000"), null, null, 24));

        ticketRepository.save(new Ticket("VN1420", TransportType.AIR,
                "Vietnam Airlines (Airbus A321)", "VN",
                "Đà Lạt (DLI)", "Hà Nội (HAN)",
                LocalDateTime.of(today.plusDays(4), LocalTime.of(10, 10)),
                "1g 55p", "Economy Flex", new BigDecimal("1680000"), null, null, 24));

        ticketRepository.save(new Ticket("VJ272", TransportType.AIR,
                "Vietjet Air (Airbus A321neo)", "VJ",
                "Hải Phòng (HPH)", "TP. Hồ Chí Minh (SGN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(19, 0)),
                "2g 00p", "Eco Standard", new BigDecimal("1390000"), null, null, 24));

        ticketRepository.save(new Ticket("FUTA-DL02", TransportType.BUS,
                "Phương Trang FUTA Bus Lines (Limousine 34 Phòng)", "FUTA",
                "Đà Lạt", "TP. Hồ Chí Minh",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(22, 0)),
                "7g 00p", "Phòng VIP", new BigDecimal("310000"),
                "Bến xe liên tỉnh Đà Lạt", "Bến xe Miền Đông mới", 16));

        ticketRepository.save(new Ticket("TB-CT03", TransportType.BUS,
                "Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)", "TB",
                "Cần Thơ", "TP. Hồ Chí Minh",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(9, 0)),
                "3g 30p", "Giường Nằm Tiêu Chuẩn", new BigDecimal("180000"),
                "Bến xe 91B Cần Thơ", "Bến xe Miền Tây", 16));

        ticketRepository.save(new Ticket("FUTA-HUE05", TransportType.BUS,
                "Phương Trang FUTA Bus Lines (Ghế Ngồi Limousine)", "FUTA",
                "Huế", "Đà Nẵng",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(8, 0)),
                "2g 30p", "Ghế Limousine", new BigDecimal("140000"),
                "Bến xe phía Nam Huế", "Bến xe trung tâm Đà Nẵng", 16));

        ticketRepository.save(new Ticket("KS-NT04", TransportType.BUS,
                "Kumho Samco (Limousine Cabin Đôi 22 Phòng)", "KS",
                "Nha Trang", "TP. Hồ Chí Minh",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(20, 30)),
                "8g 00p", "Cabin VIP Đơn", new BigDecimal("420000"),
                "Bến xe phía Nam Nha Trang", "Bến xe Miền Đông mới", 16));

        ticketRepository.save(new Ticket("FUTA-VT05", TransportType.BUS,
                "Phương Trang FUTA Bus Lines (Ghế Ngồi Limousine)", "FUTA",
                "Vũng Tàu", "TP. Hồ Chí Minh",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(14, 0)),
                "2g 15p", "Ghế Limousine", new BigDecimal("190000"),
                "Bến xe Vũng Tàu", "Bến xe Miền Đông mới", 16));

        // ==========================================
        // 3. KHỞI TẠO BẢNG BOOKINGS (Vé máy bay & Vé xe khách)
        // Gồm cả 2 loại phương tiện: AIR và BUS
        // ==========================================
        LocalDateTime now = LocalDateTime.now();

        // Đơn 1: Vé máy bay Vietnam Airlines (SGN -> HAN) - Đã xác nhận
        Booking air1 = new Booking();
        air1.setBookingCode("AIR-261116-VN210");
        air1.setUser(traveler);
        air1.setTicket(tAir1);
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
        bus1.setUser(traveler);
        bus1.setTicket(tBus1);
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
        bus2.setTicket(tBus2);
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

        // ==========================================
        // 4. KHỞI TẠO LỊCH SỬ GIAO DỊCH (TRANS_DETAILS)
        // ==========================================
        saveSampleTrans(air1, "TXN-261116-VN210", "VNPAY", "SUCCESS", "Thanh toán thành công qua VNPAY");
        saveSampleTrans(air2, "TXN-261116-VJ152", "MOMO", "SUCCESS", "Thanh toán thành công qua ví điện tử MoMo");
        saveSampleTrans(bus2, "TXN-261116-TB505", "BANKING", "SUCCESS", "Chuyển khoản Vietcombank thành công");

        // ==========================================
        // 3. KHỞI TẠO LỊCH HẸN TƯ VẤN (APPOINTMENTS - WORKFLOW 4)
        // ==========================================
        if (appointmentRepository.count() == 0) {
            LocalDate workDay = LocalDate.now().plusDays(1);
            if (workDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
                workDay = workDay.plusDays(1);
            }

            Appointment apt1 = new Appointment();
            apt1.setAppointmentCode("APT-261203-A101");
            apt1.setUser(traveler);
            apt1.setCustomerName(traveler.getFullName());
            apt1.setCustomerPhone(traveler.getPhone());
            apt1.setCustomerEmail(traveler.getEmail());
            apt1.setTransportType(TransportType.AIR);
            apt1.setOfficeBranch("Văn phòng Quận 1 - TP.HCM");
            apt1.setConsultantName("Nguyễn Minh Quân (Chuyên viên Hàng không)");
            apt1.setAppointmentDate(workDay);
            apt1.setTimeSlot("08:30 - 09:30");
            apt1.setTopic("Tư vấn đặt vé máy bay đoàn 12 người đi Hà Nội & hành lý ký gửi");
            apt1.setStatus(AppointmentStatus.PENDING);
            appointmentRepository.save(apt1);

            Appointment apt2 = new Appointment();
            apt2.setAppointmentCode("APT-261203-B202");
            apt2.setUser(agent);
            apt2.setCustomerName(agent.getFullName());
            apt2.setCustomerPhone(agent.getPhone());
            apt2.setCustomerEmail(agent.getEmail());
            apt2.setTransportType(TransportType.BUS);
            apt2.setOfficeBranch("Văn phòng Quận 1 - TP.HCM");
            apt2.setConsultantName("Trần Thảo Vy (Chuyên viên Xe khách & Liên tỉnh)");
            apt2.setAppointmentDate(workDay);
            apt2.setTimeSlot("10:00 - 11:00");
            apt2.setTopic("Làm việc chính sách chiết khấu đại lý tuyến xe khách TP.HCM - Đà Lạt");
            apt2.setStatus(AppointmentStatus.CONFIRMED);
            apt2.setStaffNote("Đã phân công chuyên viên tiếp đón tại quầy 2");
            appointmentRepository.save(apt2);
        }
    }

    private void saveSampleTrans(Booking booking, String code, String method, String status, String resp) {
        TransDetail txn = new TransDetail();
        txn.setTransactionCode(code);
        txn.setBooking(booking);
        txn.setPaymentMethod(method);
        txn.setAmount(booking.getTotalAmount());
        txn.setStatus(status);
        txn.setGatewayResponse(resp);
        txn.setCreatedAt(booking.getPaidAt() != null ? booking.getPaidAt() : LocalDateTime.now());
        transDetailRepository.save(txn);
    }
}

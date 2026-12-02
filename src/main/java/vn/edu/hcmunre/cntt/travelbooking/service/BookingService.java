package vn.edu.hcmunre.cntt.travelbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;
import vn.edu.hcmunre.cntt.travelbooking.service.statemachine.BookingStateMachine;
import vn.edu.hcmunre.cntt.travelbooking.service.strategy.FareCalculationResult;
import vn.edu.hcmunre.cntt.travelbooking.service.strategy.TicketBookingStrategy;
import vn.edu.hcmunre.cntt.travelbooking.service.strategy.TicketStrategyFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TicketStrategyFactory strategyFactory;
    private final BookingStateMachine stateMachine;

    @Autowired
    public BookingService(BookingRepository bookingRepository,
                          TicketStrategyFactory strategyFactory,
                          BookingStateMachine stateMachine) {
        this.bookingRepository = bookingRepository;
        this.strategyFactory = strategyFactory;
        this.stateMachine = stateMachine;
    }

    @Transactional(rollbackFor = Exception.class)
    public Booking createBooking(BookingRequestDTO request, User user) {
        expireOverdueHolds();

        // 1. Thẩm định nghiệp vụ qua Strategy Pattern (Vé máy bay / Vé xe khách)
        TicketBookingStrategy strategy = strategyFactory.getStrategy(request.getTransportType());
        strategy.validateBooking(request);

        // 2. Kiểm tra trùng ghế trên cùng chuyến (trừ trường hợp em bé ngồi cùng người lớn)
        String seatCode = request.getSeatCode() != null ? request.getSeatCode().trim().toUpperCase() : "";
        boolean isInfant = request.getTransportType() == TransportType.AIR
                && "INFANT".equalsIgnoreCase(request.getPassengerType());

        if (!seatCode.isEmpty() && !isInfant) {
            List<String> occupied = getOccupiedSeats(
                    request.getTransportType(),
                    request.getVehicleName().trim(),
                    request.getDepartureLocation().trim(),
                    request.getArrivalLocation().trim(),
                    request.getDepartureTime()
            );
            if (occupied.stream().anyMatch(s -> s.equalsIgnoreCase(seatCode))) {
                throw new IllegalStateException("Ghế " + seatCode + " trên chuyến này vừa có người đặt. Vui lòng chọn ghế khác.");
            }
        }

        // 3. Tính toán cước phí và phụ thu qua Strategy
        FareCalculationResult fare = strategy.calculateFare(request);

        // 4. Khởi tạo đối tượng Booking
        Booking booking = new Booking();
        String prefix = request.getTransportType() == TransportType.AIR ? "AIR-" : "BUS-";
        String bookingCode = prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"))
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        booking.setBookingCode(bookingCode);
        booking.setUser(user);
        booking.setTransportType(request.getTransportType());
        booking.setVehicleName(request.getVehicleName().trim());
        booking.setDepartureLocation(request.getDepartureLocation().trim());
        booking.setArrivalLocation(request.getArrivalLocation().trim());
        booking.setDepartureTime(request.getDepartureTime());
        booking.setSeatCode(isInfant ? "INFANT" : (seatCode.isEmpty() ? "Tự động" : seatCode));
        booking.setSeatClass(request.getSeatClass() != null ? request.getSeatClass().trim() : "Tiêu chuẩn");

        booking.setPassengerName(request.getPassengerName().trim());
        booking.setPassengerIdCard(request.getPassengerIdCard().trim());
        booking.setPassengerPhone(request.getPassengerPhone().trim());

        booking.setPassengerType(request.getPassengerType() != null ? request.getPassengerType() : "ADULT");
        booking.setPickupPoint(request.getPickupPoint());
        booking.setDropoffPoint(request.getDropoffPoint());
        booking.setExtraBaggageKg(request.getExtraBaggageKg() != null ? request.getExtraBaggageKg() : 0);

        booking.setBasePrice(fare.getBasePrice());
        booking.setExtraFee(fare.getExtraFee());
        booking.setTotalAmount(fare.getTotalAmount());
        booking.setNote(request.getNote());

        // 5. Kích hoạt State Machine ở trạng thái CREATED (giữ chỗ 15 phút)
        return stateMachine.initializeBooking(booking);
    }

    public List<String> getOccupiedSeats(TransportType type, String vehicleName,
                                         String departure, String arrival, LocalDateTime departureTime) {
        if (type == null || vehicleName == null || departure == null || arrival == null || departureTime == null) {
            return List.of();
        }
        return bookingRepository.findOccupiedSeats(
                type, vehicleName, departure, arrival, departureTime, ReservationStatus.ACTIVE
        );
    }

    @Transactional
    public void expireOverdueHolds() {
        List<Booking> expired = bookingRepository.findExpiredCreatedBookings(LocalDateTime.now());
        for (Booking b : expired) {
            stateMachine.expireIfOverdue(b);
        }
    }

    @Transactional
    public Booking getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn đặt vé ID: " + id));
        stateMachine.expireIfOverdue(booking);
        return booking;
    }

    @Transactional
    public Booking lookupPublicBooking(String bookingCode, String phone) {
        expireOverdueHolds();
        if (bookingCode == null || bookingCode.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã đặt vé và Số điện thoại hành khách.");
        }
        return bookingRepository.findByBookingCodeIgnoreCaseAndPassengerPhone(bookingCode.trim(), phone.trim())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vé khớp với mã '" + bookingCode.trim() + "' và SĐT '" + phone.trim() + "'."));
    }

    @Transactional
    public List<Booking> getBookingsForUser(User user) {
        expireOverdueHolds();
        if (user.getRole() == RoleType.ROLE_ADMIN || user.getRole() == RoleType.ROLE_STAFF) {
            return bookingRepository.findAllByOrderByCreatedAtDesc();
        }
        return bookingRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional
    public List<Booking> getAllBookings() {
        expireOverdueHolds();
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public List<Booking> searchBookings(String keyword) {
        expireOverdueHolds();
        if (keyword == null || keyword.isBlank()) {
            return bookingRepository.findAllByOrderByCreatedAtDesc();
        }
        return bookingRepository.searchBookings(keyword.trim());
    }

    @Transactional(rollbackFor = Exception.class)
    public Booking payBooking(Long id, String paymentMethod, User user) {
        Booking booking = getBookingById(id);
        boolean isGuestBooking = booking.getUser() == null;
        boolean isPrivileged = user != null && (user.getRole() == RoleType.ROLE_ADMIN || user.getRole() == RoleType.ROLE_STAFF);
        boolean isOwner = user != null && booking.getUser() != null && booking.getUser().getId().equals(user.getId());
        if (!isGuestBooking && !isPrivileged && !isOwner) {
            throw new AccessDeniedException("Bạn không thể thanh toán đơn của người khác.");
        }
        booking.setPaymentMethod(paymentMethod != null ? paymentMethod : "VNPAY");
        return stateMachine.confirm(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public Booking checkInBooking(Long id, User staff) {
        if (staff == null || (staff.getRole() != RoleType.ROLE_STAFF && staff.getRole() != RoleType.ROLE_ADMIN)) {
            throw new AccessDeniedException("Chỉ nhân viên quầy vé hoặc quản trị viên mới được phép làm thủ tục soát vé.");
        }
        Booking booking = getBookingById(id);
        return stateMachine.checkIn(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long id, User user, String reason) {
        Booking booking = getBookingById(id);
        boolean isAdminOrStaff = user != null && (user.getRole() == RoleType.ROLE_ADMIN || user.getRole() == RoleType.ROLE_STAFF);
        boolean isOwner = user != null && booking.getUser() != null && booking.getUser().getId().equals(user.getId());
        if (!isAdminOrStaff && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền hủy đơn của người khác.");
        }
        stateMachine.cancel(booking, reason != null ? reason : "Hủy theo yêu cầu");
    }

    public BigDecimal getTotalRevenue() {
        return bookingRepository.calculateTotalRevenue();
    }
}

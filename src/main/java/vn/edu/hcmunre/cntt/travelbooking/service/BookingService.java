package vn.edu.hcmunre.cntt.travelbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
        // 1. Thẩm định qua Strategy Pattern cho 2 loại vé (Máy bay & Xe khách)
        TicketBookingStrategy strategy = strategyFactory.getStrategy(request.getTransportType());
        strategy.validateBooking(request);

        // 2. Tính toán cước phí và phụ thu qua Strategy
        FareCalculationResult fare = strategy.calculateFare(request);

        // 3. Khởi tạo đối tượng Booking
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
        booking.setSeatCode(request.getSeatCode() != null ? request.getSeatCode().trim() : "Tự động");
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

        // 4. Kích hoạt State Machine ở trạng thái CREATED
        return stateMachine.initializeBooking(booking);
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn đặt vé ID: " + id));
    }

    public List<Booking> getBookingsForUser(User user) {
        if (user.getRole() == RoleType.ROLE_ADMIN) {
            return bookingRepository.findAllByOrderByCreatedAtDesc();
        }
        return bookingRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(rollbackFor = Exception.class)
    public Booking payBooking(Long id, String paymentMethod, User user) {
        Booking booking = getBookingById(id);
        if (user.getRole() != RoleType.ROLE_ADMIN && !booking.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không thể thanh toán đơn của người khác.");
        }
        booking.setPaymentMethod(paymentMethod != null ? paymentMethod : "VNPAY");
        return stateMachine.confirm(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long id, User user, String reason) {
        Booking booking = getBookingById(id);
        if (user.getRole() != RoleType.ROLE_ADMIN && !booking.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không có quyền hủy đơn của người khác.");
        }
        stateMachine.cancel(booking, reason != null ? reason : "Hủy theo yêu cầu");
    }

    public BigDecimal getTotalRevenue() {
        return bookingRepository.calculateTotalRevenue();
    }
}

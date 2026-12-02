package vn.edu.hcmunre.cntt.travelbooking.service.statemachine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("TC_STATE: Unit Test Vòng Đời Trạng Thái Đơn Đặt Vé (BookingStateMachine)")
class BookingStateMachineTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingStateMachine stateMachine;

    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = new Booking();
        booking.setId(100L);
        booking.setBookingCode("AIR-261116-TEST");
        booking.setTransportType(TransportType.AIR);
        booking.setBasePrice(new BigDecimal("1500000"));
        booking.setTotalAmount(new BigDecimal("1620000"));
        booking.setStatus(ReservationStatus.CREATED);

        lenient().when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Khởi tạo đơn đặt vé: Trạng thái ban đầu bắt buộc là CREATED")
    void testInitializeBooking() {
        Booking initialized = stateMachine.initializeBooking(booking);
        assertEquals(ReservationStatus.CREATED, initialized.getStatus());
        assertNotNull(initialized.getCreatedAt());
    }

    @Test
    @DisplayName("Chuyển trạng thái: CREATED -> CONFIRMED khi thanh toán thành công")
    void testConfirmBookingSuccess() {
        Booking confirmed = stateMachine.confirm(booking);
        assertEquals(ReservationStatus.CONFIRMED, confirmed.getStatus());
    }

    @Test
    @DisplayName("Chuyển trạng thái bất hợp lệ: Từ CANCELLED không thể CONFIRMED")
    void testConfirmCancelledBookingThrowsException() {
        booking.setStatus(ReservationStatus.CANCELLED);
        assertThrows(IllegalStateException.class, () -> stateMachine.confirm(booking));
    }

    @Test
    @DisplayName("Hủy đơn đặt vé: Chuyển sang CANCELLED và ghi nhận lý do")
    void testCancelBookingSuccess() {
        Booking cancelled = stateMachine.cancel(booking, "Khách hàng thay đổi lịch trình");
        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
        assertTrue(cancelled.getNote().contains("Khách hàng thay đổi lịch trình"));
    }

    @Test
    @DisplayName("Không được phép hủy đơn đã ở trạng thái CANCELLED")
    void testCancelAlreadyCancelledBookingThrowsException() {
        booking.setStatus(ReservationStatus.CANCELLED);
        assertThrows(IllegalStateException.class, () -> stateMachine.cancel(booking, "Hủy lần 2"));
    }

    @Test
    @DisplayName("Chuyển trạng thái: CONFIRMED -> CHECKED_IN khi nhân viên soát vé")
    void testCheckInBookingSuccess() {
        booking.setStatus(ReservationStatus.CONFIRMED);
        Booking checkedIn = stateMachine.checkIn(booking);
        assertEquals(ReservationStatus.CHECKED_IN, checkedIn.getStatus());
        assertNotNull(checkedIn.getCheckedInAt());
    }
}

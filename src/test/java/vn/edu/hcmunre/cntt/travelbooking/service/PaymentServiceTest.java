package vn.edu.hcmunre.cntt.travelbooking.service;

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
import vn.edu.hcmunre.cntt.travelbooking.constant.RoleType;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.PaymentRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.Ticket;
import vn.edu.hcmunre.cntt.travelbooking.entity.TransDetail;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.TransDetailRepository;
import vn.edu.hcmunre.cntt.travelbooking.service.statemachine.BookingStateMachine;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("TC_PAYMENT: Unit Test Workflow 3 - Thanh Toán, TransDetail & Hoàn Ghế")
class PaymentServiceTest {

    @Mock
    private BookingService bookingService;

    @Mock
    private BookingStateMachine stateMachine;

    @Mock
    private TransDetailRepository transDetailRepository;

    @Mock
    private ScheduleCatalogService scheduleCatalogService;

    @InjectMocks
    private PaymentService paymentService;

    private User traveler;
    private Ticket ticket;
    private Booking booking;

    @BeforeEach
    void setUp() {
        traveler = new User();
        traveler.setId(1L);
        traveler.setUsername("traveler");
        traveler.setRole(RoleType.ROLE_TRAVELER);

        ticket = new Ticket();
        ticket.setId(5L);
        ticket.setTripCode("VN210");
        ticket.setTotalSeats(24);
        ticket.setAvailableSeats(23);

        booking = new Booking();
        booking.setId(10L);
        booking.setBookingCode("AIR-261203-TEST");
        booking.setUser(traveler);
        booking.setTicket(ticket);
        booking.setTransportType(TransportType.AIR);
        booking.setTotalAmount(new BigDecimal("1970000"));
        booking.setStatus(ReservationStatus.CREATED);

        when(bookingService.getBookingById(10L)).thenReturn(booking);
        when(transDetailRepository.save(any(TransDetail.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Thanh toán thành công: State Machine chuyển CONFIRMED & lưu TransDetail SUCCESS")
    void testProcessPaymentSuccess() {
        when(stateMachine.confirm(booking)).thenAnswer(inv -> {
            booking.setStatus(ReservationStatus.CONFIRMED);
            return booking;
        });

        PaymentRequestDTO req = new PaymentRequestDTO(10L, "VNPAY", false);
        PaymentService.PaymentResult res = paymentService.processPayment(req, traveler);

        assertTrue(res.success());
        assertEquals(ReservationStatus.CONFIRMED, res.booking().getStatus());
        assertEquals("SUCCESS", res.transDetail().getStatus());
        assertTrue(res.transDetail().getTransactionCode().startsWith("TXN-"));
        verify(scheduleCatalogService, never()).releaseSeat(any());
    }

    @Test
    @DisplayName("Thanh toán thất bại: Lưu TransDetail FAILED, State Machine CANCELLED & hoàn ghế về Ticket")
    void testProcessPaymentFailureReleasesSeat() {
        when(stateMachine.cancel(eq(booking), anyString())).thenAnswer(inv -> {
            booking.setStatus(ReservationStatus.CANCELLED);
            return booking;
        });

        PaymentRequestDTO req = new PaymentRequestDTO(10L, "MOMO", true);
        PaymentService.PaymentResult res = paymentService.processPayment(req, traveler);

        assertFalse(res.success());
        assertEquals(ReservationStatus.CANCELLED, res.booking().getStatus());
        assertEquals("FAILED", res.transDetail().getStatus());
        verify(scheduleCatalogService, times(1)).releaseSeat(ticket);
    }
}

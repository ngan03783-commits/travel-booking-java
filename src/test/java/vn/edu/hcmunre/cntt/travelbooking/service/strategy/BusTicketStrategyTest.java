package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC_BUS: Unit Test cho Tầng Nghiệp Vụ Vé Xe Khách (BusTicketStrategy)")
class BusTicketStrategyTest {

    private BusTicketStrategy busTicketStrategy;

    @BeforeEach
    void setUp() {
        busTicketStrategy = new BusTicketStrategy();
    }

    private BookingRequestDTO createSampleBusRequest(LocalDateTime departureTime, int baggageKg) {
        BookingRequestDTO request = new BookingRequestDTO();
        request.setTransportType(TransportType.BUS);
        request.setVehicleName("Phương Trang FUTA Bus Lines (Limousine 34 Phòng)");
        request.setDepartureLocation("TP. Hồ Chí Minh");
        request.setArrivalLocation("Đà Lạt");
        request.setDepartureTime(departureTime);
        request.setSeatCode("B04");
        request.setSeatClass("Phòng VIP");
        request.setPassengerName("Nguyễn Văn An");
        request.setPassengerIdCard("079099001234");
        request.setPassengerPhone("0934567890");
        request.setPickupPoint("Bến xe Miền Đông mới");
        request.setDropoffPoint("Bến xe liên tỉnh Đà Lạt");
        request.setExtraBaggageKg(baggageKg);
        request.setBasePrice(new BigDecimal("300000")); // 300,000 VND
        return request;
    }

    @Test
    @DisplayName("Thẩm định giá vé ngày thường: Không phát sinh phụ thu cuối tuần")
    void testCalculateFareWeekday() {
        LocalDateTime wednesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(wednesday, 10); // <= 15kg không phụ thu hành lý

        FareCalculationResult result = busTicketStrategy.calculateFare(request);

        assertEquals(new BigDecimal("300000"), result.getBasePrice());
        assertEquals(BigDecimal.ZERO, result.getExtraFee());
        assertEquals(new BigDecimal("300000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Thẩm định phụ thu cuối tuần (10%) và hành lý quá tải (+50k)")
    void testCalculateFareWeekendAndExcessBaggage() {
        LocalDateTime sunday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.SUNDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(sunday, 20); // > 15kg -> +50,000 VND

        FareCalculationResult result = busTicketStrategy.calculateFare(request);

        // Phụ thu cuối tuần: 10% của 300,000 = 30,000
        // Hành lý quá tải: 50,000
        // Tổng phụ phí: 80,000
        assertEquals(new BigDecimal("80000"), result.getExtraFee());
        assertEquals(new BigDecimal("380000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Validation: Bắt buộc phải chọn vị trí ghế xe")
    void testValidateMissingSeat() {
        LocalDateTime wednesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(wednesday, 0);
        request.setSeatCode(null); // Không có mã ghế

        assertThrows(IllegalArgumentException.class, () -> {
            busTicketStrategy.validateBooking(request);
        });
    }

    @Test
    @DisplayName("Validation: Bắt buộc phải chọn điểm đón và điểm trả")
    void testValidateMissingPickupPoint() {
        LocalDateTime wednesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(wednesday, 0);
        request.setPickupPoint(""); // Rỗng

        assertThrows(IllegalArgumentException.class, () -> {
            busTicketStrategy.validateBooking(request);
        });
    }

    @Test
    @DisplayName("Validation: Từ chối khi điểm khởi hành trùng điểm đến")
    void testValidateSameDepartureAndArrivalThrowsException() {
        LocalDateTime wednesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(wednesday, 0);
        request.setArrivalLocation("TP. Hồ Chí Minh");

        assertThrows(IllegalArgumentException.class, () -> busTicketStrategy.validateBooking(request));
    }

    @Test
    @DisplayName("Validation: Từ chối hành lý xe khách vượt quá 30kg")
    void testValidateBusMaxLuggageThrowsException() {
        LocalDateTime wednesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(wednesday, 35);

        assertThrows(IllegalArgumentException.class, () -> busTicketStrategy.validateBooking(request));
    }

    @Test
    @DisplayName("Khứ hồi (Round-trip) xe khách ngày thường: 2 chiều giảm 5% (570.000)")
    void testCalculateFareBusRoundTripWeekday() {
        LocalDateTime tuesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.TUESDAY)).withHour(10);
        LocalDateTime thursday = tuesday.plusDays(2);
        BookingRequestDTO request = createSampleBusRequest(tuesday, 10);
        request.setRoundTrip(true);
        request.setReturnTime(thursday);

        FareCalculationResult result = busTicketStrategy.calculateFare(request);
        assertEquals(new BigDecimal("570000"), result.getBasePrice());
        assertEquals(BigDecimal.ZERO, result.getExtraFee());
        assertEquals(new BigDecimal("570000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Validation khứ hồi xe khách: Từ chối nếu giờ về sớm hơn giờ đi + 2 tiếng")
    void testValidateBusRoundTripInvalidReturnTime() {
        LocalDateTime wednesday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(10);
        BookingRequestDTO request = createSampleBusRequest(wednesday, 0);
        request.setRoundTrip(true);
        request.setReturnTime(wednesday.plusMinutes(45));

        assertThrows(IllegalArgumentException.class, () -> busTicketStrategy.validateBooking(request));
    }
}

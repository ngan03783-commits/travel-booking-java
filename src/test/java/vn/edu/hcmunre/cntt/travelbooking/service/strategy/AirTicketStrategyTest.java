package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC_AIR: Unit Test cho Tầng Nghiệp Vụ Vé Máy Bay (AirTicketStrategy)")
class AirTicketStrategyTest {

    private AirTicketStrategy airTicketStrategy;

    @BeforeEach
    void setUp() {
        airTicketStrategy = new AirTicketStrategy();
    }

    private BookingRequestDTO createSampleAirRequest(String passengerType, int baggageKg) {
        BookingRequestDTO request = new BookingRequestDTO();
        request.setTransportType(TransportType.AIR);
        request.setVehicleName("Vietnam Airlines (Boeing 787-9)");
        request.setDepartureLocation("TP. Hồ Chí Minh (SGN)");
        request.setArrivalLocation("Hà Nội (HAN)");
        request.setDepartureTime(LocalDateTime.now().plusDays(2));
        request.setPassengerName("Nguyễn Văn An");
        request.setPassengerIdCard("079099001234");
        request.setPassengerPhone("0934567890");
        request.setPassengerType(passengerType);
        request.setExtraBaggageKg(baggageKg);
        request.setBasePrice(new BigDecimal("1000000")); // 1,000,000 VND
        return request;
    }

    @Test
    @DisplayName("Thẩm định giá vé Người Lớn (ADULT): 100% giá gốc + Thuế sân bay 120k")
    void testCalculateFareForAdult() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 0);
        FareCalculationResult result = airTicketStrategy.calculateFare(request);

        assertEquals(new BigDecimal("1000000"), result.getBasePrice());
        assertEquals(new BigDecimal("120000"), result.getExtraFee()); // 120k airport tax
        assertEquals(new BigDecimal("1120000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Thẩm định giá vé Trẻ Em (CHILD): 75% giá gốc + Thuế sân bay")
    void testCalculateFareForChild() {
        BookingRequestDTO request = createSampleAirRequest("CHILD", 0);
        FareCalculationResult result = airTicketStrategy.calculateFare(request);

        assertEquals(new BigDecimal("750000"), result.getBasePrice());
        assertEquals(new BigDecimal("120000"), result.getExtraFee());
        assertEquals(new BigDecimal("870000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Thẩm định giá vé Em Bé (INFANT): 10% giá gốc + Thuế sân bay")
    void testCalculateFareForInfant() {
        BookingRequestDTO request = createSampleAirRequest("INFANT", 0);
        FareCalculationResult result = airTicketStrategy.calculateFare(request);

        assertEquals(new BigDecimal("100000"), result.getBasePrice());
        assertEquals(new BigDecimal("120000"), result.getExtraFee());
        assertEquals(new BigDecimal("220000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Thẩm định cộng thêm cước hành lý ký gửi: 150k cho mỗi 10kg")
    void testCalculateFareWithExtraBaggage() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 20); // 2 đơn vị 10kg -> 300,000 VND
        FareCalculationResult result = airTicketStrategy.calculateFare(request);

        // Thuế sân bay (120k) + Hành lý (300k) = 420k
        assertEquals(new BigDecimal("420000"), result.getExtraFee());
        assertEquals(new BigDecimal("1420000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Validation: Từ chối nếu họ tên không đầy đủ (chỉ 1 từ)")
    void testValidateInvalidPassengerName() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 0);
        request.setPassengerName("An"); // Chỉ 1 từ

        assertThrows(IllegalArgumentException.class, () -> {
            airTicketStrategy.validateBooking(request);
        });
    }

    @Test
    @DisplayName("Validation: Từ chối nếu thiếu CCCD / Hộ chiếu")
    void testValidateMissingIdCard() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 0);
        request.setPassengerIdCard(""); // Thiếu CCCD

        assertThrows(IllegalArgumentException.class, () -> {
            airTicketStrategy.validateBooking(request);
        });
    }

    @Test
    @DisplayName("Validation: Từ chối đặt vé máy bay sát giờ khởi hành (< 2 tiếng)")
    void testValidateTooCloseToDepartureThrowsException() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 0);
        request.setDepartureTime(LocalDateTime.now().plusMinutes(45));

        assertThrows(IllegalArgumentException.class, () -> airTicketStrategy.validateBooking(request));
    }

    @Test
    @DisplayName("Validation: Từ chối hành lý ký gửi vượt quá 40kg")
    void testValidateExceedMaxBaggageThrowsException() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 45);

        assertThrows(IllegalArgumentException.class, () -> airTicketStrategy.validateBooking(request));
    }

    @Test
    @DisplayName("Fare Rules & Delay Advisory: Kiểm tra tỷ lệ phí hủy theo hạng và cảnh báo khung giờ cao điểm")
    void testFareRulesAndDelayAdvisory() {
        assertEquals(new BigDecimal("0.10"), airTicketStrategy.getCancellationFeeRate("Business Flex"));
        assertEquals(new BigDecimal("0.20"), airTicketStrategy.getCancellationFeeRate("Economy Flex"));
        assertEquals(new BigDecimal("0.30"), airTicketStrategy.getCancellationFeeRate("Eco Standard"));

        String peakAdvisory = airTicketStrategy.getDelayAdvisory(LocalDateTime.now().withHour(19).withMinute(0));
        assertTrue(peakAdvisory.contains("Cảnh báo cao điểm"));
    }

    @Test
    @DisplayName("Khứ hồi (Round-trip) ADULT: 2 chiều giảm 5% (1.900.000) + Thuế sân bay 2 chiều (240.000)")
    void testCalculateFareRoundTrip() {
        BookingRequestDTO request = createSampleAirRequest("ADULT", 0);
        request.setRoundTrip(true);
        request.setReturnTime(request.getDepartureTime().plusDays(3));

        FareCalculationResult result = airTicketStrategy.calculateFare(request);
        assertEquals(new BigDecimal("1900000"), result.getBasePrice());
        assertEquals(new BigDecimal("240000"), result.getExtraFee());
        assertEquals(new BigDecimal("2140000"), result.getTotalAmount());
    }

    @Test
    @DisplayName("Validation khứ hồi: Từ chối nếu thiếu giờ về hoặc giờ về sớm hơn giờ đi + 4 tiếng")
    void testValidateRoundTripInvalidReturnTime() {
        BookingRequestDTO reqNoReturn = createSampleAirRequest("ADULT", 0);
        reqNoReturn.setRoundTrip(true);
        reqNoReturn.setReturnTime(null);
        assertThrows(IllegalArgumentException.class, () -> airTicketStrategy.validateBooking(reqNoReturn));

        BookingRequestDTO reqTooSoon = createSampleAirRequest("ADULT", 0);
        reqTooSoon.setRoundTrip(true);
        reqTooSoon.setReturnTime(reqTooSoon.getDepartureTime().plusHours(2));
        assertThrows(IllegalArgumentException.class, () -> airTicketStrategy.validateBooking(reqTooSoon));
    }
}

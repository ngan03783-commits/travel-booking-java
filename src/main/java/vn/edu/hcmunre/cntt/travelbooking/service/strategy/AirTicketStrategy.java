package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import org.springframework.stereotype.Component;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class AirTicketStrategy implements TicketBookingStrategy {

    public static final BigDecimal AIRPORT_TAX_AND_SECURITY = new BigDecimal("120000"); // 120,000 VND
    public static final BigDecimal BAGGAGE_UNIT_FEE = new BigDecimal("150000"); // 150,000 VND / 10kg

    @Override
    public boolean supports(TransportType transportType) {
        return TransportType.AIR == transportType;
    }

    @Override
    public void validateBooking(BookingRequestDTO request) {
        if (request.getTransportType() != TransportType.AIR) {
            throw new IllegalArgumentException("Đơn không thuộc loại Vé máy bay (Hàng không)");
        }

        // Rule 1: Passenger full name must have at least 2 words
        String name = request.getPassengerName() != null ? request.getPassengerName().trim() : "";
        if (!name.contains(" ") || name.length() < 4) {
            throw new IllegalArgumentException("Họ và tên hành khách đi máy bay phải đầy đủ Họ và Tên (tối thiểu 2 từ).");
        }

        // Rule 2: Passport/CCCD required
        String idCard = request.getPassengerIdCard();
        if (idCard == null || idCard.trim().length() < 8) {
            throw new IllegalArgumentException("Hành khách đi máy bay bắt buộc phải có số CCCD hoặc Hộ chiếu hợp lệ.");
        }

        // Rule 3: Departure time must be in the future
        if (request.getDepartureTime() == null || !request.getDepartureTime().isAfter(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("Giờ khởi hành chuyến bay phải ở trong tương lai.");
        }
    }

    @Override
    public FareCalculationResult calculateFare(BookingRequestDTO request) {
        BigDecimal base = request.getBasePrice();
        String type = request.getPassengerType() != null ? request.getPassengerType().toUpperCase() : "ADULT";

        BigDecimal multiplier;
        String typeDesc;
        switch (type) {
            case "CHILD":
                multiplier = new BigDecimal("0.75");
                typeDesc = "Trẻ em (2 - 12 tuổi): 75% giá vé";
                break;
            case "INFANT":
                multiplier = new BigDecimal("0.10");
                typeDesc = "Em bé (< 2 tuổi): 10% giá vé";
                break;
            case "ADULT":
            default:
                multiplier = BigDecimal.ONE;
                typeDesc = "Người lớn: 100% giá vé tiêu chuẩn";
                break;
        }

        BigDecimal adjustedBase = base.multiply(multiplier).setScale(0, RoundingMode.HALF_UP);

        // Baggage fee
        int baggageKg = request.getExtraBaggageKg() != null ? request.getExtraBaggageKg() : 0;
        int baggageUnits = (int) Math.ceil(baggageKg / 10.0);
        BigDecimal baggageCost = BAGGAGE_UNIT_FEE.multiply(BigDecimal.valueOf(baggageUnits));

        BigDecimal totalExtraFee = AIRPORT_TAX_AND_SECURITY.add(baggageCost);
        BigDecimal finalTotal = adjustedBase.add(totalExtraFee);

        FareCalculationResult result = new FareCalculationResult(adjustedBase, totalExtraFee, BigDecimal.ZERO, finalTotal);
        result.addFeeDetail(typeDesc + " = " + adjustedBase + " VNĐ");
        result.addFeeDetail("Thuế phi trường & An ninh = " + AIRPORT_TAX_AND_SECURITY + " VNĐ");
        if (baggageKg > 0) {
            result.addFeeDetail("Hành lý ký gửi mua thêm (" + baggageKg + "kg) = " + baggageCost + " VNĐ");
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "AirTicketStrategy (Hàng không - Vé máy bay)";
    }
}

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

        // Rule 3: Departure time must be at least 2 hours in the future
        if (request.getDepartureTime() == null || !request.getDepartureTime().isAfter(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("Giờ khởi hành chuyến bay phải ở trong tương lai.");
        }
        if (request.getDepartureTime().isBefore(java.time.LocalDateTime.now().plusHours(2))) {
            throw new IllegalArgumentException("Vé máy bay phải được đặt trước giờ khởi hành tối thiểu 2 tiếng.");
        }

        // Rule 4: Max checked baggage 40kg
        if (request.getExtraBaggageKg() != null && request.getExtraBaggageKg() > 40) {
            throw new IllegalArgumentException("Hành lý ký gửi hàng không không được vượt quá 40kg/hành khách.");
        }

        // Rule 5: Round-trip validation
        if (request.isRoundTrip()) {
            if (request.getReturnTime() == null) {
                throw new IllegalArgumentException("Vui lòng chọn ngày giờ khởi hành chặng về cho vé khứ hồi.");
            }
            if (request.getReturnTime().isBefore(request.getDepartureTime().plusHours(4))) {
                throw new IllegalArgumentException("Giờ bay chặng về phải sau giờ bay chặng đi tối thiểu 4 tiếng.");
            }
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
        BigDecimal airportTax = AIRPORT_TAX_AND_SECURITY;

        if (request.isRoundTrip()) {
            adjustedBase = adjustedBase.multiply(new BigDecimal("2"))
                    .multiply(new BigDecimal("0.95"))
                    .setScale(0, RoundingMode.HALF_UP);
            airportTax = AIRPORT_TAX_AND_SECURITY.multiply(BigDecimal.valueOf(2));
            baggageCost = baggageCost.multiply(BigDecimal.valueOf(2));
        }

        BigDecimal totalExtraFee = airportTax.add(baggageCost);
        BigDecimal finalTotal = adjustedBase.add(totalExtraFee);

        FareCalculationResult result = new FareCalculationResult(adjustedBase, totalExtraFee, BigDecimal.ZERO, finalTotal);
        if (request.isRoundTrip()) {
            result.addFeeDetail("Vé khứ hồi (2 chiều, ưu đãi giảm 5%): " + typeDesc + " = " + adjustedBase + " VNĐ");
            result.addFeeDetail("Thuế phi trường & An ninh (2 chiều) = " + airportTax + " VNĐ");
        } else {
            result.addFeeDetail(typeDesc + " = " + adjustedBase + " VNĐ");
            result.addFeeDetail("Thuế phi trường & An ninh = " + airportTax + " VNĐ");
        }
        if (baggageKg > 0) {
            result.addFeeDetail("Hành lý ký gửi mua thêm (" + baggageKg + "kg" + (request.isRoundTrip() ? " x 2 chiều" : "") + ") = " + baggageCost + " VNĐ");
        }
        BigDecimal cancelRate = getCancellationFeeRate(request.getSeatClass());
        result.addFeeDetail("Phí hủy/đổi vé theo hạng (" + (cancelRate.multiply(new BigDecimal("100")).intValue()) + "%)");
        result.addFeeDetail(getDelayAdvisory(request.getDepartureTime()));
        return result;
    }

    public BigDecimal getCancellationFeeRate(String seatClass) {
        if (seatClass == null) {
            return new BigDecimal("0.30");
        }
        String upper = seatClass.toUpperCase();
        if (upper.contains("BUSINESS")) {
            return new BigDecimal("0.10");
        }
        if (upper.contains("FLEX")) {
            return new BigDecimal("0.20");
        }
        return new BigDecimal("0.30");
    }

    public String getDelayAdvisory(java.time.LocalDateTime departureTime) {
        if (departureTime != null && departureTime.getHour() >= 17 && departureTime.getHour() <= 21) {
            return "Cảnh báo cao điểm: Chuyến bay khung giờ chiều tối có khả năng delay 15–30 phút.";
        }
        return "Lịch bay ổn định, ít nguy cơ trễ chuyến.";
    }

    @Override
    public String getStrategyName() {
        return "AirTicketStrategy (Hàng không - Vé máy bay)";
    }
}

package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import org.springframework.stereotype.Component;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDateTime;

@Component
public class BusTicketStrategy implements TicketBookingStrategy {

    public static final BigDecimal BUS_OVERWEIGHT_LUGGAGE_FEE = new BigDecimal("50000"); // 50,000 VND

    @Override
    public boolean supports(TransportType transportType) {
        return TransportType.BUS == transportType;
    }

    @Override
    public void validateBooking(BookingRequestDTO request) {
        if (request.getTransportType() != TransportType.BUS) {
            throw new IllegalArgumentException("Đơn không thuộc loại Vé xe khách");
        }

        // Rule 1: Seat code required
        if (request.getSeatCode() == null || request.getSeatCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn vị trí ghế/giường xe khách.");
        }

        // Rule 2: Pickup and Dropoff required
        if (request.getPickupPoint() == null || request.getPickupPoint().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn điểm đón của tuyến xe.");
        }
        if (request.getDropoffPoint() == null || request.getDropoffPoint().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn điểm trả của tuyến xe.");
        }

        // Rule 3: Departure time must be in the future
        if (request.getDepartureTime() == null || !request.getDepartureTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Giờ khởi hành chuyến xe phải ở trong tương lai.");
        }
    }

    @Override
    public FareCalculationResult calculateFare(BookingRequestDTO request) {
        BigDecimal base = request.getBasePrice();
        BigDecimal extraFee = BigDecimal.ZERO;
        FareCalculationResult result = new FareCalculationResult();
        result.setBasePrice(base);
        result.addFeeDetail("Giá vé gốc tuyến xe khách: " + base + " VNĐ");

        // Weekend surcharge (Friday, Saturday, Sunday)
        if (request.getDepartureTime() != null) {
            DayOfWeek dow = request.getDepartureTime().getDayOfWeek();
            boolean isWeekend = (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY || dow == DayOfWeek.FRIDAY);
            if (isWeekend) {
                BigDecimal weekendSurcharge = base.multiply(new BigDecimal("0.10")).setScale(0, RoundingMode.HALF_UP);
                extraFee = extraFee.add(weekendSurcharge);
                result.addFeeDetail("Phụ thu cuối tuần cao điểm (10%): +" + weekendSurcharge + " VNĐ");
            }
        }

        // Luggage > 15kg
        int extraKg = request.getExtraBaggageKg() != null ? request.getExtraBaggageKg() : 0;
        if (extraKg > 15) {
            extraFee = extraFee.add(BUS_OVERWEIGHT_LUGGAGE_FEE);
            result.addFeeDetail("Phí hành lý cồng kềnh (> 15kg): +" + BUS_OVERWEIGHT_LUGGAGE_FEE + " VNĐ");
        }

        result.setExtraFee(extraFee);
        result.setTotalAmount(base.add(extraFee));
        return result;
    }

    @Override
    public String getStrategyName() {
        return "BusTicketStrategy (Đường bộ - Vé xe khách)";
    }
}

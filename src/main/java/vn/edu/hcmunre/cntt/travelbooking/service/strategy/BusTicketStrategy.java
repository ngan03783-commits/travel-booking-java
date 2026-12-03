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

        // Rule 4: Departure and arrival must differ
        if (request.getDepartureLocation() != null && request.getArrivalLocation() != null
                && request.getDepartureLocation().trim().equalsIgnoreCase(request.getArrivalLocation().trim())) {
            throw new IllegalArgumentException("Điểm khởi hành và điểm đến của tuyến xe không được trùng nhau.");
        }

        // Rule 5: Max bus luggage 30kg
        if (request.getExtraBaggageKg() != null && request.getExtraBaggageKg() > 30) {
            throw new IllegalArgumentException("Hành lý xe khách không được vượt quá 30kg/hành khách.");
        }

        // Rule 6: Round-trip validation
        if (request.isRoundTrip()) {
            if (request.getReturnTime() == null) {
                throw new IllegalArgumentException("Vui lòng chọn ngày giờ khởi hành chặng về cho vé khứ hồi.");
            }
            if (request.getReturnTime().isBefore(request.getDepartureTime().plusHours(2))) {
                throw new IllegalArgumentException("Giờ xe chạy chặng về phải sau giờ khởi hành chặng đi tối thiểu 2 tiếng.");
            }
        }
    }

    @Override
    public FareCalculationResult calculateFare(BookingRequestDTO request) {
        BigDecimal base = request.getBasePrice();
        BigDecimal extraFee = BigDecimal.ZERO;
        FareCalculationResult result = new FareCalculationResult();

        BigDecimal finalBase = base;
        if (request.isRoundTrip()) {
            finalBase = base.multiply(new BigDecimal("2"))
                    .multiply(new BigDecimal("0.95"))
                    .setScale(0, RoundingMode.HALF_UP);
            result.addFeeDetail("Giá vé khứ hồi (2 chiều, ưu đãi giảm 5%): " + finalBase + " VNĐ");
        } else {
            result.addFeeDetail("Giá vé gốc tuyến xe khách: " + finalBase + " VNĐ");
        }
        result.setBasePrice(finalBase);

        // Weekend surcharge (Friday, Saturday, Sunday) for outbound
        if (request.getDepartureTime() != null) {
            DayOfWeek dow = request.getDepartureTime().getDayOfWeek();
            boolean isWeekend = (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY || dow == DayOfWeek.FRIDAY);
            if (isWeekend) {
                BigDecimal weekendSurcharge = base.multiply(new BigDecimal("0.10")).setScale(0, RoundingMode.HALF_UP);
                extraFee = extraFee.add(weekendSurcharge);
                result.addFeeDetail("Phụ thu cuối tuần chiều đi (10%): +" + weekendSurcharge + " VNĐ");
            }
        }

        // Weekend surcharge for return leg if round-trip
        if (request.isRoundTrip() && request.getReturnTime() != null) {
            DayOfWeek retDow = request.getReturnTime().getDayOfWeek();
            boolean isRetWeekend = (retDow == DayOfWeek.SATURDAY || retDow == DayOfWeek.SUNDAY || retDow == DayOfWeek.FRIDAY);
            if (isRetWeekend) {
                BigDecimal retSurcharge = base.multiply(new BigDecimal("0.10")).setScale(0, RoundingMode.HALF_UP);
                extraFee = extraFee.add(retSurcharge);
                result.addFeeDetail("Phụ thu cuối tuần chiều về (10%): +" + retSurcharge + " VNĐ");
            }
        }

        // Luggage > 15kg
        int extraKg = request.getExtraBaggageKg() != null ? request.getExtraBaggageKg() : 0;
        if (extraKg > 15) {
            BigDecimal luggageFee = request.isRoundTrip()
                    ? BUS_OVERWEIGHT_LUGGAGE_FEE.multiply(BigDecimal.valueOf(2))
                    : BUS_OVERWEIGHT_LUGGAGE_FEE;
            extraFee = extraFee.add(luggageFee);
            result.addFeeDetail("Phí hành lý cồng kềnh (> 15kg" + (request.isRoundTrip() ? " x 2 chiều" : "") + "): +" + luggageFee + " VNĐ");
        }

        result.setExtraFee(extraFee);
        result.setTotalAmount(finalBase.add(extraFee));
        return result;
    }

    @Override
    public String getStrategyName() {
        return "BusTicketStrategy (Đường bộ - Vé xe khách)";
    }
}

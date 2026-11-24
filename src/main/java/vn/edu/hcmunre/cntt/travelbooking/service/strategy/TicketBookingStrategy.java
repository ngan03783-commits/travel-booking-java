package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.BookingRequestDTO;

public interface TicketBookingStrategy {

    boolean supports(TransportType transportType);

    void validateBooking(BookingRequestDTO request);

    FareCalculationResult calculateFare(BookingRequestDTO request);

    String getStrategyName();
}

package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;

import java.util.List;

@Component
public class TicketStrategyFactory {

    private final List<TicketBookingStrategy> strategies;

    @Autowired
    public TicketStrategyFactory(List<TicketBookingStrategy> strategies) {
        this.strategies = strategies;
    }

    public TicketBookingStrategy getStrategy(TransportType transportType) {
        return strategies.stream()
                .filter(s -> s.supports(transportType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chiến lược xử lý nghiệp vụ cho loại phương tiện: " + transportType));
    }
}

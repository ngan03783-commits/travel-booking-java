package vn.edu.hcmunre.cntt.travelbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.dto.TicketFormDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Ticket;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;
import vn.edu.hcmunre.cntt.travelbooking.repository.TicketRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Danh mục kho vé & lịch trình chuyến bay / xe khách đọc từ bảng tickets (SQL Server / H2),
 * kết hợp tính số ghế trống theo thời gian thực và quản lý xuất/hoàn ghế.
 */
@Service
public class ScheduleCatalogService {

    public static class TripOption {
        private final Long ticketId;
        private final String tripId;
        private final TransportType transportType;
        private final String vehicleName;
        private final String operatorCode;
        private final String departureLocation;
        private final String arrivalLocation;
        private final LocalDateTime departureTime;
        private final String durationText;
        private final String seatClass;
        private final BigDecimal basePrice;
        private final String pickupPoint;
        private final String dropoffPoint;
        private final int totalSeats;
        private int availableSeats;
        private final String statusNote;

        public TripOption(Long ticketId, String tripId, TransportType transportType, String vehicleName,
                          String operatorCode, String departureLocation, String arrivalLocation,
                          LocalDateTime departureTime, String durationText, String seatClass,
                          BigDecimal basePrice, String pickupPoint, String dropoffPoint,
                          int totalSeats, int availableSeats, String statusNote) {
            this.ticketId = ticketId;
            this.tripId = tripId;
            this.transportType = transportType;
            this.vehicleName = vehicleName;
            this.operatorCode = operatorCode;
            this.departureLocation = departureLocation;
            this.arrivalLocation = arrivalLocation;
            this.departureTime = departureTime;
            this.durationText = durationText;
            this.seatClass = seatClass;
            this.basePrice = basePrice;
            this.pickupPoint = pickupPoint;
            this.dropoffPoint = dropoffPoint;
            this.totalSeats = totalSeats;
            this.availableSeats = availableSeats;
            this.statusNote = statusNote;
        }

        public Long getTicketId() { return ticketId; }
        public String getTripId() { return tripId; }
        public TransportType getTransportType() { return transportType; }
        public String getVehicleName() { return vehicleName; }
        public String getOperatorCode() { return operatorCode; }
        public String getDepartureLocation() { return departureLocation; }
        public String getArrivalLocation() { return arrivalLocation; }
        public LocalDateTime getDepartureTime() { return departureTime; }
        public String getDurationText() { return durationText; }
        public String getSeatClass() { return seatClass; }
        public BigDecimal getBasePrice() { return basePrice; }
        public String getPickupPoint() { return pickupPoint; }
        public String getDropoffPoint() { return dropoffPoint; }
        public int getTotalSeats() { return totalSeats; }
        public int getAvailableSeats() { return availableSeats; }
        public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
        public String getStatusNote() { return statusNote; }
    }

    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;

    @Autowired
    public ScheduleCatalogService(TicketRepository ticketRepository, BookingRepository bookingRepository) {
        this.ticketRepository = ticketRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<TripOption> getAllUpcomingTrips() {
        List<Ticket> tickets = ticketRepository.findByActiveTrueOrderByDepartureTimeAsc();
        return tickets.stream().map(t -> {
            List<String> occupied = bookingRepository.findOccupiedSeats(
                    t.getTransportType(), t.getVehicleName(),
                    t.getDepartureLocation(), t.getArrivalLocation(),
                    t.getDepartureTime(), ReservationStatus.ACTIVE
            );
            int realAvailable = Math.max(0, Math.min(t.getAvailableSeats(), t.getTotalSeats() - occupied.size()));
            return new TripOption(
                    t.getId(), t.getTripCode(), t.getTransportType(), t.getVehicleName(),
                    t.getOperatorCode(), t.getDepartureLocation(), t.getArrivalLocation(),
                    t.getDepartureTime(), t.getDurationText(), t.getSeatClass(),
                    t.getBasePrice(), t.getPickupPoint(), t.getDropoffPoint(),
                    t.getTotalSeats(), realAvailable, t.getStatusNote()
            );
        }).toList();
    }

    public List<TripOption> searchTrips(TransportType type, String departure, String arrival, LocalDate date) {
        return getAllUpcomingTrips().stream()
                .filter(t -> type == null || t.getTransportType() == type)
                .filter(t -> departure == null || departure.isBlank()
                        || t.getDepartureLocation().toLowerCase().contains(departure.trim().toLowerCase()))
                .filter(t -> arrival == null || arrival.isBlank()
                        || t.getArrivalLocation().toLowerCase().contains(arrival.trim().toLowerCase()))
                .filter(t -> date == null || t.getDepartureTime().toLocalDate().equals(date))
                .toList();
    }

    public TripOption findById(String tripId) {
        if (tripId == null) return null;
        return getAllUpcomingTrips().stream()
                .filter(t -> t.getTripId().equalsIgnoreCase(tripId.trim()))
                .findFirst()
                .orElse(null);
    }

    private String normalizeLocationName(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("\\s*\\([^)]*\\)", "").trim();
    }

    public List<String> getAvailableDepartureLocations() {
        return getAllUpcomingTrips().stream()
                .map(t -> normalizeLocationName(t.getDepartureLocation()))
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> getAvailableArrivalLocations() {
        return getAllUpcomingTrips().stream()
                .map(t -> normalizeLocationName(t.getArrivalLocation()))
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAllByOrderByDepartureTimeAsc();
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vé/chuyến ID: " + id));
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket saveTicket(TicketFormDTO dto) {
        Ticket ticket;
        if (dto.getId() != null) {
            ticket = getTicketById(dto.getId());
        } else {
            if (ticketRepository.findByTripCodeIgnoreCase(dto.getTripCode().trim()).isPresent()) {
                throw new IllegalArgumentException("Mã chuyến '" + dto.getTripCode().trim() + "' đã tồn tại trong kho vé.");
            }
            ticket = new Ticket();
            ticket.setAvailableSeats(dto.getTotalSeats());
        }

        ticket.setTripCode(dto.getTripCode().trim().toUpperCase());
        ticket.setTransportType(dto.getTransportType());
        ticket.setVehicleName(dto.getVehicleName().trim());
        ticket.setOperatorCode(dto.getOperatorCode() != null ? dto.getOperatorCode().trim().toUpperCase() : "");
        ticket.setDepartureLocation(dto.getDepartureLocation().trim());
        ticket.setArrivalLocation(dto.getArrivalLocation().trim());
        ticket.setDepartureTime(dto.getDepartureTime());
        ticket.setDurationText(dto.getDurationText() != null ? dto.getDurationText().trim() : "");
        ticket.setSeatClass(dto.getSeatClass() != null ? dto.getSeatClass().trim() : "Tiêu chuẩn");
        ticket.setBasePrice(dto.getBasePrice());
        ticket.setPickupPoint(dto.getPickupPoint());
        ticket.setDropoffPoint(dto.getDropoffPoint());
        ticket.setTotalSeats(dto.getTotalSeats());
        if (ticket.getAvailableSeats() > dto.getTotalSeats()) {
            ticket.setAvailableSeats(dto.getTotalSeats());
        }
        if (dto.getStatusNote() != null && !dto.getStatusNote().isBlank()) {
            ticket.setStatusNote(dto.getStatusNote().trim());
        }
        return ticketRepository.save(ticket);
    }

    @Transactional(rollbackFor = Exception.class)
    public void toggleActive(Long id) {
        Ticket ticket = getTicketById(id);
        ticket.setActive(!ticket.isActive());
        ticket.setStatusNote(ticket.isActive() ? "Đang mở bán" : "Tạm ngưng bán");
        ticketRepository.save(ticket);
    }

    @Transactional(rollbackFor = Exception.class)
    public void decrementSeat(Ticket ticket) {
        if (ticket == null) return;
        if (ticket.getAvailableSeats() <= 0) {
            throw new IllegalStateException("Chuyến " + ticket.getTripCode() + " đã hết ghế trống.");
        }
        int next = ticket.getAvailableSeats() - 1;
        ticket.setAvailableSeats(next);
        if (next == 0) {
            ticket.setStatusNote("ĐÃ XUẤT HẾT VÉ");
        }
        ticketRepository.save(ticket);
    }

    @Transactional(rollbackFor = Exception.class)
    public void releaseSeat(Ticket ticket) {
        if (ticket == null) return;
        int next = Math.min(ticket.getTotalSeats(), ticket.getAvailableSeats() + 1);
        ticket.setAvailableSeats(next);
        if (next > 0 && "ĐÃ XUẤT HẾT VÉ".equals(ticket.getStatusNote())) {
            ticket.setStatusNote("Đang mở bán");
        }
        ticketRepository.save(ticket);
    }
}

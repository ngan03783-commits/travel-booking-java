package vn.edu.hcmunre.cntt.travelbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Danh mục lịch trình chuyến bay & chuyến xe thực tế để khách tìm kiếm, lọc theo tuyến/ngày
 * và kiểm tra số ghế trống theo thời gian thực từ bảng bookings.
 */
@Service
public class ScheduleCatalogService {

    public static class TripOption {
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

        public TripOption(String tripId, TransportType transportType, String vehicleName, String operatorCode,
                          String departureLocation, String arrivalLocation, LocalDateTime departureTime,
                          String durationText, String seatClass, BigDecimal basePrice,
                          String pickupPoint, String dropoffPoint, int totalSeats) {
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
            this.availableSeats = totalSeats;
        }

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
    }

    private final BookingRepository bookingRepository;

    @Autowired
    public ScheduleCatalogService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public List<TripOption> getAllUpcomingTrips() {
        LocalDate today = LocalDate.now();
        List<TripOption> list = new ArrayList<>();

        // --- CÁC CHUYẾN BAY NỘI ĐỊA ---
        list.add(new TripOption("VN210", TransportType.AIR, "Vietnam Airlines (Boeing 787-9 Dreamliner)", "VN",
                "TP. Hồ Chí Minh (SGN)", "Hà Nội (HAN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(8, 0)),
                "2g 05p", "Economy Flex", new BigDecimal("1850000"), null, null, 24));

        list.add(new TripOption("VJ152", TransportType.AIR, "Vietjet Air (Airbus A321neo)", "VJ",
                "TP. Hồ Chí Minh (SGN)", "Đà Nẵng (DAD)",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(10, 30)),
                "1g 20p", "Eco Standard", new BigDecimal("980000"), null, null, 24));

        list.add(new TripOption("QH242", TransportType.AIR, "Bamboo Airways (Airbus A320neo)", "QH",
                "Hà Nội (HAN)", "TP. Hồ Chí Minh (SGN)",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(14, 15)),
                "2g 10p", "Economy Smart", new BigDecimal("1620000"), null, null, 24));

        list.add(new TripOption("VN1264", TransportType.AIR, "Vietnam Airlines (Airbus A321)", "VN",
                "TP. Hồ Chí Minh (SGN)", "Phú Quốc (PQC)",
                LocalDateTime.of(today.plusDays(3), LocalTime.of(9, 45)),
                "1g 05p", "Business Flex", new BigDecimal("2450000"), null, null, 24));

        // --- CÁC CHUYẾN XE KHÁCH LIÊN TỈNH ---
        list.add(new TripOption("FUTA-DL01", TransportType.BUS, "Phương Trang FUTA Bus Lines (Limousine 34 Phòng)", "FUTA",
                "TP. Hồ Chí Minh", "Đà Lạt",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(23, 0)),
                "7g 00p", "Phòng VIP", new BigDecimal("310000"),
                "Bến xe Miền Đông mới - Quầy 12", "Bến xe liên tỉnh Đà Lạt", 16));

        list.add(new TripOption("TB-CT02", TransportType.BUS, "Thành Bưởi (Giường Nằm Cao Cấp 36 Chỗ)", "TB",
                "TP. Hồ Chí Minh", "Cần Thơ",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(7, 30)),
                "3g 30p", "Giường Nằm Tiêu Chuẩn", new BigDecimal("180000"),
                "Bến xe Miền Tây - Cổng B2", "Bến xe 91B Cần Thơ", 16));

        list.add(new TripOption("KS-NT03", TransportType.BUS, "Kumho Samco (Limousine Cabin Đôi 22 Phòng)", "KS",
                "TP. Hồ Chí Minh", "Nha Trang",
                LocalDateTime.of(today.plusDays(2), LocalTime.of(21, 30)),
                "8g 00p", "Cabin VIP Đơn", new BigDecimal("420000"),
                "292 Đinh Bộ Lĩnh, Bình Thạnh", "Bến xe phía Nam Nha Trang", 16));

        list.add(new TripOption("FUTA-VT04", TransportType.BUS, "Phương Trang FUTA Bus Lines (Ghế Ngồi Limousine)", "FUTA",
                "TP. Hồ Chí Minh", "Vũng Tàu",
                LocalDateTime.of(today.plusDays(1), LocalTime.of(8, 30)),
                "2g 15p", "Ghế Limousine", new BigDecimal("190000"),
                "Bến xe Miền Đông mới", "Bến xe Vũng Tàu", 16));

        for (TripOption t : list) {
            List<String> occupied = bookingRepository.findOccupiedSeats(
                    t.getTransportType(), t.getVehicleName(),
                    t.getDepartureLocation(), t.getArrivalLocation(),
                    t.getDepartureTime(), ReservationStatus.ACTIVE
            );
            t.setAvailableSeats(Math.max(0, t.getTotalSeats() - occupied.size()));
        }
        return list;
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
}

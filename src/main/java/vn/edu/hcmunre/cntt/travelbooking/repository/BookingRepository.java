package vn.edu.hcmunre.cntt.travelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCodeIgnoreCase(String bookingCode);

    Optional<Booking> findByBookingCodeIgnoreCaseAndPassengerPhone(String bookingCode, String passengerPhone);

    List<Booking> findByUserOrderByCreatedAtDesc(User user);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByTransportTypeOrderByCreatedAtDesc(TransportType transportType);

    long countByTransportType(TransportType transportType);

    long countByStatus(ReservationStatus status);

    @Query("""
           SELECT b.seatCode FROM Booking b
           WHERE b.transportType = :type
             AND LOWER(b.vehicleName) = LOWER(:vehicleName)
             AND LOWER(b.departureLocation) = LOWER(:departure)
             AND LOWER(b.arrivalLocation) = LOWER(:arrival)
             AND b.departureTime = :departureTime
             AND b.status IN :activeStatuses
             AND b.seatCode IS NOT NULL
           """)
    List<String> findOccupiedSeats(@Param("type") TransportType type,
                                   @Param("vehicleName") String vehicleName,
                                   @Param("departure") String departure,
                                   @Param("arrival") String arrival,
                                   @Param("departureTime") LocalDateTime departureTime,
                                   @Param("activeStatuses") Collection<ReservationStatus> activeStatuses);

    @Query("SELECT b FROM Booking b WHERE b.status = 'CREATED' AND b.expiresAt IS NOT NULL AND b.expiresAt < :now")
    List<Booking> findExpiredCreatedBookings(@Param("now") LocalDateTime now);

    @Query("""
           SELECT b FROM Booking b
           WHERE LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :kw, '%'))
              OR LOWER(b.passengerName) LIKE LOWER(CONCAT('%', :kw, '%'))
              OR b.passengerPhone LIKE CONCAT('%', :kw, '%')
              OR b.passengerIdCard LIKE CONCAT('%', :kw, '%')
           ORDER BY b.createdAt DESC
           """)
    List<Booking> searchBookings(@Param("kw") String keyword);

    @Query("""
           SELECT COALESCE(SUM(b.totalAmount - COALESCE(b.refundAmount, 0)), 0)
           FROM Booking b
           WHERE b.status IN ('CONFIRMED', 'CHECKED_IN')
              OR (b.status = 'CANCELLED' AND b.paidAt IS NOT NULL)
           """)
    BigDecimal calculateTotalRevenue();
}

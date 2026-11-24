package vn.edu.hcmunre.cntt.travelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCode(String bookingCode);

    List<Booking> findByUserOrderByCreatedAtDesc(User user);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByTransportTypeOrderByCreatedAtDesc(TransportType transportType);

    long countByTransportType(TransportType transportType);

    long countByStatus(ReservationStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status = 'CONFIRMED'")
    BigDecimal calculateTotalRevenue();
}

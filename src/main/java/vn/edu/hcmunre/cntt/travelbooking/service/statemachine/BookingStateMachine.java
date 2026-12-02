package vn.edu.hcmunre.cntt.travelbooking.service.statemachine;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class BookingStateMachine {

    public static final int HOLD_MINUTES = 15;

    private final BookingRepository bookingRepository;

    @Autowired
    public BookingStateMachine(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking initializeBooking(Booking booking) {
        LocalDateTime now = LocalDateTime.now();
        booking.setStatus(ReservationStatus.CREATED);
        booking.setCreatedAt(now);
        booking.setExpiresAt(now.plusMinutes(HOLD_MINUTES));
        booking.setRefundAmount(BigDecimal.ZERO);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking confirm(Booking booking) {
        if (booking.getStatus() != ReservationStatus.CREATED) {
            throw new IllegalStateException("Chỉ đơn ở trạng thái 'CREATED' (Giữ chỗ) mới có thể xác nhận thanh toán.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(now)) {
            booking.setStatus(ReservationStatus.EXPIRED);
            booking.setNote(appendNote(booking.getNote(), "Hết hạn giữ chỗ 15 phút"));
            bookingRepository.save(booking);
            throw new IllegalStateException("Đơn giữ chỗ đã quá hạn 15 phút. Vui lòng đặt lại vé mới.");
        }
        booking.setStatus(ReservationStatus.CONFIRMED);
        booking.setPaidAt(now);
        booking.setExpiresAt(null);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking checkIn(Booking booking) {
        if (booking.getStatus() != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Chỉ vé đã thanh toán (CONFIRMED) mới được làm thủ tục lên tàu/xe.");
        }
        booking.setStatus(ReservationStatus.CHECKED_IN);
        booking.setCheckedInAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancel(Booking booking, String reason) {
        if (booking.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Đơn đặt vé này đã bị hủy trước đó.");
        }
        if (booking.getStatus() == ReservationStatus.EXPIRED) {
            throw new IllegalStateException("Đơn giữ chỗ đã hết hạn, không cần hủy.");
        }
        if (booking.getStatus() == ReservationStatus.CHECKED_IN) {
            throw new IllegalStateException("Hành khách đã làm thủ tục lên tàu/xe, không thể hủy vé.");
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal refund = BigDecimal.ZERO;
        if (booking.getStatus() == ReservationStatus.CONFIRMED) {
            long hoursLeft = booking.getDepartureTime() != null
                    ? Duration.between(now, booking.getDepartureTime()).toHours()
                    : 0;
            BigDecimal rate = hoursLeft >= 24 ? new BigDecimal("0.70") : new BigDecimal("0.30");
            refund = booking.getTotalAmount().multiply(rate).setScale(0, RoundingMode.HALF_UP);
        }

        booking.setStatus(ReservationStatus.CANCELLED);
        booking.setCancelledAt(now);
        booking.setExpiresAt(null);
        booking.setRefundAmount(refund);
        if (reason != null && !reason.trim().isEmpty()) {
            booking.setNote(appendNote(booking.getNote(), reason.trim()));
        }
        return bookingRepository.save(booking);
    }

    @Transactional
    public void expireIfOverdue(Booking booking) {
        if (booking.getStatus() == ReservationStatus.CREATED
                && booking.getExpiresAt() != null
                && booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            booking.setStatus(ReservationStatus.EXPIRED);
            booking.setNote(appendNote(booking.getNote(), "Tự động hết hạn sau 15 phút giữ chỗ"));
            bookingRepository.save(booking);
        }
    }

    private String appendNote(String existing, String addition) {
        return (existing != null && !existing.isBlank()) ? existing + " | " + addition : addition;
    }
}

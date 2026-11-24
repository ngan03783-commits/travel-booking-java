package vn.edu.hcmunre.cntt.travelbooking.service.statemachine;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.repository.BookingRepository;

import java.time.LocalDateTime;

@Component
public class BookingStateMachine {

    private final BookingRepository bookingRepository;

    @Autowired
    public BookingStateMachine(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking initializeBooking(Booking booking) {
        booking.setStatus(ReservationStatus.CREATED);
        booking.setCreatedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking confirm(Booking booking) {
        if (booking.getStatus() != ReservationStatus.CREATED) {
            throw new IllegalStateException("Chỉ đơn ở trạng thái 'CREATED' (Giữ chỗ) mới có thể chuyển sang 'CONFIRMED'.");
        }
        booking.setStatus(ReservationStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancel(Booking booking, String reason) {
        if (booking.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Đơn đặt vé này đã bị hủy trước đó.");
        }
        booking.setStatus(ReservationStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            booking.setNote((booking.getNote() != null ? booking.getNote() + " | " : "") + reason);
        }
        return bookingRepository.save(booking);
    }
}

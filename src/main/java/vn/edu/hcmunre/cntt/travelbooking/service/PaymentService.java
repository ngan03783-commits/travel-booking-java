package vn.edu.hcmunre.cntt.travelbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmunre.cntt.travelbooking.dto.PaymentRequestDTO;
import vn.edu.hcmunre.cntt.travelbooking.entity.Booking;
import vn.edu.hcmunre.cntt.travelbooking.entity.TransDetail;
import vn.edu.hcmunre.cntt.travelbooking.entity.User;
import vn.edu.hcmunre.cntt.travelbooking.repository.TransDetailRepository;
import vn.edu.hcmunre.cntt.travelbooking.service.statemachine.BookingStateMachine;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Workflow 3: Xử lý thanh toán, ghi nhận lịch sử giao dịch (TransDetails),
 * cập nhật State Machine (CONFIRMED / CANCELLED) và hoàn trả ghế trống nếu thất bại.
 */
@Service
public class PaymentService {

    public record PaymentResult(boolean success, Booking booking, TransDetail transDetail, String message) {
    }

    private final BookingService bookingService;
    private final BookingStateMachine stateMachine;
    private final TransDetailRepository transDetailRepository;
    private final ScheduleCatalogService scheduleCatalogService;

    @Autowired
    public PaymentService(BookingService bookingService,
                          BookingStateMachine stateMachine,
                          TransDetailRepository transDetailRepository,
                          ScheduleCatalogService scheduleCatalogService) {
        this.bookingService = bookingService;
        this.stateMachine = stateMachine;
        this.transDetailRepository = transDetailRepository;
        this.scheduleCatalogService = scheduleCatalogService;
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentResult processPayment(PaymentRequestDTO request, User actor) {
        Booking booking = bookingService.getBookingById(request.getBookingId());

        boolean isPrivileged = actor != null && actor.getRole().isInternalStaff();
        boolean isOwner = actor != null && booking.getUser() != null && booking.getUser().getId().equals(actor.getId());
        boolean isGuest = booking.getUser() == null;
        if (!isGuest && !isPrivileged && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền thanh toán đơn của người khác.");
        }

        String method = (request.getPaymentMethod() != null && !request.getPaymentMethod().isBlank())
                ? request.getPaymentMethod().trim().toUpperCase()
                : "VNPAY";

        if (request.isSimulateFailure()) {
            TransDetail failedTxn = createTransDetail(
                    booking, method, "FAILED",
                    "Cổng thanh toán từ chối / Hết hạn phiên giao dịch"
            );
            stateMachine.cancel(booking, "Thanh toán thất bại - tự động hoàn trả ghế trống");
            if (booking.getTicket() != null) {
                scheduleCatalogService.releaseSeat(booking.getTicket());
            }
            return new PaymentResult(
                    false, booking, failedTxn,
                    "Thanh toán thất bại! Đơn đã chuyển sang CANCELLED và tự động hoàn trả ghế trống về kho vé."
            );
        }

        booking.setPaymentMethod(method);
        Booking confirmed = stateMachine.confirm(booking);

        TransDetail successTxn = createTransDetail(
                confirmed, method, "SUCCESS",
                "Thanh toán thành công qua " + method
        );

        return new PaymentResult(
                true, confirmed, successTxn,
                "Thanh toán thành công qua " + method + "! Mã giao dịch: " + successTxn.getTransactionCode()
        );
    }

    private TransDetail createTransDetail(Booking booking, String method, String status, String response) {
        TransDetail txn = new TransDetail();
        String code = "TXN-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmm"))
                + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        txn.setTransactionCode(code);
        txn.setBooking(booking);
        txn.setPaymentMethod(method);
        txn.setAmount(booking.getTotalAmount());
        txn.setStatus(status);
        txn.setGatewayResponse(response);
        txn.setCreatedAt(LocalDateTime.now());
        return transDetailRepository.save(txn);
    }

    public List<TransDetail> getTransactionsByBooking(Booking booking) {
        return transDetailRepository.findByBookingOrderByCreatedAtDesc(booking);
    }

    public List<TransDetail> getAllTransactions() {
        return transDetailRepository.findAllByOrderByCreatedAtDesc();
    }

    public long countByStatus(String status) {
        return transDetailRepository.countByStatus(status);
    }
}

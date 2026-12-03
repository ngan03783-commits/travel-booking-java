package vn.edu.hcmunre.cntt.travelbooking.entity;

import jakarta.persistence.*;
import vn.edu.hcmunre.cntt.travelbooking.constant.ReservationStatus;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String bookingCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user; // Khách hàng đặt vé (null nếu khách vãng lai đặt không cần đăng nhập)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = true)
    private Ticket ticket; // Liên kết kho vé (tickets) nếu đặt từ danh mục hệ thống

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransportType transportType; // AIR: Vé máy bay | BUS: Vé xe khách

    @Column(nullable = false, length = 100)
    private String vehicleName; // Vietnam Airlines, Vietjet, Phương Trang, Thành Bưởi...

    @Column(nullable = false, length = 100)
    private String departureLocation; // Điểm khởi hành

    @Column(nullable = false, length = 100)
    private String arrivalLocation; // Điểm đến

    @Column(nullable = false)
    private LocalDateTime departureTime; // Thời gian khởi hành

    @Column(nullable = false)
    private boolean roundTrip = false; // false: Một chiều | true: Khứ hồi

    private LocalDateTime returnTime; // Thời gian khởi hành chặng về (nếu khứ hồi)

    @Column(length = 20)
    private String returnSeatCode; // Mã ghế chặng về (nếu khứ hồi)

    @Column(length = 20)
    private String seatCode; // Mã ghế (18A, B04...)

    @Column(length = 50)
    private String seatClass; // Economy, VIP Limousine, Giường nằm...

    @Column(nullable = false, length = 100)
    private String passengerName; // Họ tên hành khách đi

    @Column(nullable = false, length = 30)
    private String passengerIdCard; // Số CCCD / Hộ chiếu

    @Column(nullable = false, length = 20)
    private String passengerPhone;

    // --- Nghiệp vụ riêng Vé máy bay ---
    @Column(length = 20)
    private String passengerType = "ADULT"; // ADULT (100%), CHILD (75%), INFANT (10%)

    // --- Nghiệp vụ riêng Vé xe khách ---
    @Column(length = 150)
    private String pickupPoint; // Điểm đón khách

    @Column(length = 150)
    private String dropoffPoint; // Điểm trả khách

    // --- Cước phí & Hành lý ---
    private Integer extraBaggageKg = 0;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice; // Giá vé gốc

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal extraFee = BigDecimal.ZERO; // Phụ phí (Thuế sân bay, hành lý, phụ thu cuối tuần)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount; // Tổng tiền thanh toán

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReservationStatus status = ReservationStatus.CREATED; // CREATED, CONFIRMED, CHECKED_IN, CANCELLED, EXPIRED

    @Column(length = 30)
    private String paymentMethod = "VNPAY"; // VNPAY, MOMO, BANKING, CASH

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime expiresAt;    // Hạn giữ chỗ 15 phút (áp dụng cho trạng thái CREATED)
    private LocalDateTime paidAt;       // Thời điểm thanh toán thành công
    private LocalDateTime checkedInAt;  // Thời điểm làm thủ tục / lên xe
    private LocalDateTime cancelledAt;  // Thời điểm hủy đơn

    @Column(precision = 12, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO; // Số tiền hoàn lại khi hủy vé

    @Column(length = 255)
    private String note;

    public Booking() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public TransportType getTransportType() {
        return transportType;
    }

    public void setTransportType(TransportType transportType) {
        this.transportType = transportType;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public void setVehicleName(String vehicleName) {
        this.vehicleName = vehicleName;
    }

    public String getDepartureLocation() {
        return departureLocation;
    }

    public void setDepartureLocation(String departureLocation) {
        this.departureLocation = departureLocation;
    }

    public String getArrivalLocation() {
        return arrivalLocation;
    }

    public void setArrivalLocation(String arrivalLocation) {
        this.arrivalLocation = arrivalLocation;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public boolean isRoundTrip() {
        return roundTrip;
    }

    public void setRoundTrip(boolean roundTrip) {
        this.roundTrip = roundTrip;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public String getReturnSeatCode() {
        return returnSeatCode;
    }

    public void setReturnSeatCode(String returnSeatCode) {
        this.returnSeatCode = returnSeatCode;
    }

    public String getSeatCode() {
        return seatCode;
    }

    public void setSeatCode(String seatCode) {
        this.seatCode = seatCode;
    }

    public String getSeatClass() {
        return seatClass;
    }

    public void setSeatClass(String seatClass) {
        this.seatClass = seatClass;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerIdCard() {
        return passengerIdCard;
    }

    public void setPassengerIdCard(String passengerIdCard) {
        this.passengerIdCard = passengerIdCard;
    }

    public String getPassengerPhone() {
        return passengerPhone;
    }

    public void setPassengerPhone(String passengerPhone) {
        this.passengerPhone = passengerPhone;
    }

    public String getPassengerType() {
        return passengerType;
    }

    public void setPassengerType(String passengerType) {
        this.passengerType = passengerType;
    }

    public String getPickupPoint() {
        return pickupPoint;
    }

    public void setPickupPoint(String pickupPoint) {
        this.pickupPoint = pickupPoint;
    }

    public String getDropoffPoint() {
        return dropoffPoint;
    }

    public void setDropoffPoint(String dropoffPoint) {
        this.dropoffPoint = dropoffPoint;
    }

    public Integer getExtraBaggageKg() {
        return extraBaggageKg;
    }

    public void setExtraBaggageKg(Integer extraBaggageKg) {
        this.extraBaggageKg = extraBaggageKg;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(BigDecimal extraFee) {
        this.extraFee = extraFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

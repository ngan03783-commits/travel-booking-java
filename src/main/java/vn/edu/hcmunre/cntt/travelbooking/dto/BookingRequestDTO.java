package vn.edu.hcmunre.cntt.travelbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingRequestDTO {

    @NotNull(message = "Loại phương tiện không được để trống")
    private TransportType transportType; // AIR hoặc BUS

    @NotBlank(message = "Hãng vận chuyển không được để trống")
    private String vehicleName;

    @NotBlank(message = "Điểm khởi hành không được để trống")
    private String departureLocation;

    @NotBlank(message = "Điểm đến không được để trống")
    private String arrivalLocation;

    @NotNull(message = "Thời gian khởi hành không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime departureTime;

    private boolean roundTrip = false;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime returnTime;

    private String returnSeatCode;

    private String seatCode;
    private String seatClass;

    @NotBlank(message = "Họ và tên hành khách không được để trống")
    private String passengerName;

    @NotBlank(message = "Số CCCD / Hộ chiếu không được để trống")
    private String passengerIdCard;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String passengerPhone;

    // Nghiệp vụ vé máy bay
    private String passengerType = "ADULT";

    // Nghiệp vụ vé xe khách
    private String pickupPoint;
    private String dropoffPoint;

    private Integer extraBaggageKg = 0;

    @NotNull(message = "Giá vé gốc không được để trống")
    private BigDecimal basePrice;

    private String note;

    public BookingRequestDTO() {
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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

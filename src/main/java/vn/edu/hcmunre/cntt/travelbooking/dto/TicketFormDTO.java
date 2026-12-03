package vn.edu.hcmunre.cntt.travelbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TicketFormDTO {

    private Long id;

    @NotBlank(message = "Mã chuyến không được để trống")
    private String tripCode;

    @NotNull(message = "Loại phương tiện không được để trống")
    private TransportType transportType = TransportType.AIR;

    @NotBlank(message = "Tên hãng / nhà xe không được để trống")
    private String vehicleName;

    private String operatorCode;

    @NotBlank(message = "Điểm khởi hành không được để trống")
    private String departureLocation;

    @NotBlank(message = "Điểm đến không được để trống")
    private String arrivalLocation;

    @NotNull(message = "Giờ khởi hành không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime departureTime;

    private String durationText;
    private String seatClass;

    @NotNull(message = "Giá vé cơ bản không được để trống")
    @Min(value = 1000, message = "Giá vé tối thiểu 1.000 VNĐ")
    private BigDecimal basePrice;

    private String pickupPoint;
    private String dropoffPoint;

    @Min(value = 1, message = "Tổng số ghế phải lớn hơn 0")
    private int totalSeats = 24;

    private String statusNote = "Đang mở bán";

    public TicketFormDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTripCode() {
        return tripCode;
    }

    public void setTripCode(String tripCode) {
        this.tripCode = tripCode;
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

    public String getOperatorCode() {
        return operatorCode;
    }

    public void setOperatorCode(String operatorCode) {
        this.operatorCode = operatorCode;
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

    public String getDurationText() {
        return durationText;
    }

    public void setDurationText(String durationText) {
        this.durationText = durationText;
    }

    public String getSeatClass() {
        return seatClass;
    }

    public void setSeatClass(String seatClass) {
        this.seatClass = seatClass;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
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

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public String getStatusNote() {
        return statusNote;
    }

    public void setStatusNote(String statusNote) {
        this.statusNote = statusNote;
    }
}

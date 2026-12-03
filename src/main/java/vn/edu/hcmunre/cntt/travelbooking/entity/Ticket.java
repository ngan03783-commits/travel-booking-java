package vn.edu.hcmunre.cntt.travelbooking.entity;

import jakarta.persistence.*;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String tripCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransportType transportType;

    @Column(nullable = false, length = 100)
    private String vehicleName;

    @Column(length = 20)
    private String operatorCode;

    @Column(nullable = false, length = 100)
    private String departureLocation;

    @Column(nullable = false, length = 100)
    private String arrivalLocation;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(length = 30)
    private String durationText;

    @Column(length = 50)
    private String seatClass;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice;

    @Column(length = 150)
    private String pickupPoint;

    @Column(length = 150)
    private String dropoffPoint;

    @Column(nullable = false)
    private int totalSeats = 24;

    @Column(nullable = false)
    private int availableSeats = 24;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 120)
    private String statusNote = "Đang mở bán";

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Ticket() {
    }

    public Ticket(String tripCode, TransportType transportType, String vehicleName, String operatorCode,
                  String departureLocation, String arrivalLocation, LocalDateTime departureTime,
                  String durationText, String seatClass, BigDecimal basePrice,
                  String pickupPoint, String dropoffPoint, int totalSeats) {
        this.tripCode = tripCode;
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
        this.active = true;
        this.statusNote = "Đang mở bán";
        this.createdAt = LocalDateTime.now();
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

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getStatusNote() {
        return statusNote;
    }

    public void setStatusNote(String statusNote) {
        this.statusNote = statusNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

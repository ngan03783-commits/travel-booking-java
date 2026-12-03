package vn.edu.hcmunre.cntt.travelbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import vn.edu.hcmunre.cntt.travelbooking.constant.TransportType;

import java.time.LocalDate;

public class AppointmentBookingDTO {

    @NotBlank(message = "Họ và tên không được để trống")
    private String customerName;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String customerPhone;

    @Email(message = "Email không đúng định dạng")
    private String customerEmail;

    @NotNull(message = "Vui lòng chọn loại phương tiện cần tư vấn")
    private TransportType transportType = TransportType.AIR;

    @NotBlank(message = "Vui lòng chọn văn phòng tư vấn")
    private String officeBranch;

    private String consultantName = "AUTO";

    @NotNull(message = "Vui lòng chọn ngày hẹn")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate appointmentDate;

    @NotBlank(message = "Vui lòng chọn khung giờ hẹn")
    private String timeSlot;

    @NotBlank(message = "Vui lòng nhập nội dung cần tư vấn")
    private String topic;

    public AppointmentBookingDTO() {
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public TransportType getTransportType() {
        return transportType;
    }

    public void setTransportType(TransportType transportType) {
        this.transportType = transportType;
    }

    public String getOfficeBranch() {
        return officeBranch;
    }

    public void setOfficeBranch(String officeBranch) {
        this.officeBranch = officeBranch;
    }

    public String getConsultantName() {
        return consultantName;
    }

    public void setConsultantName(String consultantName) {
        this.consultantName = consultantName;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }
}

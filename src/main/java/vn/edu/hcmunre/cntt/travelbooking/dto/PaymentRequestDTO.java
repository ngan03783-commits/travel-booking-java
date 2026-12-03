package vn.edu.hcmunre.cntt.travelbooking.dto;

public class PaymentRequestDTO {

    private Long bookingId;
    private String paymentMethod = "VNPAY";
    private boolean simulateFailure = false;

    public PaymentRequestDTO() {
    }

    public PaymentRequestDTO(Long bookingId, String paymentMethod, boolean simulateFailure) {
        this.bookingId = bookingId;
        this.paymentMethod = paymentMethod;
        this.simulateFailure = simulateFailure;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public boolean isSimulateFailure() {
        return simulateFailure;
    }

    public void setSimulateFailure(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }
}

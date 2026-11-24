package vn.edu.hcmunre.cntt.travelbooking.constant;

public enum ReservationStatus {
    CREATED("Đã giữ chỗ tạm thời", "badge bg-warning text-dark"),
    CONFIRMED("Đã thanh toán & Xác nhận vé", "badge bg-success"),
    CANCELLED("Đã hủy bỏ", "badge bg-danger");

    private final String displayName;
    private final String badgeClass;

    ReservationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}

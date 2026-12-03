package vn.edu.hcmunre.cntt.travelbooking.constant;

/**
 * Trạng thái vòng đời của lịch hẹn tư vấn trực tiếp (Workflow 4):
 * PENDING -> CONFIRMED -> COMPLETED
 * PENDING / CONFIRMED -> CANCELLED
 */
public enum AppointmentStatus {
    PENDING("Chờ xác nhận", "badge bg-warning text-dark"),
    CONFIRMED("Đã xác nhận lịch hẹn", "badge bg-success"),
    COMPLETED("Đã hoàn thành tư vấn", "badge bg-info text-dark"),
    CANCELLED("Đã hủy", "badge bg-danger");

    private final String displayName;
    private final String badgeClass;

    AppointmentStatus(String displayName, String badgeClass) {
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

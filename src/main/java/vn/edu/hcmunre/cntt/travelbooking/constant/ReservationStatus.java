package vn.edu.hcmunre.cntt.travelbooking.constant;

import java.util.EnumSet;
import java.util.Set;

/**
 * Vòng đời một đơn đặt vé:
 * <pre>
 *  CREATED (giữ chỗ 15 phút) ──thanh toán──> CONFIRMED (vé hợp lệ) ──làm thủ tục / soát vé──> CHECKED_IN
 *     │  └──quá hạn giữ chỗ──> EXPIRED            │
 *     └──────hủy──────> CANCELLED <──hủy (theo chính sách hoàn tiền)──┘
 * </pre>
 */
public enum ReservationStatus {
    CREATED("Đang giữ chỗ - chờ thanh toán", "badge bg-warning text-dark"),
    CONFIRMED("Đã thanh toán - vé hợp lệ", "badge bg-success"),
    CHECKED_IN("Đã làm thủ tục / lên xe", "badge bg-info text-dark"),
    CANCELLED("Đã hủy", "badge bg-danger"),
    EXPIRED("Hết hạn giữ chỗ", "badge bg-secondary");

    /** Các trạng thái đang chiếm ghế trên chuyến. */
    public static final Set<ReservationStatus> ACTIVE = EnumSet.of(CREATED, CONFIRMED, CHECKED_IN);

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

    public boolean isActive() {
        return ACTIVE.contains(this);
    }
}

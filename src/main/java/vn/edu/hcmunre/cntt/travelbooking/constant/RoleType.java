package vn.edu.hcmunre.cntt.travelbooking.constant;

/**
 * 4 vai trò chuẩn của hệ thống (RBAC):
 * <ul>
 *     <li>ROLE_TRAVELER - Khách hàng: tìm chuyến, đặt vé, thanh toán, đặt lịch hẹn, xem/hủy vé của chính mình.</li>
 *     <li>ROLE_AGENT    - Đại lý du lịch: đặt vé cho khách, tra cứu chuyến, đặt lịch hẹn tư vấn.</li>
 *     <li>ROLE_OPERATOR - Điều hành viên: quản lý kho vé, phê duyệt đơn đặt chỗ, thu tiền/soát vé tại quầy, xử lý lịch hẹn.</li>
 *     <li>ROLE_ADMIN    - Quản trị viên: toàn quyền, thống kê doanh thu, quản lý tài khoản và phân quyền RBAC.</li>
 * </ul>
 */
public enum RoleType {
    ROLE_TRAVELER("Khách hàng", "bg-primary"),
    ROLE_AGENT("Đại lý du lịch", "bg-info text-dark"),
    ROLE_OPERATOR("Điều hành viên", "bg-success"),
    ROLE_ADMIN("Quản trị viên", "bg-danger");

    private final String displayName;
    private final String badgeClass;

    RoleType(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isInternalStaff() {
        return this == ROLE_OPERATOR || this == ROLE_ADMIN;
    }
}

package vn.edu.hcmunre.cntt.travelbooking.constant;

/**
 * 3 vai trò của hệ thống (RBAC).
 * <ul>
 *     <li>ROLE_USER  - Khách hàng: tìm chuyến, đặt vé, thanh toán, xem/hủy vé của chính mình.</li>
 *     <li>ROLE_STAFF - Nhân viên quầy vé: tra cứu vé, thu tiền tại quầy, làm thủ tục/soát vé, xem danh sách hành khách.</li>
 *     <li>ROLE_ADMIN - Quản trị viên: toàn quyền, thống kê doanh thu, quản lý tài khoản và phân quyền.</li>
 * </ul>
 */
public enum RoleType {
    ROLE_USER("Khách hàng", "bg-primary"),
    ROLE_STAFF("Nhân viên quầy vé", "bg-success"),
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
}

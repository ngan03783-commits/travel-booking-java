package vn.edu.hcmunre.cntt.travelbooking.constant;

public enum RoleType {
    ROLE_USER("Khách hàng"),
    ROLE_ADMIN("Quản trị viên");

    private final String displayName;

    RoleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

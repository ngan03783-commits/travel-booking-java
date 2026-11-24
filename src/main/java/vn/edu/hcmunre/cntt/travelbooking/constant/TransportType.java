package vn.edu.hcmunre.cntt.travelbooking.constant;

public enum TransportType {
    AIR("Vé máy bay", "Hàng không nội địa & quốc tế", "bi-airplane"),
    BUS("Vé xe khách", "Xe khách liên tỉnh chất lượng cao", "bi-bus-front");

    private final String displayName;
    private final String description;
    private final String iconClass;

    TransportType(String displayName, String description, String iconClass) {
        this.displayName = displayName;
        this.description = description;
        this.iconClass = iconClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getIconClass() {
        return iconClass;
    }
}

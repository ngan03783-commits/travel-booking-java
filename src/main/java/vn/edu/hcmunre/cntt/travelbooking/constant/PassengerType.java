package vn.edu.hcmunre.cntt.travelbooking.constant;

import java.math.BigDecimal;

/**
 * Đối tượng hành khách (áp dụng cho vé máy bay).
 * Vé xe khách luôn tính là người lớn (mỗi vé 1 giường).
 */
public enum PassengerType {
    ADULT("Người lớn (từ 12 tuổi)", new BigDecimal("1.00"), true),
    CHILD("Trẻ em (2 - dưới 12 tuổi)", new BigDecimal("0.75"), true),
    INFANT("Em bé (dưới 2 tuổi)", new BigDecimal("0.10"), false);

    private final String displayName;
    private final BigDecimal fareRatio;
    private final boolean occupiesSeat;

    PassengerType(String displayName, BigDecimal fareRatio, boolean occupiesSeat) {
        this.displayName = displayName;
        this.fareRatio = fareRatio;
        this.occupiesSeat = occupiesSeat;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getFareRatio() {
        return fareRatio;
    }

    public boolean isOccupiesSeat() {
        return occupiesSeat;
    }
}

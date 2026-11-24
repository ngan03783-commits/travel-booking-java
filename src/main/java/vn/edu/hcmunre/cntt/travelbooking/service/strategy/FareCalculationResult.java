package vn.edu.hcmunre.cntt.travelbooking.service.strategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FareCalculationResult {

    private BigDecimal basePrice;
    private BigDecimal extraFee;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private List<String> feeBreakdown = new ArrayList<>();

    public FareCalculationResult() {
        this.basePrice = BigDecimal.ZERO;
        this.extraFee = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
    }

    public FareCalculationResult(BigDecimal basePrice, BigDecimal extraFee, BigDecimal discountAmount, BigDecimal totalAmount) {
        this.basePrice = basePrice;
        this.extraFee = extraFee;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
    }

    public void addFeeDetail(String detail) {
        this.feeBreakdown.add(detail);
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(BigDecimal extraFee) {
        this.extraFee = extraFee;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<String> getFeeBreakdown() {
        return feeBreakdown;
    }

    public void setFeeBreakdown(List<String> feeBreakdown) {
        this.feeBreakdown = feeBreakdown;
    }
}

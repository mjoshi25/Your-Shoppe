package com.asmj.marketplace.product;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MeasuredPricing {
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);
    private static final BigDecimal MAX_PERCENT = BigDecimal.valueOf(100);
    private MeasuredPricing() {}

    public static void configure(Product p, String unit, Integer min, Integer increment,
                                 Integer threshold, BigDecimal percent) {
        if (unit == null || unit.isBlank()) {
            p.setMeasurementUnit(null); p.setMinimumPurchaseUnits(null);
            p.setPurchaseIncrementUnits(null); p.setBulkThresholdUnits(null);
            p.setBulkDiscountPercent(null); return;
        }
        MeasurementUnit parsed;
        try { parsed = MeasurementUnit.valueOf(unit); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Invalid selling unit."); }
        if (min == null || min < 1 || increment == null || increment < 1)
            throw new IllegalArgumentException("Minimum quantity and increment must be at least 1.");
        if (threshold != null && threshold < min)
            throw new IllegalArgumentException("Discount threshold must be at least the minimum quantity.");
        if ((threshold == null) != (percent == null))
            throw new IllegalArgumentException("Enter both discount threshold and discount percentage.");
        if (percent != null && (percent.signum() <= 0 || percent.compareTo(MAX_PERCENT) >= 0))
            throw new IllegalArgumentException("Discount must be greater than 0 and less than 100%.");
        p.setMeasurementUnit(parsed); p.setMinimumPurchaseUnits(min);
        p.setPurchaseIncrementUnits(increment); p.setBulkThresholdUnits(threshold);
        p.setBulkDiscountPercent(percent);
    }

    public static Quote quote(Product p, int units) {
        if (!p.isMeasured()) throw new IllegalArgumentException("Product is sold by piece.");
        int min = p.getMinimumPurchaseUnits(), increment = p.getPurchaseIncrementUnits();
        if (units < min || (units - min) % increment != 0)
            throw new IllegalArgumentException("Choose the minimum quantity or a valid increment.");
        if (p.getStockQuantity() == null || units > p.getStockQuantity())
            throw new IllegalArgumentException("Requested quantity exceeds available stock.");
        BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(units)).divide(THOUSAND, 2, RoundingMode.HALF_UP);
        BigDecimal percent = p.getBulkThresholdUnits() != null && units >= p.getBulkThresholdUnits()
                ? p.getBulkDiscountPercent() : BigDecimal.ZERO;
        BigDecimal discount = subtotal.multiply(percent).divide(MAX_PERCENT, 2, RoundingMode.HALF_UP);
        return new Quote(units, p.getMeasurementUnit(), subtotal, percent, discount, subtotal.subtract(discount));
    }
    public record Quote(int quantity, MeasurementUnit unit, BigDecimal subtotal,
                        BigDecimal discountPercent, BigDecimal discountAmount, BigDecimal total) {}
}

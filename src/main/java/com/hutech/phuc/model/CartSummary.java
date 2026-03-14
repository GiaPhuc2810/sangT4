package com.hutech.phuc.model;

/**
 * Cart summary model.
 */
public class CartSummary {
    private final double subtotal;
    private final double shippingFee;
    private final double totalAmount;
    private final int totalQuantity;
    private final int rewardPoints;
    private final double rewardCashValue;
    private final double promotionSavings;

    public CartSummary(double subtotal, double shippingFee, double totalAmount, int totalQuantity,
            int rewardPoints, double rewardCashValue, double promotionSavings) {
        this.subtotal = subtotal;
        this.shippingFee = shippingFee;
        this.totalAmount = totalAmount;
        this.totalQuantity = totalQuantity;
        this.rewardPoints = rewardPoints;
        this.rewardCashValue = rewardCashValue;
        this.promotionSavings = promotionSavings;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getShippingFee() {
        return shippingFee;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public double getRewardCashValue() {
        return rewardCashValue;
    }

    public double getPromotionSavings() {
        return promotionSavings;
    }

    public boolean isFreeShipping() {
        return shippingFee == 0;
    }
}

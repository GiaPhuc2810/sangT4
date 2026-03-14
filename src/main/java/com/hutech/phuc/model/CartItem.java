package com.hutech.phuc.model;

public class CartItem {
    private Product product;
    private int quantity;

    public CartItem() {
    }

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getPromotionQuantity() {
        if (product == null || !product.hasActivePromotion()) {
            return 0;
        }
        return Math.min(quantity, product.getPromotionStock());
    }

    public int getRegularQuantity() {
        return quantity - getPromotionQuantity();
    }

    public double getOriginalLineTotal() {
        if (product == null || product.getPrice() == null) {
            return 0;
        }
        return product.getPrice() * quantity;
    }

    public double getPromotionLineTotal() {
        if (product == null || !product.hasActivePromotion()) {
            return 0;
        }
        return getPromotionQuantity() * product.getPromotionPrice();
    }

    public double getRegularLineTotal() {
        if (product == null || product.getPrice() == null) {
            return 0;
        }
        return getRegularQuantity() * product.getPrice();
    }

    public double getLineTotal() {
        return getPromotionLineTotal() + getRegularLineTotal();
    }

    public double getPromotionSavings() {
        return getOriginalLineTotal() - getLineTotal();
    }
}

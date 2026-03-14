package com.hutech.phuc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.hutech.phuc.model.CartItem;
import com.hutech.phuc.model.CartSummary;
import com.hutech.phuc.model.Product;
import com.hutech.phuc.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@SessionScope
public class CartService {
    // Service for managing the shopping cart
    private List<CartItem> cartItems = new ArrayList<>();

    @Autowired
    private ProductRepository productRepository;

    public void addToCart(Long productId, int quantity) {
        if (quantity <= 0) {
            return;
        }
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(productId)) {
                int newQuantity = item.getQuantity() + quantity;
                validateStock(product, newQuantity);
                item.setProduct(product);
                item.setQuantity(newQuantity);
                return;
            }
        }
        validateStock(product, quantity);
        cartItems.add(new CartItem(product, quantity));
    }

    public List<CartItem> getCartItems() {
        syncProducts();
        return cartItems;
    }

    public void removeFromCart(Long productId) {
        cartItems.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    public void updateQuantity(Long productId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(productId);
            return;
        }
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(productId)) {
                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new IllegalArgumentException("Product not found"));
                validateStock(product, quantity);
                item.setProduct(product);
                item.setQuantity(quantity);
                return;
            }
        }
    }

    public void clearCart() {
        cartItems.clear();
    }

    public Double getTotalPrice() {
        return getCartSummary().getTotalAmount();
    }

    public CartSummary getCartSummary() {
        syncProducts();

        double subtotal = cartItems.stream().mapToDouble(CartItem::getLineTotal).sum();
        double promotionSavings = cartItems.stream().mapToDouble(CartItem::getPromotionSavings).sum();
        int totalQuantity = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        double shippingFee = calculateShippingFee(subtotal, totalQuantity);
        double totalAmount = subtotal + shippingFee;
        int rewardPoints = calculateRewardPoints(subtotal);
        double rewardCashValue = calculateRewardCashValue(rewardPoints);

        return new CartSummary(subtotal, shippingFee, totalAmount, totalQuantity, rewardPoints, rewardCashValue,
                promotionSavings);
    }

    public double calculateShippingFee(double subtotal, int totalQuantity) {
        return subtotal >= 1_000_000 && totalQuantity >= 2 ? 0 : 30_000;
    }

    public int calculateRewardPoints(double subtotal) {
        return (int) Math.floor(subtotal / 15_000) * 2;
    }

    public double calculateRewardCashValue(int rewardPoints) {
        return (rewardPoints / 2) * 15_000.0;
    }

    private void syncProducts() {
        for (CartItem item : cartItems) {
            Product latestProduct = productRepository.findById(item.getProduct().getId()).orElse(null);
            if (latestProduct != null) {
                item.setProduct(latestProduct);
                if (item.getQuantity() > latestProduct.getStock()) {
                    item.setQuantity(Math.max(latestProduct.getStock(), 0));
                }
            }
        }
        cartItems.removeIf(item -> item.getQuantity() <= 0);
    }

    private void validateStock(Product product, int quantity) {
        int availableStock = product.getStock() == null ? 0 : product.getStock();
        if (quantity > availableStock) {
            throw new IllegalArgumentException("San pham '" + product.getName() + "' chi con " + availableStock + " trong kho.");
        }
    }
}

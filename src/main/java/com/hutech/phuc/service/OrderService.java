package com.hutech.phuc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hutech.phuc.model.CartItem;
import com.hutech.phuc.model.CartSummary;
import com.hutech.phuc.model.Order;
import com.hutech.phuc.model.OrderDetail;
import com.hutech.phuc.model.Product;
import com.hutech.phuc.model.User;
import com.hutech.phuc.repository.OrderDetailRepository;
import com.hutech.phuc.repository.OrderRepository;
import com.hutech.phuc.repository.ProductRepository;
import com.hutech.phuc.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Order placeOrder(String customerName, String shippingAddress, String phoneNumber, String email, String notes,
            String paymentMethod, String username) {
        validateOrderInput(customerName, shippingAddress, phoneNumber, email);

        List<CartItem> cartItems = cartService.getCartItems();
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Gio hang dang trong, vui long chon san pham truoc khi dat hang.");
        }

        CartSummary cartSummary = cartService.getCartSummary();

        Order order = new Order();
        order.setCustomerName(customerName.trim());
        order.setShippingAddress(shippingAddress.trim());
        order.setPhoneNumber(phoneNumber.trim());
        order.setEmail(email.trim());
        order.setNotes(notes == null ? null : notes.trim());
        order.setOrderDate(LocalDateTime.now());
        order.setSubtotal(cartSummary.getSubtotal());
        order.setShippingFee(cartSummary.getShippingFee());
        order.setTotalAmount(cartSummary.getTotalAmount());
        order.setTotalQuantity(cartSummary.getTotalQuantity());
        order.setRewardPoints(cartSummary.getRewardPoints());
        order.setRewardCashValue(cartSummary.getRewardCashValue());
        order.setPaymentMethod(paymentMethod);
        order.setStatus("MOMO".equals(paymentMethod) ? "PENDING_PAYMENT" : "PENDING");
        order.setLoyaltyPointsGranted(false);
        order.setUser(resolveOrderingUser(username));

        Order savedOrder = orderRepository.save(order);

        List<OrderDetail> orderDetails = new ArrayList<>();
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Khong tim thay san pham voi ID: " + item.getProduct().getId()));

            if (product.getStock() == null || product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("San pham '" + product.getName() + "' khong du ton kho.");
            }

            int promotionQuantity = product.hasActivePromotion()
                    ? Math.min(item.getQuantity(), product.getPromotionStock())
                    : 0;

            product.setStock(product.getStock() - item.getQuantity());
            if (promotionQuantity > 0) {
                product.setPromotionStock(product.getPromotionStock() - promotionQuantity);
            }
            if (product.getPromotionStock() != null && product.getPromotionStock() <= 0) {
                product.setPromotionStock(0);
                product.setIsPromotion(false);
            }
            productRepository.save(product);

            OrderDetail detail = new OrderDetail();
            detail.setOrder(savedOrder);
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setPrice(product.getPrice());
            detail.setPromotionPrice(product.getPromotionPrice());
            detail.setPromotionQuantity(promotionQuantity);
            detail.setLineTotal(item.getLineTotal());
            orderDetailRepository.save(detail);
            orderDetails.add(detail);
        }

        savedOrder.setOrderDetails(orderDetails);
        cartService.clearCart();
        return savedOrder;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        Order order = getOrderById(orderId);
        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
        }
    }

    @Transactional
    public Order finalizeSuccessfulPayment(Long orderId, String status) {
        Order order = getOrderById(orderId);
        if (order == null) {
            return null;
        }

        order.setStatus(status);

        if (!Boolean.TRUE.equals(order.getLoyaltyPointsGranted())
                && order.getUser() != null
                && hasUserRole(order.getUser(), "ROLE_USER")) {
            int currentPoints = order.getUser().getLoyaltyPoints() == null ? 0 : order.getUser().getLoyaltyPoints();
            int earnedPoints = order.getRewardPoints() == null ? 0 : order.getRewardPoints();
            order.getUser().setLoyaltyPoints(currentPoints + earnedPoints);
            userRepository.save(order.getUser());
            order.setLoyaltyPointsGranted(true);
        }

        return orderRepository.save(order);
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    private User resolveOrderingUser(String username) {
        if (isBlank(username)) {
            return null;
        }

        return userRepository.findByUsername(username).orElse(null);
    }

    private boolean hasUserRole(User user, String roleName) {
        return user.getRoles().stream().anyMatch(role -> roleName.equals(role.getName()));
    }

    private void validateOrderInput(String customerName, String shippingAddress, String phoneNumber, String email) {
        if (isBlank(customerName) || isBlank(shippingAddress) || isBlank(phoneNumber) || isBlank(email)) {
            throw new IllegalArgumentException("Vui long nhap day du thong tin bat buoc.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

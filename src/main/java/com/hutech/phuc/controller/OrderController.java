package com.hutech.phuc.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.hutech.phuc.model.Order;
import com.hutech.phuc.service.CartService;
import com.hutech.phuc.service.MomoService;
import com.hutech.phuc.service.OrderService;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    private MomoService momoService;

    @GetMapping("/checkout")
    public String checkout(Model model) {
        if (cartService.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cartSummary", cartService.getCartSummary());
        return "order/checkout";
    }

    @PostMapping("/submit")
    public String submitOrder(@RequestParam String customerName,
                              @RequestParam String shippingAddress,
                              @RequestParam String phoneNumber,
                              @RequestParam String email,
                              @RequestParam(required = false) String notes,
                              @RequestParam String paymentMethod,
                              Authentication authentication,
                              HttpServletRequest request,
                              Model model) {
        try {
            String username = authentication != null ? authentication.getName() : null;
            Order order = orderService.placeOrder(customerName, shippingAddress, phoneNumber, email, notes,
                    paymentMethod, username);

            if ("MOMO".equals(paymentMethod)) {
                String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), request.getContextPath());
                String returnUrl = baseUrl + "/order/momo-callback";
                String notifyUrl = baseUrl + "/order/momo-callback";

                String payUrl = momoService.createPayment(
                        order.getId().toString(),
                        String.valueOf(order.getTotalAmount().longValue()),
                        "Thanh toan don hang #" + order.getId(),
                        returnUrl,
                        notifyUrl
                );

                return "redirect:" + payUrl;
            }

            order = orderService.finalizeSuccessfulPayment(order.getId(), "CONFIRMED");
            model.addAttribute("order", order);
            return "order/confirmation";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cartSummary", cartService.getCartSummary());
            return "order/checkout";
        } catch (IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cartSummary", cartService.getCartSummary());
            return "order/checkout";
        }
    }

    @GetMapping("/momo-callback")
    public String momoCallback(@RequestParam(required = false) String orderId,
                               @RequestParam(required = false) String resultCode,
                               @RequestParam(required = false) String message,
                               Model model) {
        Long internalOrderId = momoService.extractInternalOrderId(orderId);

        if ("0".equals(resultCode)) {
            Order order = orderService.finalizeSuccessfulPayment(internalOrderId, "PAID");
            model.addAttribute("order", order);
            model.addAttribute("message", "Thanh toan thanh cong qua MoMo!");
            return "order/confirmation";
        } else {
            orderService.updateOrderStatus(internalOrderId, "FAILED");
            model.addAttribute("errorMessage", "Thanh toan that bai: " + message);
            return "order/error";
        }
    }

    @GetMapping("/list")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/list";
    }

    @GetMapping("/detail/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return "redirect:/order/list";
        }
        model.addAttribute("order", order);
        return "order/detail";
    }
}

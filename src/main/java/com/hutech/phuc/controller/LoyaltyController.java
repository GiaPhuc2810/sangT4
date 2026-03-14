package com.hutech.phuc.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hutech.phuc.model.User;
import com.hutech.phuc.repository.UserRepository;
import com.hutech.phuc.service.OrderService;

@Controller
public class LoyaltyController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public LoyaltyController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/loyalty")
    public String loyaltyPage(@AuthenticationPrincipal User user, Model model) {
        User latestUser = userRepository.findByUsername(user.getUsername()).orElse(user);
        model.addAttribute("user", latestUser);
        model.addAttribute("orders", orderService.getOrdersByUser(latestUser));
        return "user/loyalty";
    }
}

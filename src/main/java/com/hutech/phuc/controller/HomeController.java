package com.hutech.phuc.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            boolean isManager = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

            if (isAdmin) {
                return "redirect:/categories";
            }

            if (isManager) {
                return "redirect:/products";
            }
        }

        return "redirect:/products";
    }
}

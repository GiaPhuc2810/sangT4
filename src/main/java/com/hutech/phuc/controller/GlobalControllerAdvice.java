package com.hutech.phuc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hutech.phuc.model.Category;
import com.hutech.phuc.repository.CategoryRepository;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private com.hutech.phuc.service.CartService cartService;

    @ModelAttribute("categoriesByType")
    public Map<String, List<Category>> getCategoriesByType() {
        List<Category> allCategories = categoryRepository.findAll();
        return allCategories.stream()
                .filter(c -> c.getType() != null)
                .collect(Collectors.groupingBy(Category::getType));
    }

    @ModelAttribute("cartCount")
    public int getCartCount() {
        return cartService.getCartItems().stream().mapToInt(com.hutech.phuc.model.CartItem::getQuantity).sum();
    }

    @ModelAttribute("isLocalhost")
    public boolean isLocalhost(HttpServletRequest request) {
        String serverName = request.getServerName();
        return "localhost".equalsIgnoreCase(serverName) || "127.0.0.1".equals(serverName);
    }

    @ExceptionHandler(MultipartException.class)
    public String handleMultipartException(MultipartException ex, HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String requestUri = request.getRequestURI();
        String message = "Du lieu gui len khong hop le hoac vuot gioi han upload. Vui long thu lai.";

        if (ex.getMostSpecificCause() != null && ex.getMostSpecificCause().getMessage() != null) {
            String causeMessage = ex.getMostSpecificCause().getMessage();
            if (causeMessage.contains("FileCountLimitExceededException")) {
                message = "Form gui len co qua nhieu truong upload. Da cap nhat cau hinh, vui long thu lai.";
            }
        }

        redirectAttributes.addFlashAttribute("error", message);

        if (requestUri != null && requestUri.contains("/products/edit/")) {
            return "redirect:" + requestUri;
        }

        return "redirect:/products/add";
    }
}

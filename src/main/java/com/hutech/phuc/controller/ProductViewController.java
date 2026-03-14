package com.hutech.phuc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hutech.phuc.model.Category;
import com.hutech.phuc.model.Product;
import com.hutech.phuc.repository.CategoryRepository;
import com.hutech.phuc.repository.ProductRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/products")
public class ProductViewController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @ModelAttribute("uniqueCategories")
    public List<String> getUniqueCategories() {
        return categoryRepository.findAll().stream()
                .map(Category::getType)
                .filter(type -> type != null && !type.isEmpty() && !type.equals("Thương hiệu hàng đầu"))
                .distinct()
                .collect(Collectors.toList());
    }

    @ModelAttribute("brands")
    public List<String> getBrands() {
        return List.of("Apple", "Samsung", "Imou", "Baseus", "JBL", "Anker", "Xmobile");
    }

    private static final Path UPLOAD_DIR = Paths.get("uploads", "products").toAbsolutePath().normalize();

    // Hiển thị danh sách sản phẩm
    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "product/list";
    }

    // Hiển thị form thêm sản phẩm
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "product/add";
    }

    // Xử lý form thêm sản phẩm
    @PostMapping("/add")
    public String addProduct(@ModelAttribute Product product,
            @RequestParam(value = "image", required = false) MultipartFile image,
            RedirectAttributes redirectAttributes) {
        try {
            normalizePromotion(product);

            // Handle image upload
            if (image != null && !image.isEmpty()) {
                String imagePath = saveImage(image);
                product.setImagePath(imagePath);
            }

            productRepository.save(product);
            redirectAttributes.addFlashAttribute("success", "Thêm sản phẩm thành công!");
            return "redirect:/products";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi thêm sản phẩm: " + e.getMessage());
            return "redirect:/products/add";
        }
    }

    // Hiển thị form sửa sản phẩm
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));
        model.addAttribute("product", product);
        return "product/edit";
    }

    // Xử lý form sửa sản phẩm
    @PostMapping("/edit/{id}")
    public String updateProduct(@PathVariable("id") Long id,
            @ModelAttribute Product product,
            @RequestParam(value = "image", required = false) MultipartFile image,
            RedirectAttributes redirectAttributes) {
        try {
            Product existingProduct = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

            // Update fields
            existingProduct.setName(product.getName());
            existingProduct.setDescription(product.getDescription());
            existingProduct.setPrice(product.getPrice());
            existingProduct.setCategory(product.getCategory());
            existingProduct.setBrand(product.getBrand());
            existingProduct.setStock(product.getStock());
            existingProduct.setIsPromotion(product.getIsPromotion());
            existingProduct.setPromotionPrice(product.getPromotionPrice());
            existingProduct.setPromotionStock(product.getPromotionStock());
            normalizePromotion(existingProduct);

            // Handle image upload
            if (image != null && !image.isEmpty()) {
                // Delete old image if exists
                if (existingProduct.getImagePath() != null) {
                    deleteImage(existingProduct.getImagePath());
                }
                String imagePath = saveImage(image);
                existingProduct.setImagePath(imagePath);
            }

            productRepository.save(existingProduct);
            redirectAttributes.addFlashAttribute("success", "Cập nhật sản phẩm thành công!");
            return "redirect:/products";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi cập nhật sản phẩm: " + e.getMessage());
            return "redirect:/products/edit/" + id;
        }
    }

    // Hiển thị chi tiết sản phẩm
    @GetMapping("/detail/{id}")
    public String showDetail(@PathVariable("id") Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));
        model.addAttribute("product", product);
        return "product/detail";
    }

    // Helper methods for image handling
    private String saveImage(MultipartFile file) throws IOException {
        // Create upload directory if it doesn't exist
        Files.createDirectories(UPLOAD_DIR);

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        // Save file
        Path filePath = UPLOAD_DIR.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return relative path for accessing the image
        return "/uploads/products/" + uniqueFilename;
    }

    private void deleteImage(String imagePath) {
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                String filename = imagePath.substring(imagePath.lastIndexOf("/") + 1);
                Path filePath = UPLOAD_DIR.resolve(filename).normalize();
                if (filePath.startsWith(UPLOAD_DIR)) {
                    Files.deleteIfExists(filePath);
                }
            }
        } catch (IOException e) {
            System.err.println("Error deleting image: " + e.getMessage());
        }
    }

    private void normalizePromotion(Product product) {
        if (!Boolean.TRUE.equals(product.getIsPromotion())) {
            product.setPromotionPrice(null);
            product.setPromotionStock(0);
            return;
        }

        if (product.getPromotionStock() == null || product.getPromotionStock() < 0) {
            product.setPromotionStock(0);
        }

        if (product.getStock() != null) {
            product.setPromotionStock(Math.min(product.getPromotionStock(), product.getStock()));
        }

        if (product.getPromotionPrice() == null || product.getPrice() == null
                || product.getPromotionPrice() >= product.getPrice() || product.getPromotionStock() == 0) {
            product.setIsPromotion(false);
            product.setPromotionPrice(null);
            product.setPromotionStock(0);
        }
    }
}

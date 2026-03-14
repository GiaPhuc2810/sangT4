package com.hutech.phuc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hutech.phuc.model.Product;
import com.hutech.phuc.repository.ProductRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    private static final Path UPLOAD_DIR = Paths.get("uploads", "products").toAbsolutePath().normalize();

    // GET all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // GET product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable("id") Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));
    }

    // POST create new product with image upload
    @PostMapping
    public Map<String, Object> createProduct(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") Double price,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam(value = "stock", defaultValue = "0") Integer stock,
            @RequestParam(value = "isPromotion", defaultValue = "false") Boolean isPromotion,
            @RequestParam(value = "promotionPrice", required = false) Double promotionPrice,
            @RequestParam(value = "promotionStock", defaultValue = "0") Integer promotionStock,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Map<String, Object> response = new HashMap<>();

        try {
            Product product = new Product();
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setCategory(category);
            product.setBrand(brand);
            product.setStock(stock);
            product.setIsPromotion(isPromotion);
            product.setPromotionPrice(promotionPrice);
            product.setPromotionStock(promotionStock);
            normalizePromotion(product);

            // Handle image upload
            if (image != null && !image.isEmpty()) {
                String imagePath = saveImage(image);
                product.setImagePath(imagePath);
            }

            Product savedProduct = productRepository.save(product);

            response.put("success", true);
            response.put("message", "Tạo sản phẩm thành công");
            response.put("data", savedProduct);

            return response;

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi tạo sản phẩm: " + e.getMessage());
            return response;
        }
    }

    // PUT update product
    @PutMapping("/{id}")
    public Map<String, Object> updateProduct(
            @PathVariable("id") Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "price", required = false) Double price,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam(value = "stock", required = false) Integer stock,
            @RequestParam(value = "isPromotion", required = false) Boolean isPromotion,
            @RequestParam(value = "promotionPrice", required = false) Double promotionPrice,
            @RequestParam(value = "promotionStock", required = false) Integer promotionStock,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Map<String, Object> response = new HashMap<>();

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        try {
            if (name != null)
                product.setName(name);
            if (description != null)
                product.setDescription(description);
            if (price != null)
                product.setPrice(price);
            if (category != null)
                product.setCategory(category);
            if (brand != null)
                product.setBrand(brand);
            if (stock != null)
                product.setStock(stock);
            if (isPromotion != null)
                product.setIsPromotion(isPromotion);
            if (promotionPrice != null)
                product.setPromotionPrice(promotionPrice);
            if (promotionStock != null)
                product.setPromotionStock(promotionStock);
            normalizePromotion(product);

            // Handle image upload
            if (image != null && !image.isEmpty()) {
                // Delete old image if exists
                if (product.getImagePath() != null) {
                    deleteImage(product.getImagePath());
                }
                String imagePath = saveImage(image);
                product.setImagePath(imagePath);
            }

            Product updatedProduct = productRepository.save(product);

            response.put("success", true);
            response.put("message", "Cập nhật sản phẩm thành công");
            response.put("data", updatedProduct);

            return response;

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi cập nhật sản phẩm: " + e.getMessage());
            return response;
        }
    }

    // DELETE product
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteProduct(@PathVariable("id") Long id) {
        Map<String, Object> response = new HashMap<>();

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        try {
            // Delete image if exists
            if (product.getImagePath() != null) {
                deleteImage(product.getImagePath());
            }

            productRepository.delete(product);

            response.put("success", true);
            response.put("message", "Xóa sản phẩm thành công");

            return response;

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi xóa sản phẩm: " + e.getMessage());
            return response;
        }
    }

    // Additional endpoints for filtering

    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable("category") String category) {
        return productRepository.findByCategory(category);
    }

    @GetMapping("/brand/{brand}")
    public List<Product> getProductsByBrand(@PathVariable("brand") String brand) {
        return productRepository.findByBrand(brand);
    }

    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam("name") String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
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

package com.hutech.phuc.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hutech.phuc.model.Category;
import com.hutech.phuc.model.ParentCategory;
import com.hutech.phuc.model.Role;
import com.hutech.phuc.model.User;
import com.hutech.phuc.repository.CategoryRepository;
import com.hutech.phuc.repository.ParentCategoryRepository;
import com.hutech.phuc.repository.RoleRepository;
import com.hutech.phuc.repository.UserRepository;

@Configuration
public class DataInitializer {

        @Bean
        public CommandLineRunner initData(CategoryRepository repository, ParentCategoryRepository parentRepository,
                        RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
                return args -> {
                        seedRolesAndUsers(roleRepository, userRepository, passwordEncoder);

                        if (parentRepository.count() == 0) {
                                ParentCategory pkDiDong = parentRepository.save(new ParentCategory("Phụ kiện di động"));
                                ParentCategory pkLaptop = parentRepository
                                                .save(new ParentCategory("Phụ kiện laptop, PC"));
                                ParentCategory tbAmThanh = parentRepository
                                                .save(new ParentCategory("Thiết bị âm thanh"));
                                ParentCategory camera = parentRepository.save(new ParentCategory("Camera"));
                                ParentCategory pkGaming = parentRepository.save(new ParentCategory("Phụ kiện gaming"));
                                ParentCategory tbLuuTru = parentRepository.save(new ParentCategory("Thiết bị lưu trữ"));
                                ParentCategory pkKhac = parentRepository.save(new ParentCategory("Phụ kiện khác"));
                                ParentCategory thuongHieu = parentRepository
                                                .save(new ParentCategory("Thương hiệu hàng đầu"));

                                if (repository.count() == 0) {
                                        // Phụ kiện di động
                                        repository.save(createCategory("Sạc dự phòng",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/99/61/9961578164909f8a9ee7678dc95feeb0.png",
                                                        "/sac-dtdd", pkDiDong));
                                        repository.save(createCategory("Sạc, cáp",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/6b/64/6b646ec5f1e9a726933ee31b86a32524.png",
                                                        "/sac-cap", pkDiDong));
                                        repository.save(createCategory("Ốp lưng điện thoại",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/34/02/3402dd9ba3457b84482572d10bcae84e.png",
                                                        "/op-lung-flipcover", pkDiDong));

                                        // Phụ kiện laptop, PC
                                        repository.save(createCategory("Chuột máy tính",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/53/a6/53a6599a6fc414025b42c5435928008f.png",
                                                        "/chuot-may-tinh", pkLaptop));
                                        repository.save(createCategory("Bàn phím",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/7a/d3/7ad3598d5e291815bc6c7f98bb73d078.png",
                                                        "/ban-phim", pkLaptop));

                                        // Thiết bị âm thanh
                                        repository.save(createCategory("Tai nghe Bluetooth",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/7c/09/7c09cbc92ef23816aa7d857ba8e0e194.png",
                                                        "/tai-nghe-bluetooth", tbAmThanh));
                                        repository.save(createCategory("Loa",
                                                        "https://cdnv2.tgdd.vn/mwg-static/common/Common/76/6b/766be9586a3a82491ba8106b7e558605.png",
                                                        "/loa-laptop", tbAmThanh, "Hot"));

                                        // Camera
                                        repository.save(createCategory("Camera Giám Sát",
                                                        "https://cdnv2.tgdd.vn/mwg-static/tgdd/Common/af/70/af70e11a54ceeda4d04c41298016f615.png",
                                                        "/camera-giam-sat", camera, "Hot"));
                                }
                        }
                };
        }

        private void seedRolesAndUsers(RoleRepository roleRepository, UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
                Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                                .orElseGet(() -> roleRepository.save(Role.builder()
                                                .name("ROLE_ADMIN")
                                                .description("Quan tri danh muc")
                                                .build()));

                Role managerRole = roleRepository.findByName("ROLE_MANAGER")
                                .orElseGet(() -> roleRepository.save(Role.builder()
                                                .name("ROLE_MANAGER")
                                                .description("Quan ly san pham")
                                                .build()));

                Role userRole = roleRepository.findByName("ROLE_USER")
                                .orElseGet(() -> roleRepository.save(Role.builder()
                                                .name("ROLE_USER")
                                                .description("Nguoi dung thong thuong")
                                                .build()));

                createUserIfMissing(userRepository, passwordEncoder, "admin", "admin123", "admin@gmail.com",
                                "0900000001", adminRole);
                createUserIfMissing(userRepository, passwordEncoder, "manager", "manager123", "manager@gmail.com",
                                "0900000002", managerRole);
                createUserIfMissing(userRepository, passwordEncoder, "user", "user123", "user@gmail.com",
                                "0900000003", userRole);
        }

        private void createUserIfMissing(UserRepository userRepository, PasswordEncoder passwordEncoder,
                        String username, String rawPassword, String email, String phone, Role role) {
                userRepository.findByUsername(username)
                                .orElseGet(() -> userRepository.save(User.builder()
                                                .username(username)
                                                .password(passwordEncoder.encode(rawPassword))
                                                .email(email)
                                                .phone(phone)
                                                .provider("local")
                                                .roles(Set.of(role))
                                                .build()));
        }

        private Category createCategory(String name, String icon, String link, ParentCategory parent) {
                return createCategory(name, icon, link, parent, "");
        }

        private Category createCategory(String name, String icon, String link, ParentCategory parent, String label) {
                Category c = new Category(name, icon, link, parent.getName(), label);
                c.setParentCategory(parent);
                return c;
        }
}

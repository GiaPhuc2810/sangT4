package com.hutech.phuc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hutech.phuc.model.Category;
import com.hutech.phuc.model.ParentCategory;
import com.hutech.phuc.repository.CategoryRepository;
import com.hutech.phuc.repository.ParentCategoryRepository;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ParentCategoryRepository parentCategoryRepository;

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "category/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("parentCategories", parentCategoryRepository.findAll());
        return "category/add";
    }

    @PostMapping("/add")
    public String addCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        if (category.getParentCategory() != null && category.getParentCategory().getId() != null) {
            ParentCategory pc = parentCategoryRepository.findById(category.getParentCategory().getId())
                    .orElse(null);
            if (pc != null) {
                category.setParentCategory(pc);
                category.setType(pc.getName());
            }
        }
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("success", "Thêm danh mục thành công!");
        return "redirect:/categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
        model.addAttribute("category", category);
        model.addAttribute("parentCategories", parentCategoryRepository.findAll());
        return "category/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable("id") Long id, @ModelAttribute Category category,
            RedirectAttributes redirectAttributes) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));

        existingCategory.setName(category.getName());
        existingCategory.setIconUrl(category.getIconUrl());
        existingCategory.setLinkUrl(category.getLinkUrl());
        existingCategory.setLabel(category.getLabel());

        if (category.getParentCategory() != null && category.getParentCategory().getId() != null) {
            ParentCategory pc = parentCategoryRepository.findById(category.getParentCategory().getId())
                    .orElse(null);
            if (pc != null) {
                existingCategory.setParentCategory(pc);
                existingCategory.setType(pc.getName());
            } else {
                // If parent category ID is provided but not found, clear parent category and
                // type
                existingCategory.setParentCategory(null);
                existingCategory.setType(null);
            }
        } else {
            // If parent category is not provided or its ID is null, clear parent category
            // and type
            existingCategory.setParentCategory(null);
            existingCategory.setType(null);
        }

        categoryRepository.save(existingCategory);
        redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục thành công!");
        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        categoryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công!");
        return "redirect:/categories";
    }
}

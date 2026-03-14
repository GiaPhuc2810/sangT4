package com.hutech.phuc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hutech.phuc.model.ParentCategory;
import com.hutech.phuc.repository.ParentCategoryRepository;

@Controller
@RequestMapping("/parent-categories")
public class ParentCategoryController {

    @Autowired
    private ParentCategoryRepository parentCategoryRepository;

    @GetMapping
    public String listParentCategories(Model model) {
        model.addAttribute("parentCategories", parentCategoryRepository.findAll());
        return "parent-category/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("parentCategory", new ParentCategory());
        return "parent-category/add";
    }

    @PostMapping("/add")
    public String addParentCategory(@ModelAttribute ParentCategory parentCategory,
            RedirectAttributes redirectAttributes) {
        parentCategoryRepository.save(parentCategory);
        redirectAttributes.addFlashAttribute("success", "Thêm danh mục cha thành công!");
        return "redirect:/parent-categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        ParentCategory parentCategory = parentCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục cha với ID: " + id));
        model.addAttribute("parentCategory", parentCategory);
        return "parent-category/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateParentCategory(@PathVariable("id") Long id, @ModelAttribute ParentCategory parentCategory,
            RedirectAttributes redirectAttributes) {
        ParentCategory existing = parentCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục cha với ID: " + id));
        existing.setName(parentCategory.getName());
        parentCategoryRepository.save(existing);
        redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục cha thành công!");
        return "redirect:/parent-categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteParentCategory(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            parentCategoryRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Xóa danh mục cha thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Không thể xóa danh mục cha này vì có danh mục con trực thuộc!");
        }
        return "redirect:/parent-categories";
    }
}


package com.realestate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.service.CategoryService;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String categories(Model model) {

        model.addAttribute(
                "categories",
                categoryService.getAllCategories());

        return "admin/categories";
    }

    @PostMapping("/add")
    public String addCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.createCategory(name, description);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Category added successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/categories";
    }

    @PostMapping("/update")
    public String updateCategory(
            @RequestParam Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.updateCategory(id, name, description);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Category updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/categories";
    }

    @PostMapping("/deactivate")
    public String deactivateCategory(
            @RequestParam Long id,
            RedirectAttributes redirectAttributes) {

        try {
            categoryService.deactivateCategory(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Category deactivated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/categories";
    }
}

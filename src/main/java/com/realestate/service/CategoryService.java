
package com.realestate.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.entity.Category;
import com.realestate.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> getActiveCategories() {
        return categoryRepository.findByActiveTrue();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));
    }

    @Transactional
    public Category createCategory(String name, String description) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        String categoryName = name.trim();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new IllegalArgumentException(
                    "This category already exists");
        }

        Category category = new Category();
        category.setName(categoryName);
        category.setDescription(description);
        category.setActive(true);

        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(
            Long id, String name, String description) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        Category category = getCategoryById(id);
        String categoryName = name.trim();

        boolean duplicate = categoryRepository
                .findByNameIgnoreCase(categoryName)
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        if (duplicate) {
            throw new IllegalArgumentException(
                    "This category name already exists");
        }

        category.setName(categoryName);
        category.setDescription(description);

        return categoryRepository.save(category);
    }

    @Transactional
    public void deactivateCategory(Long id) {

        Category category = getCategoryById(id);
        category.setActive(false);

        categoryRepository.save(category);
    }
}

package com.quiz.service;

import com.quiz.dto.CategoryDto;
import com.quiz.entity.Category;
import com.quiz.exception.BadRequestException;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.repository.CategoryRepository;
import com.quiz.repository.QuestionRepository;
import com.quiz.repository.QuizAttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           QuestionRepository questionRepository,
                           QuizAttemptRepository quizAttemptRepository) {
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto getCategoryById(Long id) {
        Category category = findCategoryOrThrow(id);
        return toDto(category);
    }

    @Transactional
    public CategoryDto createCategory(CategoryDto dto) {
        String name = dto.getCategoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new BadRequestException("Category '" + name + "' already exists.");
        }
        Category category = new Category();
        category.setCategoryName(name);
        category.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");
        return toDto(categoryRepository.save(category));
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto dto) {
        Category category = findCategoryOrThrow(id);
        String name = dto.getCategoryName().trim();
        categoryRepository.findByCategoryNameIgnoreCase(name).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Another category with name '" + name + "' already exists.");
            }
        });
        category.setCategoryName(name);
        category.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");
        return toDto(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = findCategoryOrThrow(id);
        if (questionRepository.countByCategoryId(id) > 0) {
            throw new BadRequestException("Cannot delete category because it still contains questions.");
        }
        if (quizAttemptRepository.countByCategoryId(id) > 0) {
            throw new BadRequestException("Cannot delete category because quiz attempts exist for it.");
        }
        categoryRepository.delete(category);
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private CategoryDto toDto(Category category) {
        long count = questionRepository.countByCategoryId(category.getId());
        return new CategoryDto(category.getId(), category.getCategoryName(), category.getDescription(), count);
    }
}

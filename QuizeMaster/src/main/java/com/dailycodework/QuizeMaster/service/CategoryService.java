package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.CategoryRequest;
import com.dailycodework.QuizeMaster.dto.CategoryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizSummaryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request);

    List<CategoryResponse> getAllCategories();

    PageResponse<CategoryResponse> getAllCategories(int page, int size, String sortBy, String sortDir, String search);

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);

    List<QuizSummaryResponse> getQuizzesByCategoryId(Long categoryId);
}

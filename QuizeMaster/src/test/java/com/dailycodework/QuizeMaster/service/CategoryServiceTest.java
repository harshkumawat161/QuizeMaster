package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.CategoryRequest;
import com.dailycodework.QuizeMaster.dto.CategoryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.exception.DuplicateResourceException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.CategoryRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private QuizRepository quizRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    @DisplayName("Create Category - Success")
    void testCreateCategory_Success() {
        CategoryRequest request = CategoryRequest.builder()
                .name("Database Systems")
                .description("SQL & NoSQL")
                .build();

        Category savedCategory = Category.builder()
                .id(1L)
                .name("Database Systems")
                .description("SQL & NoSQL")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .quizzes(new ArrayList<>())
                .build();

        when(categoryRepository.existsByNameIgnoreCase("Database Systems")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        CategoryResponse response = categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Database Systems", response.getName());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    @DisplayName("Create Category - Duplicate Name Throws DuplicateResourceException")
    void testCreateCategory_DuplicateName() {
        CategoryRequest request = CategoryRequest.builder()
                .name("Database Systems")
                .description("SQL & NoSQL")
                .build();

        when(categoryRepository.existsByNameIgnoreCase("Database Systems")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.createCategory(request));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Get Category By ID - Success")
    void testGetCategoryById_Success() {
        Category category = Category.builder()
                .id(1L)
                .name("Java")
                .description("Java Programming")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals("Java", response.getName());
        verify(categoryRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Get Category By ID - Not Found Throws ResourceNotFoundException")
    void testGetCategoryById_NotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(999L));
    }

    @Test
    @DisplayName("Update Category - Success")
    void testUpdateCategory_Success() {
        Category existingCategory = Category.builder()
                .id(1L)
                .name("Old Name")
                .description("Old Desc")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        CategoryRequest updateRequest = CategoryRequest.builder()
                .name("New Name")
                .description("New Desc")
                .build();

        Category updatedCategory = Category.builder()
                .id(1L)
                .name("New Name")
                .description("New Desc")
                .createdAt(existingCategory.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("New Name", 1L)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(updatedCategory);

        CategoryResponse response = categoryService.updateCategory(1L, updateRequest);

        assertNotNull(response);
        assertEquals("New Name", response.getName());
        assertEquals("New Desc", response.getDescription());
    }

    @Test
    @DisplayName("Update Category - Duplicate Name Throws DuplicateResourceException")
    void testUpdateCategory_DuplicateName() {
        Category existingCategory = Category.builder()
                .id(1L)
                .name("Current Name")
                .build();

        CategoryRequest updateRequest = CategoryRequest.builder()
                .name("Existing Other Name")
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Existing Other Name", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.updateCategory(1L, updateRequest));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Delete Category - Success")
    void testDeleteCategory_Success() {
        Category category = Category.builder().id(1L).name("DevOps").build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        doNothing().when(categoryRepository).delete(category);

        categoryService.deleteCategory(1L);

        verify(categoryRepository, times(1)).delete(category);
    }

    @Test
    @DisplayName("Delete Category - Not Found Throws ResourceNotFoundException")
    void testDeleteCategory_NotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.deleteCategory(1L));
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Get Quizzes by Category ID - Success")
    void testGetQuizzesByCategoryId_Success() {
        Category category = Category.builder().id(1L).name("Web").build();

        Quiz quiz1 = Quiz.builder()
                .id(101L)
                .title("HTML Quiz")
                .category(category)
                .difficulty(Difficulty.EASY)
                .duration(20)
                .passingPercentage(50.0)
                .maxAttempts(2)
                .status(QuizStatus.PUBLISHED)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(quizRepository.findByCategoryId(1L)).thenReturn(List.of(quiz1));

        List<QuizSummaryResponse> quizzes = categoryService.getQuizzesByCategoryId(1L);

        assertEquals(1, quizzes.size());
        assertEquals("HTML Quiz", quizzes.get(0).getTitle());
    }

    @Test
    @DisplayName("Get All Categories with Search and Pagination")
    void testGetAllCategories_SearchAndPagination() {
        Category cat = Category.builder().id(1L).name("Spring Boot").build();
        Page<Category> page = new PageImpl<>(List.of(cat));

        when(categoryRepository.findByNameContainingIgnoreCase(eq("Spring"), any(Pageable.class))).thenReturn(page);

        PageResponse<CategoryResponse> result = categoryService.getAllCategories(0, 10, "id", "asc", "Spring");

        assertEquals(1, result.getTotalElements());
        assertEquals("Spring Boot", result.getContent().get(0).getName());
    }
}

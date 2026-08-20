package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.CategoryRequest;
import com.dailycodework.QuizeMaster.dto.CategoryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.exception.DuplicateResourceException;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/admin/categories - Successful Create (201 Created)")
    void testCreateCategory_Success() throws Exception {
        CategoryRequest request = CategoryRequest.builder()
                .name("Computer Science")
                .description("All CS topics")
                .build();

        CategoryResponse response = CategoryResponse.builder()
                .id(1L)
                .name("Computer Science")
                .description("All CS topics")
                .totalQuizzes(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Category created successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Computer Science"))
                .andExpect(jsonPath("$.data.description").value("All CS topics"));

        verify(categoryService, times(1)).createCategory(any(CategoryRequest.class));
    }

    @Test
    @DisplayName("POST /api/admin/categories - Duplicate Category Name Returns 409 Conflict")
    void testCreateCategory_DuplicateName() throws Exception {
        CategoryRequest request = CategoryRequest.builder()
                .name("Database Systems")
                .description("SQL and NoSQL")
                .build();

        when(categoryService.createCategory(any(CategoryRequest.class)))
                .thenThrow(new DuplicateResourceException("Category already exists with name: Database Systems"));

        mockMvc.perform(post("/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("already exists")));
    }

    @Test
    @DisplayName("POST /api/admin/categories - Blank Name Returns 400 Bad Request")
    void testCreateCategory_BlankName() throws Exception {
        CategoryRequest invalidRequest = CategoryRequest.builder()
                .name("")
                .description("Some description")
                .build();

        mockMvc.perform(post("/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name").exists());
    }

    @Test
    @DisplayName("GET /api/admin/categories/{id} - Successful Get by ID (200 OK)")
    void testGetCategoryById_Success() throws Exception {
        CategoryResponse response = CategoryResponse.builder()
                .id(10L)
                .name("Algorithms")
                .description("Sorting, searching, dynamic programming")
                .totalQuizzes(2)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryService.getCategoryById(10L)).thenReturn(response);

        mockMvc.perform(get("/api/admin/categories/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.name").value("Algorithms"));

        verify(categoryService, times(1)).getCategoryById(10L);
    }

    @Test
    @DisplayName("GET /api/admin/categories/{id} - Not Found Returns 404")
    void testGetCategoryById_NotFound() throws Exception {
        when(categoryService.getCategoryById(9999L))
                .thenThrow(new ResourceNotFoundException("Category", "id", 9999L));

        mockMvc.perform(get("/api/admin/categories/{id}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("Category not found")));
    }

    @Test
    @DisplayName("PUT /api/admin/categories/{id} - Successful Update (200 OK)")
    void testUpdateCategory_Success() throws Exception {
        CategoryRequest updateRequest = CategoryRequest.builder()
                .name("AI & Machine Learning")
                .description("Updated description")
                .build();

        CategoryResponse updatedResponse = CategoryResponse.builder()
                .id(5L)
                .name("AI & Machine Learning")
                .description("Updated description")
                .totalQuizzes(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryService.updateCategory(eq(5L), any(CategoryRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/admin/categories/{id}", 5L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(5))
                .andExpect(jsonPath("$.data.name").value("AI & Machine Learning"))
                .andExpect(jsonPath("$.data.description").value("Updated description"));

        verify(categoryService, times(1)).updateCategory(eq(5L), any(CategoryRequest.class));
    }

    @Test
    @DisplayName("PUT /api/admin/categories/{id} - Update Not Found Returns 404")
    void testUpdateCategory_NotFound() throws Exception {
        CategoryRequest updateRequest = CategoryRequest.builder()
                .name("Cloud Computing")
                .description("AWS, GCP, Azure")
                .build();

        when(categoryService.updateCategory(eq(8888L), any(CategoryRequest.class)))
                .thenThrow(new ResourceNotFoundException("Category", "id", 8888L));

        mockMvc.perform(put("/api/admin/categories/{id}", 8888L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("DELETE /api/admin/categories/{id} - Successful Delete (200 OK)")
    void testDeleteCategory_Success() throws Exception {
        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/admin/categories/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Category deleted successfully"));

        verify(categoryService, times(1)).deleteCategory(1L);
    }

    @Test
    @DisplayName("DELETE /api/admin/categories/{id} - Delete Not Found Returns 404")
    void testDeleteCategory_NotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Category", "id", 7777L))
                .when(categoryService).deleteCategory(7777L);

        mockMvc.perform(delete("/api/admin/categories/{id}", 7777L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET /api/admin/categories - Get All Categories with Pagination and Search")
    void testGetAllCategories_WithPaginationAndSearch() throws Exception {
        CategoryResponse cat1 = CategoryResponse.builder().id(1L).name("Java Basics").build();
        CategoryResponse cat2 = CategoryResponse.builder().id(2L).name("Java Advanced").build();

        PageResponse<CategoryResponse> pageResponse = PageResponse.<CategoryResponse>builder()
                .content(List.of(cat1, cat2))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(2)
                .totalPages(1)
                .isFirst(true)
                .isLast(true)
                .build();

        when(categoryService.getAllCategories(0, 10, "id", "asc", "Java"))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/admin/categories")
                        .param("search", "Java")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
                        .param("sortDir", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    @DisplayName("GET /api/admin/categories/{id}/quizzes - View Quizzes Belonging to Category")
    void testGetQuizzesByCategoryId() throws Exception {
        QuizSummaryResponse quiz1 = QuizSummaryResponse.builder()
                .id(1L)
                .title("HTML5 & CSS3 Quiz")
                .difficulty(Difficulty.EASY)
                .duration(20)
                .passingPercentage(60.0)
                .maxAttempts(2)
                .status(QuizStatus.PUBLISHED)
                .totalQuestions(10)
                .build();

        QuizSummaryResponse quiz2 = QuizSummaryResponse.builder()
                .id(2L)
                .title("React.js Quiz")
                .difficulty(Difficulty.MEDIUM)
                .duration(45)
                .passingPercentage(75.0)
                .maxAttempts(3)
                .status(QuizStatus.PUBLISHED)
                .totalQuestions(15)
                .build();

        when(categoryService.getQuizzesByCategoryId(5L)).thenReturn(List.of(quiz1, quiz2));

        mockMvc.perform(get("/api/admin/categories/{id}/quizzes", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].title").value("HTML5 & CSS3 Quiz"))
                .andExpect(jsonPath("$.data[1].title").value("React.js Quiz"));

        verify(categoryService, times(1)).getQuizzesByCategoryId(5L);
    }
}

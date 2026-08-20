package com.dailycodework.QuizeMaster.exception;

import com.dailycodework.QuizeMaster.dto.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private HttpServletRequest request;

    @Test
    @DisplayName("Handle ResourceNotFoundException - 404 Not Found")
    void testHandleResourceNotFoundException() {
        when(request.getRequestURI()).thenReturn("/api/categories/999");
        ResourceNotFoundException ex = new ResourceNotFoundException("Category", "id", 999L);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResourceNotFoundException(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertEquals(404, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Category not found"));
    }

    @Test
    @DisplayName("Handle EntityNotFoundException - 404 Not Found")
    void testHandleEntityNotFoundException() {
        when(request.getRequestURI()).thenReturn("/api/quizzes/999");
        EntityNotFoundException ex = new EntityNotFoundException("Entity not found");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResourceNotFoundException(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(404, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Handle DuplicateResourceException - 409 Conflict")
    void testHandleDuplicateResourceException() {
        when(request.getRequestURI()).thenReturn("/api/categories");
        DuplicateResourceException ex = new DuplicateResourceException("Category", "name", "Java");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDuplicateResourceException(ex, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(409, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("Handle DataIntegrityViolationException - 409 Conflict")
    void testHandleDataIntegrityViolationException() {
        when(request.getRequestURI()).thenReturn("/api/quizzes");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("Constraint violation");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDataIntegrityViolationException(ex, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(409, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Handle BadRequestException - 400 Bad Request")
    void testHandleBadRequestException() {
        when(request.getRequestURI()).thenReturn("/api/quizzes/1/publish");
        BadRequestException ex = new BadRequestException("Cannot publish quiz with 0 questions");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBadRequestException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Cannot publish quiz with 0 questions", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Handle BadCredentialsException - 401 Unauthorized")
    void testHandleBadCredentialsException() {
        when(request.getRequestURI()).thenReturn("/api/auth/login");
        BadCredentialsException ex = new BadCredentialsException("Bad credentials");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBadCredentialsException(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(401, response.getBody().getStatus());
        assertEquals("Invalid email or password", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Handle AuthenticationException - 401 Unauthorized")
    void testHandleAuthenticationException() {
        when(request.getRequestURI()).thenReturn("/api/student/quizzes");
        AuthenticationException ex = new AuthenticationException("Full authentication is required") {};

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleAuthenticationException(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(401, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Handle AccessDeniedException - 403 Forbidden")
    void testHandleAccessDeniedException() {
        when(request.getRequestURI()).thenReturn("/api/admin/users");
        AccessDeniedException ex = new AccessDeniedException("Access is denied");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleAccessDeniedException(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(403, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Access denied"));
    }

    @Test
    @DisplayName("Handle DisabledException - 403 Forbidden")
    void testHandleDisabledException() {
        when(request.getRequestURI()).thenReturn("/api/auth/login");
        DisabledException ex = new DisabledException("User is disabled");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDisabledOrLockedException(ex, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(403, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Handle HttpRequestMethodNotSupportedException - 405 Method Not Allowed")
    void testHandleMethodNotSupported() {
        when(request.getRequestURI()).thenReturn("/api/student/quizzes");
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("POST");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleMethodNotSupported(ex, request);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(405, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Handle Generic Unexpected Exception - 500 Internal Server Error (Sanitized)")
    void testHandleGenericException() {
        when(request.getRequestURI()).thenReturn("/api/categories");
        RuntimeException ex = new RuntimeException("Sensitive database stacktrace details");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGenericException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals(500, response.getBody().getStatus());
        assertFalse(response.getBody().getMessage().contains("Sensitive database"));
        assertTrue(response.getBody().getMessage().contains("unexpected error occurred"));
    }
}

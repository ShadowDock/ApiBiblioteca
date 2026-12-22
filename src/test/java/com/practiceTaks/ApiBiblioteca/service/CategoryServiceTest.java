package com.practiceTaks.ApiBiblioteca.service;

import com.practiceTaks.ApiBiblioteca.domain.Category;
import com.practiceTaks.ApiBiblioteca.dtos.mapper.CategoryMapper;
import com.practiceTaks.ApiBiblioteca.dtos.request.CategoryRequest;
import com.practiceTaks.ApiBiblioteca.dtos.response.CategoryResponse;
import com.practiceTaks.ApiBiblioteca.exception.BusinessException;
import com.practiceTaks.ApiBiblioteca.exception.ResourceNotFoundException;
import com.practiceTaks.ApiBiblioteca.repository.BookRepository;
import com.practiceTaks.ApiBiblioteca.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void findById_shouldThrowResourceNotFoundException_whenCategoryIsNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.findById(1L));
    }

    @Test
    void create_shouldThrowBusinessException_whenCategoryAlreadyExists() {
        CategoryRequest categoryRequest = new CategoryRequest("Classic");

        when(categoryRepository.existsByName("Classic")).thenReturn(true);

        assertThrows(BusinessException.class, () -> categoryService.create(categoryRequest));

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void create_shouldReturnCategory_whenCategoryIsCreated() {
        CategoryRequest categoryRequest = new CategoryRequest("Classic");

        Category category = new Category();
        category.setName("Classic");

        CategoryResponse expectedResponse = new CategoryResponse(
                1L, "Classic"
        );

        when(categoryRepository.save(any())).thenReturn(category);
        when(categoryRepository.existsByName("Classic")).thenReturn(false);
        when(categoryMapper.toEntity(categoryRequest)).thenReturn(category);
        when(categoryMapper.toResponse(any())).thenReturn(expectedResponse);

        CategoryResponse response = categoryService.create(categoryRequest);

        assertNotNull(response);
        assertEquals("Classic", response.name());
        verify(categoryRepository).save(any());
    }

    @Test
    void update_shouldUpdatedCategory_whenTheNameIsSame() {
        CategoryRequest categoryRequest = new CategoryRequest("Classic");

        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Classic");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));

        assertDoesNotThrow(() -> categoryService.update(1L, categoryRequest));
        verify(categoryRepository, never()).existsByName("Classic");
    }

    @Test
    void update_shouldThrowBusinessException_whenCategoryIsAlreadyExists() {
        CategoryRequest categoryRequest = new CategoryRequest("Classic");

        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("Fantasy");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.existsByName("Classic")).thenReturn(true);

        assertThrows(BusinessException.class, () -> categoryService.update(1L, categoryRequest));
        verify(categoryMapper, never()).update(any(), any());
    }

    @Test
    void delete_shouldDontDeleteCategory_whenCategoryIsUsed() {
        Category category = new Category();
        category.setId(1L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(bookRepository.existsByCategoriesId(category.getId())).thenReturn(true);

        assertThrows(BusinessException.class, () -> categoryService.delete(1L));
        verify(categoryRepository, never()).delete(any());
    }

}

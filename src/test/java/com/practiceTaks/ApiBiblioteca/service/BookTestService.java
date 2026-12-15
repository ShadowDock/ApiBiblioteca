package com.practiceTaks.ApiBiblioteca.service;

import com.practiceTaks.ApiBiblioteca.domain.Author;
import com.practiceTaks.ApiBiblioteca.domain.Book;
import com.practiceTaks.ApiBiblioteca.domain.Category;
import com.practiceTaks.ApiBiblioteca.dtos.mapper.BookMapper;
import com.practiceTaks.ApiBiblioteca.dtos.request.BookRequest;
import com.practiceTaks.ApiBiblioteca.dtos.response.BookResponse;
import com.practiceTaks.ApiBiblioteca.exception.BusinessException;
import com.practiceTaks.ApiBiblioteca.exception.ResourceNotFoundException;
import com.practiceTaks.ApiBiblioteca.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookTestService {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private BookMapper bookMapper;
    @InjectMocks
    private BookService bookService;
    @Mock
    private AuthorService authorService;
    @Mock
    private CategoryService categoryService;

    @Test
    void create_shouldThrowBusinessException_whenIsbnAlreadyExists() {
        //Arrange
        BookRequest request = new BookRequest(
                "1984", "9780451524935", 1949, 3L, Set.of(2L)
        );
        when(bookRepository.existsByIsbn("9780451524935")).thenReturn(true);

        //Act + Assert
        assertThrows(BusinessException.class, () -> bookService.create(request));

        verify(bookRepository, never()).save(any());

    }

    @Test
    void findById_shouldThrowResourceNotFoundException_whenBookIdDoesNotExist() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.findById(1L));
    }

    @Test
    void create_shouldThrowResourceNotFoundException_whenAuthorOfTheBookDoesNotExist() {
        BookRequest request = new BookRequest(
                "1984", "99999999", 1949, 99L, Set.of(2L)
        );

        when(bookRepository.existsByIsbn("99999999")).thenReturn(false);

        when(authorService.findAuthorOrThrow(99L)).thenThrow(new ResourceNotFoundException("Author not found"));

        assertThrows(ResourceNotFoundException.class, () -> bookService.create(request));

        verify(bookRepository, never()).save(any());
    }

    @Test
    void create_shouldReturnBookResponse_whenDataIsValid() {
        BookRequest request = new BookRequest(
                "1984", "99999999", 1949, 99L, Set.of(99L)
        );

        Author author = new Author();
        author.setId(99L);
        author.setName("Author Name");

        Category category = new  Category();
        category.setId(99L);
        category.setName("Category Name");

        Book book = new Book();
        book.setTitle("1984");

        BookResponse expectedResponse = new BookResponse(
                1L, "1984", "99999999", 1949, "Geroge Well", Set.of("Classic")
        );

        when(bookRepository.existsByIsbn("99999999")).thenReturn(false);
        when(authorService.findAuthorOrThrow(99L)).thenReturn(author);
        when(categoryService.findCategoryOrThrow(99L)).thenReturn(category);
        when(bookMapper.toEntity(request)).thenReturn(book);
        when(bookMapper.toResponse(any())).thenReturn(expectedResponse);

        BookResponse actualResponse = bookService.create(request);

        assertNotNull(actualResponse);
        assertEquals("1984", actualResponse.title());
        verify(bookRepository).save(any());
    }

    @Test
    void update_shouldUpdateBook_whenIsbnIsTheSame() {
        BookRequest request = new BookRequest(
                "1984", "1234", 1949, 99L, Set.of(99L)
        );

        Book existingBook = new Book();
        existingBook.setId(1L);
        existingBook.setIsbn("1234");

        Author author = new Author();
        author.setId(99L);
        author.setName("Author Name");

        Category category = new  Category();
        category.setId(99L);
        category.setName("Category Name");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        when(authorService.findAuthorOrThrow(99L)).thenReturn(author);
        when(categoryService.findCategoryOrThrow(99L)).thenReturn(category);

        assertDoesNotThrow(() -> bookService.update(1L, request));
        verify(bookRepository, never()).existsByIsbn(any());

    }

}

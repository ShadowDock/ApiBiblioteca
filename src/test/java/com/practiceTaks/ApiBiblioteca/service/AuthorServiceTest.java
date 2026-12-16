package com.practiceTaks.ApiBiblioteca.service;

import com.practiceTaks.ApiBiblioteca.domain.Author;
import com.practiceTaks.ApiBiblioteca.domain.Book;
import com.practiceTaks.ApiBiblioteca.dtos.mapper.AuthorMapper;
import com.practiceTaks.ApiBiblioteca.exception.BusinessException;
import com.practiceTaks.ApiBiblioteca.exception.ResourceNotFoundException;
import com.practiceTaks.ApiBiblioteca.repository.AuthorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private AuthorMapper authorMapper;
    @InjectMocks
    private AuthorService authorService;

    @Test
    void findById_shouldThrowResourceNotFoundException_whenAuthorIdNotFound() {
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authorService.findById(1L));
    }

    @Test
    void delete_shouldDBusinessException_whenAuthorIsAlreadyUsedByABook() {
        Author author = new Author();
        author.setId(1L);
        author.getBooks().add(new Book());

        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        assertThrows(BusinessException.class, () -> authorService.deleteById(1L));
        verify(authorRepository, never()).delete(author);
    }

    @Test
    void delete_shouldDeleteAuthorIsSucessfully() {
        Author author = new Author();
        author.setId(1L);

        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        assertDoesNotThrow(() -> authorService.deleteById(1L));
        verify(authorRepository).delete(author);
    }
}

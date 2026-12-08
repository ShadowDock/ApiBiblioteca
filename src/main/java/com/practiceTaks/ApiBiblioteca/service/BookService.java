package com.practiceTaks.ApiBiblioteca.service;

import com.practiceTaks.ApiBiblioteca.domain.Author;
import com.practiceTaks.ApiBiblioteca.domain.Book;
import com.practiceTaks.ApiBiblioteca.domain.Category;
import com.practiceTaks.ApiBiblioteca.dtos.mapper.BookMapper;
import com.practiceTaks.ApiBiblioteca.dtos.request.BookRequest;
import com.practiceTaks.ApiBiblioteca.dtos.response.BookResponse;
import com.practiceTaks.ApiBiblioteca.exception.BusinessException;
import com.practiceTaks.ApiBiblioteca.exception.ResourceNotFoundException;
import com.practiceTaks.ApiBiblioteca.repository.AuthorRepository;
import com.practiceTaks.ApiBiblioteca.repository.BookRepository;
import com.practiceTaks.ApiBiblioteca.repository.BookSpecifications;
import com.practiceTaks.ApiBiblioteca.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final BookMapper bookMapper;

    @Transactional(readOnly = true)
    public List<BookResponse> findAllBooksByAuthorId(Long authorId) {
        authorService.findAuthorOrThrow(authorId);

        return bookRepository.findByAuthorId(authorId)
                .stream()
                .map(bookMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        Book book = findBookOrThrow(id);
        return bookMapper.toResponse(book);
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> findAll(String title, Long authorId, Long categoryId, Pageable pageable) {
        Specification<Book> spec = Specification.allOf(
                BookSpecifications.titleContains(title),
                BookSpecifications.hasAuthor(authorId),
                BookSpecifications.hasCategories(categoryId)
        );


        return bookRepository.findAll(spec, pageable)
                .map(bookMapper::toResponse);
    }

    @Transactional
    public BookResponse create(BookRequest bookRequest) {

        if(bookRepository.existsByIsbn(bookRequest.isbn())) {
            throw new BusinessException("ISBN " + bookRequest.isbn() + " already exists");
        }

        Author author = authorService.findAuthorOrThrow(bookRequest.authorId());
        Set<Category> categories = bookRequest.categoryId()
                .stream()
                .map(categoryService::findCategoryOrThrow)
                .collect(Collectors.toSet());
        Book book = bookMapper.toEntity(bookRequest);

        book.setAuthor(author);
        book.setCategories(categories);

        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest bookRequest) {
        Book book = findBookOrThrow(id);

        boolean isbnChanged = !bookRequest.isbn().equals(book.getIsbn());

        if(isbnChanged && bookRepository.existsByIsbn(bookRequest.isbn())) {
            throw new BusinessException("ISBN " + bookRequest.isbn() + " already exists");
        }

        Author author = authorService.findAuthorOrThrow(bookRequest.authorId());
        Set<Category> categories = bookRequest.categoryId()
                .stream()
                .map(categoryService::findCategoryOrThrow)
                .collect(Collectors.toSet());
        bookMapper.updateBook(book,bookRequest);

        book.setAuthor(author);
        book.setCategories(categories);

        return bookMapper.toResponse(book);
    }

    @Transactional
    public void deleteById(Long id) {
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
    }

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }
}

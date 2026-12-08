package com.practiceTaks.ApiBiblioteca.repository;

import com.practiceTaks.ApiBiblioteca.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    List<Book> findByAuthorId(Long authorId);

    boolean existsByCategoriesId(Long categoryId);

}

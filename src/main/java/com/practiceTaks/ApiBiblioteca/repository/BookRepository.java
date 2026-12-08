package com.practiceTaks.ApiBiblioteca.repository;

import com.practiceTaks.ApiBiblioteca.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {



    boolean existsByIsbn(String isbn);

    List<Book> findByAuthorId(Long authorId);

    boolean existsByCategoriesId(Long categoryId);

}

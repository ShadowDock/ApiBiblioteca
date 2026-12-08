package com.practiceTaks.ApiBiblioteca.repository;

import com.practiceTaks.ApiBiblioteca.domain.Book;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class BookSpecifications {

    public static Specification<Book> titleContains(String title) {
        return(root, query, criteriaBuilder) -> {
            if(title == null || title.isBlank()) {
                return null;
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("title")),
                    "%" + title.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Book> hasAuthor(Long authorId) {
        return(root, query, criteriaBuilder) ->  {
            if(authorId == null) {
                return null;
            }
            return criteriaBuilder.equal(root.get("author").get("Id"), authorId);
        };
    }

    public static Specification<Book> hasCategories(Long categoryId) {
        return(root, query, criteriaBuilder) -> {
            if(categoryId == null) {
                return null;
            }

            query.distinct(true);



            return  criteriaBuilder.equal(root.join("categories").get("Id"), categoryId);
        };
    }
}

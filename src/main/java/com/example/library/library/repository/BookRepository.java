package com.example.library.library.repository;

import com.example.library.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book,String > {
    @Query("""
        SELECT b FROM Book b
        WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
        AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%')))
        AND (:publishYear IS NULL OR b.publishYear = :publishYear)
        AND (:publisher IS NULL OR LOWER(b.publisher) LIKE LOWER(CONCAT('%', :publisher, '%')))
    """)
    List<Book> searchBooks(
            @Param("title") String title,
            @Param("author") String author,
            @Param("publishYear") Integer publishYear,
            @Param("publisher") String publisher
    );


}

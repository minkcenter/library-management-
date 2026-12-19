package com.example.library.library.repository;

import com.example.library.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book,String > {



}

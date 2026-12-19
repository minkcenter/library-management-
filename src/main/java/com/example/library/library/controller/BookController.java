package com.example.library.library.controller;

import com.example.library.library.DTO.BookRequest;
import com.example.library.library.entity.Book;
import com.example.library.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Book> getAllBook(){
        return bookService.getAllBooks();
    }

    @GetMapping("/demo")
    public Book getBook(){

        Book book1 = new Book();
        book1.setAuthor("dang van minh ");
        book1.setTitle("hoc spring boot tu con so 0");
        book1.setPublisher("dang van minh");
        book1.setPublishYear(2026);
        return book1;
    }
    @GetMapping("/{isbn}")
    public Book getBookBYIsbn(@PathVariable String isbn){
        return bookService.getBookByIsbn(isbn);
    }

    @PostMapping
    public Book createBook(@Valid @RequestBody BookRequest request){
        return bookService.createBook(request);
    }

}

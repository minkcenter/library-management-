package com.example.library.library.controller;

import com.example.library.library.DTO.BookRequest;
import com.example.library.library.DTO.BookUpdateRequest;
import com.example.library.library.entity.Book;
import com.example.library.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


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

    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam(required = false) String title,
                                  @RequestParam(required = false) String author,
                                  @RequestParam(required = false) Integer publishYear,
                                  @RequestParam(required = false) String publisher) {
        return bookService.searchBooks(
                title,
                author,
                publishYear,
                publisher
        );
    }
    @GetMapping("/{isbn}")
    public Book getBookBYIsbn(@PathVariable String isbn){
        return bookService.getBookByIsbn(isbn);
    }

    @PostMapping
    public Book createBook(@Valid @RequestBody BookRequest request){
        return bookService.createBook(request);
    }
    @PutMapping("/{isbn}")
    public Book updateBook(@PathVariable String isbn,
                           @Valid @RequestBody BookUpdateRequest request) {
        return bookService.updateBook(isbn, request);
    }
    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookService.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }

}

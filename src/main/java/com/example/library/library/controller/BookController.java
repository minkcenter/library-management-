package com.example.library.library.controller;

import com.example.library.library.DTO.Request.BookPatchRequest;
import com.example.library.library.DTO.Request.BookRequest;
import com.example.library.library.DTO.Request.BookUpdateRequest;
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

    // Lấy toàn bộ danh sách sách
    @GetMapping
    public List<Book> getAllBook() {
        return bookService.getAllBooks();
    }

    // Demo
    @GetMapping("/demo")
    public Book getBook() {
        Book book1 = new Book();
        book1.setIsbn("DEMO-001");
        book1.setAuthor("dang van minh");
        book1.setTitle("hoc spring boot tu con so 0");
        book1.setPublisher("dang van minh");
        book1.setPublishYear(2026);
        return book1;
    }

    // Tìm kiếm sách theo thông tin
    @GetMapping("/search")
    public List<Book> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer publishYear,
            @RequestParam(required = false) String publisher
    ) {
        return bookService.searchBooks(
                title,
                author,
                publishYear,
                publisher
        );
    }

    // Tìm sách theo bookId
    @GetMapping("/{bookId}")
    public Book getBookById(@PathVariable Long bookId) {
        return bookService.getBookById(bookId);
    }

    // Thêm sách
    @PostMapping
    public Book createBook(@Valid @RequestBody BookRequest request) {
        return bookService.createBook(request);
    }

    // Cập nhật sách theo bookId
    @PutMapping("/{bookId}")
    public Book updateBook(
            @PathVariable Long bookId,
            @Valid @RequestBody BookUpdateRequest request
    ) {
        return bookService.updateBook(bookId, request);
    }
    // Cập nhật một phần thông tin sách theo bookId
    @PatchMapping("/{bookId}")
    public Book patchBook(
            @PathVariable Long bookId,
            @Valid @RequestBody BookPatchRequest request
    ) {
        return bookService.patchBook(bookId, request);
    }

    // Xóa sách theo bookId
    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long bookId) {
        bookService.deleteBook(bookId);
        return ResponseEntity.noContent().build();
    }
}
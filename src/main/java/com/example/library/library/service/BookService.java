package com.example.library.library.service;

import com.example.library.library.DTO.BookRequest;
import com.example.library.library.DTO.BookUpdateRequest;
import com.example.library.library.entity.Book;
import com.example.library.library.repository.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    // Constructor
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Lấy toàn bộ danh sách sách
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // Lấy một quyển sách theo ISBN
    public Book getBookByIsbn(String isbn) {
        return bookRepository.findById(isbn)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Không tìm thấy sách!"
                        )
                );
    }
    public List<Book> searchBooks(
            String title,
            String author,
            Integer publishYear,
            String publisher
    ) {
        return bookRepository.searchBooks(
                title,
                author,
                publishYear,
                publisher
        );
    }

    // Thêm sách mới
    public Book createBook(BookRequest request) {

        if (bookRepository.existsById(request.getIsbn())) {
            throw new RuntimeException("ISBN đã tồn tại!");
        }

        Book book = new Book();

        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublishYear(request.getPublishYear());
        book.setAvailable(true);

        return bookRepository.save(book);
    }

    // Cập nhật thông tin sách
    public Book updateBook(String isbn, BookUpdateRequest request) {

        Book book = getBookByIsbn(isbn);

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setPublishYear(request.getPublishYear());

        return bookRepository.save(book);
    }

    //  Xóa sách
    public void deleteBook(String isbn) {

        if (!bookRepository.existsById(isbn)) {
            throw new RuntimeException("Không tìm thấy sách để xóa!");
        }

        bookRepository.deleteById(isbn);
    }
}
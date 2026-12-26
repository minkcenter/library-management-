package com.example.library.library.service;

import com.example.library.library.DTO.Request.BookPatchRequest;
import com.example.library.library.DTO.Request.BookRequest;
import com.example.library.library.DTO.Request.BookUpdateRequest;
import com.example.library.library.entity.Book;
import com.example.library.library.repository.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Lấy toàn bộ danh sách sách
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // Tìm sách theo bookId
    public Book getBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy sách!"
                ));
    }

    // Tìm kiếm sách theo thông tin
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

        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "ISBN đã tồn tại!"
            );
        }

        Book book = new Book();

        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setPublishYear(request.getPublishYear());
        book.setAvailable(true);

        return bookRepository.save(book);
    }

    // Cập nhật thông tin sách theo bookId
    public Book updateBook(Long bookId, BookUpdateRequest request) {

        Book book = getBookById(bookId);

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setPublishYear(request.getPublishYear());

        return bookRepository.save(book);
    }
    // Cập nhật một phần thông tin sách
    public Book patchBook(Long bookId, BookPatchRequest request) {

        Book book = getBookById(bookId);

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }

        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }

        if (request.getPublisher() != null) {
            book.setPublisher(request.getPublisher());
        }

        if (request.getPublishYear() != null) {
            book.setPublishYear(request.getPublishYear());
        }

        return bookRepository.save(book);
    }

    // Xóa sách theo bookId
    public void deleteBook(Long bookId) {
        Book book = getBookById(bookId);
        bookRepository.delete(book);
    }
}
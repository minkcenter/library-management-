package com.example.library.library.controller;

import com.example.library.library.DTO.BookRequest;
import com.example.library.library.entity.Book;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    @GetMapping("/test")
    public String test(){
        return "ok";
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
    @PostMapping
    public String createBook(@Valid @RequestBody BookRequest request){
        return "hợp lệ ";
    }

}

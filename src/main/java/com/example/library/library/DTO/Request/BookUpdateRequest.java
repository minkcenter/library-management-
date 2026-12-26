package com.example.library.library.DTO.Request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookUpdateRequest {

    @NotBlank(message = "Title không được để trống")
    @Size(max = 100, message = "Title không được vượt quá 100 ký tự")
    private String title;

    @NotBlank(message = "Author không được để trống")
    @Size(max = 100, message = "Author không được vượt quá 100 ký tự")
    private String author;

    @NotBlank(message = "Publisher không được để trống")
    @Size(max = 100, message = "Publisher không được vượt quá 100 ký tự")
    private String publisher;

    @NotNull(message = "Phải có năm xuất bản")
    @Min(value = 1444, message = "Năm xuất bản không hợp lệ")
    @Max(value = 2026, message = "Năm xuất bản không được vượt quá 2026")
    private Integer publishYear;
}
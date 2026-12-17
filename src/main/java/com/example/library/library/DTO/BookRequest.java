package com.example.library.library.DTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.aspectj.bridge.Message;

@Getter
@Setter
public class BookRequest {
    @NotBlank(message = "ISBN không được để trống !")
    @Size(max = 13,min = 10,message = "ISBN phải từ 10-13 số ")
    private String isbn;

    @NotBlank(message = "Title không được bỏ trống ")
    @Size(max = 100,message = "Title quá dài ")
    private String title;

    @NotBlank(message = " author không đươc bỏ trống ")
    @Size(max = 100, message = "tên author")
    private String author;

    @NotNull(message = "phải có năm xuất bản ")
    @Max(2026)
    @Min(1444)
    private int publishYear;
}

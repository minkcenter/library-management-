package com.example.library.library.DTO.Request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookPatchRequest {

    @Size(max = 100)
    private String title;

    @Size(max = 100)
    private String author;

    @Size(max = 100)
    private String publisher;

    @Min(1444)
    @Max(2026)
    private Integer publishYear;
}
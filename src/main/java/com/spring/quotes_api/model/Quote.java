package com.spring.quotes_api.model;

import jakarta.validation.constraints.NotBlank;

public record Quote(
        Long id,
        @NotBlank(message = "Quote text cannot be blank") String text,
        @NotBlank(message = "Author cannot be blank") String author) {
}

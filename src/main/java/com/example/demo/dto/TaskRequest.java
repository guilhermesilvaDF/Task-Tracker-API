package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 255, message = "title must have at most 255 characters")
        String title,

        @Size(max = 1000, message = "description must have at most 1000 characters")
        String description,

        Boolean completed
) {
    public TaskRequest {
        if (completed == null) {
            completed = false;
        }
    }
}
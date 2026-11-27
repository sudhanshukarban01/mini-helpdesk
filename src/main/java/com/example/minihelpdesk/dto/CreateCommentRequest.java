package com.example.minihelpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(

        @NotBlank(message = "Comment body is required")
        @Size(max = 2000, message = "Comment must not exceed 2000 characters")
        String body

) {
}

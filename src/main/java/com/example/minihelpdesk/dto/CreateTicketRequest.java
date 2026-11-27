package com.example.minihelpdesk.dto;





import  jakarta.validation.constraints.NotBlank;
import  jakarta.validation.constraints.Size;

public record CreateTicketRequest (
    @NotBlank (message = "Title is required")
    @Size(max = 100,message = "Title must not exceed 100 characters")
    String title,

    @NotBlank (message = "Description is required")
    @Size (max = 2000,message = "Description must not exceed 2000 character")
    String description
){

}

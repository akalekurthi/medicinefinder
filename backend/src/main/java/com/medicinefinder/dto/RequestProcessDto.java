package com.medicinefinder.dto;

import jakarta.validation.constraints.*;

public class RequestProcessDto {
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(APPROVED|REJECTED|COMPLETED|CANCELLED)$", 
             message = "Status must be APPROVED, REJECTED, COMPLETED, or CANCELLED")
    private String status;
    
    private String notes;

    // Default constructor
    public RequestProcessDto() {}

    // Constructor with fields
    public RequestProcessDto(String status, String notes) {
        this.status = status;
        this.notes = notes;
    }

    // Getters and Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "RequestProcessDto{" +
                "status='" + status + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
} 
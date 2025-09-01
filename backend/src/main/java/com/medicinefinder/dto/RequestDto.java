package com.medicinefinder.dto;

import jakarta.validation.constraints.*;

public class RequestDto {
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotNull(message = "Pharmacy ID is required")
    private Long pharmacyId;
    
    @NotNull(message = "Medicine ID is required")
    private Long medicineId;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
    
    @NotBlank(message = "Request type is required")
    @Pattern(regexp = "^(PURCHASE|RESTOCK|SOS)$", message = "Request type must be PURCHASE, RESTOCK, or SOS")
    private String requestType;
    
    @NotNull(message = "Urgency level is required")
    @Min(value = 1, message = "Urgency level must be between 1 and 10")
    @Max(value = 10, message = "Urgency level must be between 1 and 10")
    private Integer urgencyLevel;
    
    private String notes;

    // Default constructor
    public RequestDto() {}

    // Constructor with all fields
    public RequestDto(Long userId, Long pharmacyId, Long medicineId, Integer quantity, 
                     String requestType, Integer urgencyLevel, String notes) {
        this.userId = userId;
        this.pharmacyId = pharmacyId;
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.requestType = requestType;
        this.urgencyLevel = urgencyLevel;
        this.notes = notes;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(Long pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public Integer getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(Integer urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "RequestDto{" +
                "userId=" + userId +
                ", pharmacyId=" + pharmacyId +
                ", medicineId=" + medicineId +
                ", quantity=" + quantity +
                ", requestType='" + requestType + '\'' +
                ", urgencyLevel=" + urgencyLevel +
                ", notes='" + notes + '\'' +
                '}';
    }
} 
package com.medicinefinder.dto;

import jakarta.validation.constraints.*;

public class StockUpdateDto {
    
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    // Default constructor
    public StockUpdateDto() {}

    // Constructor with quantity
    public StockUpdateDto(Integer quantity) {
        this.quantity = quantity;
    }

    // Getter and Setter
    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "StockUpdateDto{" +
                "quantity=" + quantity +
                '}';
    }
} 
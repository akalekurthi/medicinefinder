package com.medicinefinder.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class SOSRequestDto {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "Quantity needed is required")
    @Positive(message = "Quantity needed must be positive")
    private Integer quantityNeeded;

    @NotNull(message = "Urgency level is required")
    @Min(value = 1, message = "Urgency level must be between 1 and 10")
    @Max(value = 10, message = "Urgency level must be between 1 and 10")
    private Integer urgencyLevel;

    private String notes;

    private String contactPreference;

    private Long preferredPharmacyId;

    // Constructors
    public SOSRequestDto() {}

    public SOSRequestDto(Long userId, Long medicineId, Integer quantityNeeded, 
                        Integer urgencyLevel, String notes, String contactPreference, 
                        Long preferredPharmacyId) {
        this.userId = userId;
        this.medicineId = medicineId;
        this.quantityNeeded = quantityNeeded;
        this.urgencyLevel = urgencyLevel;
        this.notes = notes;
        this.contactPreference = contactPreference;
        this.preferredPharmacyId = preferredPharmacyId;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public Integer getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(Integer quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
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

    public String getContactPreference() {
        return contactPreference;
    }

    public void setContactPreference(String contactPreference) {
        this.contactPreference = contactPreference;
    }

    public Long getPreferredPharmacyId() {
        return preferredPharmacyId;
    }

    public void setPreferredPharmacyId(Long preferredPharmacyId) {
        this.preferredPharmacyId = preferredPharmacyId;
    }

    @Override
    public String toString() {
        return "SOSRequestDto{" +
                "userId=" + userId +
                ", medicineId=" + medicineId +
                ", quantityNeeded=" + quantityNeeded +
                ", urgencyLevel=" + urgencyLevel +
                ", notes='" + notes + '\'' +
                ", contactPreference='" + contactPreference + '\'' +
                ", preferredPharmacyId=" + preferredPharmacyId +
                '}';
    }
} 
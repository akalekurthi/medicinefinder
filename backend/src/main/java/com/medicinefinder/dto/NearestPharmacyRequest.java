package com.medicinefinder.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class NearestPharmacyRequest {

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "User latitude is required")
    private Double userLatitude;

    @NotNull(message = "User longitude is required")
    private Double userLongitude;

    @Positive(message = "Quantity needed must be positive")
    private Integer quantityNeeded = 1;

    @Positive(message = "Max distance must be positive")
    private Double maxDistance = 50.0; // Default 50km

    @Positive(message = "Max results must be positive")
    private Integer maxResults = 10; // Default 10 results

    // Constructors
    public NearestPharmacyRequest() {}

    public NearestPharmacyRequest(Long medicineId, Double userLatitude, Double userLongitude, 
                                 Integer quantityNeeded, Double maxDistance, Integer maxResults) {
        this.medicineId = medicineId;
        this.userLatitude = userLatitude;
        this.userLongitude = userLongitude;
        this.quantityNeeded = quantityNeeded;
        this.maxDistance = maxDistance;
        this.maxResults = maxResults;
    }

    // Getters and Setters
    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public Double getUserLatitude() {
        return userLatitude;
    }

    public void setUserLatitude(Double userLatitude) {
        this.userLatitude = userLatitude;
    }

    public Double getUserLongitude() {
        return userLongitude;
    }

    public void setUserLongitude(Double userLongitude) {
        this.userLongitude = userLongitude;
    }

    public Integer getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(Integer quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
    }

    public Double getMaxDistance() {
        return maxDistance;
    }

    public void setMaxDistance(Double maxDistance) {
        this.maxDistance = maxDistance;
    }

    public Integer getMaxResults() {
        return maxResults;
    }

    public void setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
    }

    @Override
    public String toString() {
        return "NearestPharmacyRequest{" +
                "medicineId=" + medicineId +
                ", userLatitude=" + userLatitude +
                ", userLongitude=" + userLongitude +
                ", quantityNeeded=" + quantityNeeded +
                ", maxDistance=" + maxDistance +
                ", maxResults=" + maxResults +
                '}';
    }
} 
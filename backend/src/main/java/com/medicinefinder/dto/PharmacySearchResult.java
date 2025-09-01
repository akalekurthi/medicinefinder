package com.medicinefinder.dto;

import com.medicinefinder.model.MedicineType;

public class PharmacySearchResult {

    private Long pharmacyId;
    private String pharmacyName;
    private String pharmacyAddress;
    private String pharmacyPhone;
    private Double distance; // in kilometers
    private Integer availableQuantity;
    private Double price;
    private Double availabilityScore;
    private Long medicineId;
    private String medicineName;
    private MedicineType medicineType;

    // Constructors
    public PharmacySearchResult() {}

    public PharmacySearchResult(Long pharmacyId, String pharmacyName, String pharmacyAddress, 
                               String pharmacyPhone, Double distance, Integer availableQuantity, 
                               Double price, Double availabilityScore, Long medicineId, 
                               String medicineName, MedicineType medicineType) {
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.pharmacyAddress = pharmacyAddress;
        this.pharmacyPhone = pharmacyPhone;
        this.distance = distance;
        this.availableQuantity = availableQuantity;
        this.price = price;
        this.availabilityScore = availabilityScore;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.medicineType = medicineType;
    }

    // Getters and Setters
    public Long getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(Long pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public String getPharmacyName() {
        return pharmacyName;
    }

    public void setPharmacyName(String pharmacyName) {
        this.pharmacyName = pharmacyName;
    }

    public String getPharmacyAddress() {
        return pharmacyAddress;
    }

    public void setPharmacyAddress(String pharmacyAddress) {
        this.pharmacyAddress = pharmacyAddress;
    }

    public String getPharmacyPhone() {
        return pharmacyPhone;
    }

    public void setPharmacyPhone(String pharmacyPhone) {
        this.pharmacyPhone = pharmacyPhone;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getAvailabilityScore() {
        return availabilityScore;
    }

    public void setAvailabilityScore(Double availabilityScore) {
        this.availabilityScore = availabilityScore;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public MedicineType getMedicineType() {
        return medicineType;
    }

    public void setMedicineType(MedicineType medicineType) {
        this.medicineType = medicineType;
    }

    @Override
    public String toString() {
        return "PharmacySearchResult{" +
                "pharmacyId=" + pharmacyId +
                ", pharmacyName='" + pharmacyName + '\'' +
                ", pharmacyAddress='" + pharmacyAddress + '\'' +
                ", pharmacyPhone='" + pharmacyPhone + '\'' +
                ", distance=" + distance +
                ", availableQuantity=" + availableQuantity +
                ", price=" + price +
                ", availabilityScore=" + availabilityScore +
                ", medicineId=" + medicineId +
                ", medicineName='" + medicineName + '\'' +
                ", medicineType=" + medicineType +
                '}';
    }
} 
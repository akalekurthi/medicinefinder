package com.medicinefinder.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "medicines")
public class Medicine {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(max = 200)
    @Column(name = "name", unique = true)
    private String name;
    
    @Column(name = "generic_name")
    private String genericName;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private MedicineType type;
    
    @Column(name = "strength")
    private String strength;
    
    @Column(name = "dosage_form")
    private String dosageForm;
    
    @Column(name = "manufacturer")
    private String manufacturer;
    
    @Column(name = "is_prescription_required")
    private Boolean isPrescriptionRequired = false;
    
    @Column(name = "is_controlled_substance")
    private Boolean isControlledSubstance = false;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "medicine", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Stock> stocks = new HashSet<>();
    
    @OneToMany(mappedBy = "medicine", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Request> requests = new HashSet<>();
    
    // Constructors
    public Medicine() {}
    
    public Medicine(String name, String genericName, MedicineType type) {
        this.name = name;
        this.genericName = genericName;
        this.type = type;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getGenericName() {
        return genericName;
    }
    
    public void setGenericName(String genericName) {
        this.genericName = genericName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public MedicineType getType() {
        return type;
    }
    
    public void setType(MedicineType type) {
        this.type = type;
    }
    
    public String getStrength() {
        return strength;
    }
    
    public void setStrength(String strength) {
        this.strength = strength;
    }
    
    public String getDosageForm() {
        return dosageForm;
    }
    
    public void setDosageForm(String dosageForm) {
        this.dosageForm = dosageForm;
    }
    
    public String getManufacturer() {
        return manufacturer;
    }
    
    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }
    
    public Boolean getIsPrescriptionRequired() {
        return isPrescriptionRequired;
    }
    
    public void setIsPrescriptionRequired(Boolean isPrescriptionRequired) {
        this.isPrescriptionRequired = isPrescriptionRequired;
    }
    
    public Boolean getIsControlledSubstance() {
        return isControlledSubstance;
    }
    
    public void setIsControlledSubstance(Boolean isControlledSubstance) {
        this.isControlledSubstance = isControlledSubstance;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Set<Stock> getStocks() {
        return stocks;
    }
    
    public void setStocks(Set<Stock> stocks) {
        this.stocks = stocks;
    }
    
    public Set<Request> getRequests() {
        return requests;
    }
    
    public void setRequests(Set<Request> requests) {
        this.requests = requests;
    }
    
    public enum MedicineType {
        ANALGESIC, ANTIBIOTIC, ANTIHISTAMINE, ANTI_DIABETIC, 
        CARDIOVASCULAR, RESPIRATORY, GASTROINTESTINAL, 
        PSYCHIATRIC, DERMATOLOGICAL, OPHTHALMOLOGICAL,
        VITAMIN, SUPPLEMENT, OTHER
    }
} 
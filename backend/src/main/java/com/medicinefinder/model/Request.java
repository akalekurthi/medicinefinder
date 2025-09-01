package com.medicinefinder.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "requests")
public class Request {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "request_type")
    private RequestType requestType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequestStatus status = RequestStatus.PENDING;
    
    @Column(name = "quantity_needed")
    private Integer quantityNeeded;
    
    @Column(name = "urgency_level")
    private Integer urgencyLevel = 1; // 1-5 scale, 5 being most urgent
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "preferred_pharmacy_id")
    private Long preferredPharmacyId;
    
    @Column(name = "contact_preference")
    private String contactPreference; // EMAIL, PHONE, SMS
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public Request() {}
    
    public Request(User user, Medicine medicine, RequestType requestType) {
        this.user = user;
        this.medicine = medicine;
        this.requestType = requestType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Medicine getMedicine() {
        return medicine;
    }
    
    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }
    
    public RequestType getRequestType() {
        return requestType;
    }
    
    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }
    
    public RequestStatus getStatus() {
        return status;
    }
    
    public void setStatus(RequestStatus status) {
        this.status = status;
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
    
    public Long getPreferredPharmacyId() {
        return preferredPharmacyId;
    }
    
    public void setPreferredPharmacyId(Long preferredPharmacyId) {
        this.preferredPharmacyId = preferredPharmacyId;
    }
    
    public String getContactPreference() {
        return contactPreference;
    }
    
    public void setContactPreference(String contactPreference) {
        this.contactPreference = contactPreference;
    }
    
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
    
    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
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
    
    // Business methods
    public boolean isUrgent() {
        return urgencyLevel >= 4;
    }
    
    public boolean isSOS() {
        return requestType == RequestType.SOS;
    }
    
    public boolean isRestockNotification() {
        return requestType == RequestType.RESTOCK_NOTIFICATION;
    }
    
    public enum RequestType {
        SOS, RESTOCK_NOTIFICATION, GENERAL_INQUIRY
    }
    
    public enum RequestStatus {
        PENDING, PROCESSING, COMPLETED, CANCELLED, EXPIRED
    }
} 
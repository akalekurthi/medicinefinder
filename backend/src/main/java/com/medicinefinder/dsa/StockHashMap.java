package com.medicinefinder.dsa;

import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * HashMap implementation for fast stock lookup per pharmacy
 * Time Complexity: O(1) average case for get/put operations
 * Space Complexity: O(n) where n is the number of stock entries
 */
public class StockHashMap {
    
    private Map<String, StockEntry> stockMap;
    private Map<Long, Set<String>> pharmacyStockMap;
    private Map<Long, Set<String>> medicineStockMap;
    
    public StockHashMap() {
        this.stockMap = new HashMap<>();
        this.pharmacyStockMap = new HashMap<>();
        this.medicineStockMap = new HashMap<>();
    }
    
    public void putStock(Long pharmacyId, Long medicineId, Integer quantity, 
                        BigDecimal price, LocalDateTime expiryDate, String batchNumber) {
        String key = generateKey(pharmacyId, medicineId);
        
        StockEntry entry = new StockEntry(pharmacyId, medicineId, quantity, price, 
                                        expiryDate, batchNumber, LocalDateTime.now());
        
        stockMap.put(key, entry);
        
        pharmacyStockMap.computeIfAbsent(pharmacyId, k -> new HashSet<>()).add(key);
        medicineStockMap.computeIfAbsent(medicineId, k -> new HashSet<>()).add(key);
    }
    
    public StockEntry getStock(Long pharmacyId, Long medicineId) {
        String key = generateKey(pharmacyId, medicineId);
        return stockMap.get(key);
    }
    
    public Integer getStockQuantity(Long pharmacyId, Long medicineId) {
        StockEntry entry = getStock(pharmacyId, medicineId);
        return entry != null ? entry.getQuantity() : 0;
    }
    
    public boolean isAvailable(Long pharmacyId, Long medicineId) {
        StockEntry entry = getStock(pharmacyId, medicineId);
        return entry != null && entry.getQuantity() > 0 && !entry.isExpired();
    }
    
    public List<StockEntry> getPharmacyStock(Long pharmacyId) {
        Set<String> keys = pharmacyStockMap.getOrDefault(pharmacyId, new HashSet<>());
        List<StockEntry> entries = new ArrayList<>();
        
        for (String key : keys) {
            StockEntry entry = stockMap.get(key);
            if (entry != null) {
                entries.add(entry);
            }
        }
        
        return entries;
    }
    
    public List<StockEntry> getMedicineStock(Long medicineId) {
        Set<String> keys = medicineStockMap.getOrDefault(medicineId, new HashSet<>());
        List<StockEntry> entries = new ArrayList<>();
        
        for (String key : keys) {
            StockEntry entry = stockMap.get(key);
            if (entry != null) {
                entries.add(entry);
            }
        }
        
        return entries;
    }
    
    public List<Long> getPharmaciesWithMedicine(Long medicineId, Integer minQuantity) {
        List<StockEntry> entries = getMedicineStock(medicineId);
        List<Long> pharmacyIds = new ArrayList<>();
        
        for (StockEntry entry : entries) {
            if (entry.getQuantity() >= minQuantity && !entry.isExpired()) {
                pharmacyIds.add(entry.getPharmacyId());
            }
        }
        
        return pharmacyIds;
    }
    
    public List<StockEntry> getLowStockItems(Long pharmacyId, Integer threshold) {
        List<StockEntry> allStock = getPharmacyStock(pharmacyId);
        List<StockEntry> lowStockItems = new ArrayList<>();
        
        for (StockEntry entry : allStock) {
            if (entry.getQuantity() <= threshold) {
                lowStockItems.add(entry);
            }
        }
        
        return lowStockItems;
    }
    
    public List<StockEntry> getExpiredStock() {
        List<StockEntry> expiredItems = new ArrayList<>();
        
        for (StockEntry entry : stockMap.values()) {
            if (entry.isExpired()) {
                expiredItems.add(entry);
            }
        }
        
        return expiredItems;
    }
    
    public boolean updateStockQuantity(Long pharmacyId, Long medicineId, Integer newQuantity) {
        StockEntry entry = getStock(pharmacyId, medicineId);
        if (entry == null) {
            return false;
        }
        
        entry.setQuantity(newQuantity);
        entry.setLastUpdated(LocalDateTime.now());
        return true;
    }
    
    public boolean removeStock(Long pharmacyId, Long medicineId) {
        String key = generateKey(pharmacyId, medicineId);
        
        if (!stockMap.containsKey(key)) {
            return false;
        }
        
        stockMap.remove(key);
        
        Set<String> pharmacyKeys = pharmacyStockMap.get(pharmacyId);
        if (pharmacyKeys != null) {
            pharmacyKeys.remove(key);
            if (pharmacyKeys.isEmpty()) {
                pharmacyStockMap.remove(pharmacyId);
            }
        }
        
        Set<String> medicineKeys = medicineStockMap.get(medicineId);
        if (medicineKeys != null) {
            medicineKeys.remove(key);
            if (medicineKeys.isEmpty()) {
                medicineStockMap.remove(medicineId);
            }
        }
        
        return true;
    }
    
    public Integer getTotalStockForMedicine(Long medicineId) {
        List<StockEntry> entries = getMedicineStock(medicineId);
        int total = 0;
        
        for (StockEntry entry : entries) {
            if (!entry.isExpired()) {
                total += entry.getQuantity();
            }
        }
        
        return total;
    }
    
    public StockStatistics getStatistics() {
        int totalEntries = stockMap.size();
        int totalPharmacies = pharmacyStockMap.size();
        int totalMedicines = medicineStockMap.size();
        int expiredItems = getExpiredStock().size();
        
        int totalQuantity = 0;
        for (StockEntry entry : stockMap.values()) {
            if (!entry.isExpired()) {
                totalQuantity += entry.getQuantity();
            }
        }
        
        return new StockStatistics(totalEntries, totalPharmacies, totalMedicines, 
                                 totalQuantity, expiredItems);
    }
    
    public void clear() {
        stockMap.clear();
        pharmacyStockMap.clear();
        medicineStockMap.clear();
    }
    
    public int size() {
        return stockMap.size();
    }
    
    public boolean isEmpty() {
        return stockMap.isEmpty();
    }
    
    private String generateKey(Long pharmacyId, Long medicineId) {
        return pharmacyId + ":" + medicineId;
    }
    
    public static class StockEntry {
        private Long pharmacyId;
        private Long medicineId;
        private Integer quantity;
        private BigDecimal price;
        private LocalDateTime expiryDate;
        private String batchNumber;
        private LocalDateTime lastUpdated;
        
        public StockEntry(Long pharmacyId, Long medicineId, Integer quantity, 
                         BigDecimal price, LocalDateTime expiryDate, String batchNumber, 
                         LocalDateTime lastUpdated) {
            this.pharmacyId = pharmacyId;
            this.medicineId = medicineId;
            this.quantity = quantity;
            this.price = price;
            this.expiryDate = expiryDate;
            this.batchNumber = batchNumber;
            this.lastUpdated = lastUpdated;
        }
        
        public Long getPharmacyId() { return pharmacyId; }
        public Long getMedicineId() { return medicineId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public LocalDateTime getExpiryDate() { return expiryDate; }
        public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
        public String getBatchNumber() { return batchNumber; }
        public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
        public LocalDateTime getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
        
        public boolean isExpired() {
            return expiryDate != null && expiryDate.isBefore(LocalDateTime.now());
        }
        
        public boolean isLowStock(int threshold) {
            return quantity <= threshold;
        }
        
        public boolean isOutOfStock() {
            return quantity <= 0;
        }
        
        public boolean isAvailable() {
            return quantity > 0 && !isExpired();
        }
    }
    
    public static class StockStatistics {
        private int totalEntries;
        private int totalPharmacies;
        private int totalMedicines;
        private int totalQuantity;
        private int expiredItems;
        
        public StockStatistics(int totalEntries, int totalPharmacies, int totalMedicines, 
                             int totalQuantity, int expiredItems) {
            this.totalEntries = totalEntries;
            this.totalPharmacies = totalPharmacies;
            this.totalMedicines = totalMedicines;
            this.totalQuantity = totalQuantity;
            this.expiredItems = expiredItems;
        }
        
        public int getTotalEntries() { return totalEntries; }
        public int getTotalPharmacies() { return totalPharmacies; }
        public int getTotalMedicines() { return totalMedicines; }
        public int getTotalQuantity() { return totalQuantity; }
        public int getExpiredItems() { return expiredItems; }
    }
} 
package com.medicinefinder.service;

import com.medicinefinder.model.Stock;
import com.medicinefinder.model.User;
import com.medicinefinder.model.Medicine;
import com.medicinefinder.repository.StockRepository;
import com.medicinefinder.dsa.StockHashMap;
import com.medicinefinder.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class StockService {

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private MedicineService medicineService;

    private StockHashMap stockHashMap;

    @PostConstruct
    public void initializeStockHashMap() {
        stockHashMap = new StockHashMap();
        loadStocksIntoHashMap();
    }

    private void loadStocksIntoHashMap() {
        List<Stock> stocks = stockRepository.findAll();
        for (Stock stock : stocks) {
            stockHashMap.putStock(stock.getPharmacy().getId(), stock.getMedicine().getId(), 
                                stock.getQuantity(), stock.getPrice(), stock.getExpiryDate());
        }
    }

    public Stock addStock(Long pharmacyId, Long medicineId, Integer quantity, Double price, 
                         LocalDate expiryDate, String batchNumber, Integer minimumStockLevel) {
        
        User pharmacy = userService.getUserById(pharmacyId);
        Medicine medicine = medicineService.getMedicineById(medicineId);

        Stock stock = new Stock();
        stock.setPharmacy(pharmacy);
        stock.setMedicine(medicine);
        stock.setQuantity(quantity);
        stock.setPrice(price);
        stock.setExpiryDate(expiryDate);
        stock.setBatchNumber(batchNumber);
        stock.setMinimumStockLevel(minimumStockLevel);
        stock.setAvailable(quantity > 0);

        Stock savedStock = stockRepository.save(stock);
        
        // Update HashMap
        stockHashMap.putStock(pharmacyId, medicineId, quantity, price, expiryDate);
        
        return savedStock;
    }

    @Cacheable(value = "stocks", key = "#id")
    public Stock getStockById(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found with id: " + id));
    }

    public Stock getStockByPharmacyAndMedicine(Long pharmacyId, Long medicineId) {
        return stockRepository.findByPharmacyIdAndMedicineId(pharmacyId, medicineId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Stock not found for pharmacy " + pharmacyId + " and medicine " + medicineId));
    }

    public List<Stock> getStocksByPharmacy(Long pharmacyId) {
        return stockRepository.findByPharmacyId(pharmacyId);
    }

    public List<Stock> getStocksByMedicine(Long medicineId) {
        return stockRepository.findByMedicineId(medicineId);
    }

    public List<Stock> getAvailableStocksByMedicine(Long medicineId) {
        return stockRepository.findByMedicineIdAndIsAvailableTrue(medicineId);
    }

    public List<Stock> getLowStockItems(Long pharmacyId) {
        return stockRepository.findLowStockItems(pharmacyId);
    }

    public List<Stock> getExpiredStocks(Long pharmacyId) {
        return stockRepository.findExpiredStocks(pharmacyId);
    }

    @CacheEvict(value = "stocks", key = "#id")
    public Stock updateStockQuantity(Long stockId, Integer newQuantity) {
        Stock stock = getStockById(stockId);
        stock.setQuantity(newQuantity);
        stock.setAvailable(newQuantity > 0);
        
        Stock updatedStock = stockRepository.save(stock);
        
        // Update HashMap
        stockHashMap.updateStockQuantity(stock.getPharmacy().getId(), stock.getMedicine().getId(), newQuantity);
        
        return updatedStock;
    }

    @CacheEvict(value = "stocks", key = "#id")
    public Stock updateStockPrice(Long stockId, Double newPrice) {
        Stock stock = getStockById(stockId);
        stock.setPrice(newPrice);
        
        Stock updatedStock = stockRepository.save(stock);
        
        // Update HashMap
        stockHashMap.putStock(stock.getPharmacy().getId(), stock.getMedicine().getId(), 
                             stock.getQuantity(), newPrice, stock.getExpiryDate());
        
        return updatedStock;
    }

    public void removeStock(Long stockId) {
        Stock stock = getStockById(stockId);
        
        // Remove from HashMap
        stockHashMap.removeStock(stock.getPharmacy().getId(), stock.getMedicine().getId());
        
        stockRepository.deleteById(stockId);
    }

    public boolean isMedicineAvailable(Long pharmacyId, Long medicineId) {
        return stockHashMap.isAvailable(pharmacyId, medicineId);
    }

    public Integer getStockQuantity(Long pharmacyId, Long medicineId) {
        return stockHashMap.getStockQuantity(pharmacyId, medicineId);
    }

    public List<Long> getPharmaciesWithMedicine(Long medicineId) {
        return stockHashMap.getPharmaciesWithMedicine(medicineId);
    }

    public Map<String, Object> getPharmacyStockSummary(Long pharmacyId) {
        return stockHashMap.getPharmacyStock(pharmacyId);
    }

    public Map<String, Object> getMedicineStockSummary(Long medicineId) {
        return stockHashMap.getMedicineStock(medicineId);
    }

    public List<Map<String, Object>> getLowStockItems() {
        return stockHashMap.getLowStockItems();
    }

    public List<Map<String, Object>> getExpiredStock() {
        return stockHashMap.getExpiredStock();
    }

    public Integer getTotalStockForMedicine(Long medicineId) {
        return stockHashMap.getTotalStockForMedicine(medicineId);
    }

    public Map<String, Object> getStockStatistics() {
        return stockHashMap.getStatistics();
    }

    public void refreshStockHashMap() {
        stockHashMap.clear();
        loadStocksIntoHashMap();
    }

    public int getHashMapSize() {
        return stockHashMap.size();
    }

    public boolean isHashMapEmpty() {
        return stockHashMap.isEmpty();
    }

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public long getStockCount() {
        return stockRepository.count();
    }

    public long getAvailableStockCount() {
        return stockRepository.countByIsAvailableTrue();
    }

    public long getLowStockCount() {
        return stockRepository.countLowStockItems();
    }

    public long getExpiredStockCount() {
        return stockRepository.countExpiredStocks();
    }
} 
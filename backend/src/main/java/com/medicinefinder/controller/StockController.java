package com.medicinefinder.controller;

import com.medicinefinder.dto.StockDto;
import com.medicinefinder.dto.StockUpdateDto;
import com.medicinefinder.exception.ResourceNotFoundException;
import com.medicinefinder.model.Stock;
import com.medicinefinder.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {

    @Autowired
    private StockService stockService;

    @PostMapping
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Stock> addStock(@Valid @RequestBody StockDto stockDto) {
        Stock stock = stockService.addStock(
            stockDto.getPharmacyId(),
            stockDto.getMedicineId(),
            stockDto.getQuantity(),
            stockDto.getPrice(),
            stockDto.getExpiryDate()
        );
        return ResponseEntity.ok(stock);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Stock> getStockById(@PathVariable Long id) {
        Stock stock = stockService.getStockById(id);
        return ResponseEntity.ok(stock);
    }

    @GetMapping("/pharmacy/{pharmacyId}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<List<Stock>> getStocksByPharmacy(@PathVariable Long pharmacyId) {
        List<Stock> stocks = stockService.getStocksByPharmacy(pharmacyId);
        return ResponseEntity.ok(stocks);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Stock> updateStockQuantity(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateDto updateDto) {
        Stock stock = stockService.updateStockQuantity(id, updateDto.getQuantity());
        return ResponseEntity.ok(stock);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Void> removeStock(@PathVariable Long id) {
        stockService.removeStock(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<List<Stock>> getPharmaciesWithMedicine(@PathVariable Long medicineId) {
        List<Stock> stocks = stockService.getPharmaciesWithMedicine(medicineId);
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> isMedicineAvailable(
            @RequestParam Long pharmacyId,
            @RequestParam Long medicineId) {
        boolean available = stockService.isMedicineAvailable(pharmacyId, medicineId);
        return ResponseEntity.ok(available);
    }

    @GetMapping("/quantity")
    public ResponseEntity<Integer> getStockQuantity(
            @RequestParam Long pharmacyId,
            @RequestParam Long medicineId) {
        int quantity = stockService.getStockQuantity(pharmacyId, medicineId);
        return ResponseEntity.ok(quantity);
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<List<Stock>> getLowStockItems(@RequestParam Long pharmacyId) {
        List<Stock> lowStockItems = stockService.getLowStockItems(pharmacyId);
        return ResponseEntity.ok(lowStockItems);
    }

    @GetMapping("/expired")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<List<Stock>> getExpiredStocks(@RequestParam Long pharmacyId) {
        List<Stock> expiredStocks = stockService.getExpiredStocks(pharmacyId);
        return ResponseEntity.ok(expiredStocks);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Map<String, Object>> getStockStatistics(@RequestParam Long pharmacyId) {
        Map<String, Object> statistics = stockService.getStockStatistics(pharmacyId);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/hashmap/size")
    public ResponseEntity<Integer> getHashMapSize() {
        int size = stockService.getHashMapSize();
        return ResponseEntity.ok(size);
    }

    @GetMapping("/hashmap/empty")
    public ResponseEntity<Boolean> isHashMapEmpty() {
        boolean isEmpty = stockService.isHashMapEmpty();
        return ResponseEntity.ok(isEmpty);
    }

    @PostMapping("/hashmap/refresh")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> refreshHashMap() {
        stockService.refreshHashMap();
        return ResponseEntity.ok("Stock HashMap refreshed successfully");
    }

    @GetMapping("/hashmap/statistics")
    public ResponseEntity<Map<String, Object>> getHashMapStatistics() {
        Map<String, Object> stats = stockService.getHashMapStatistics();
        return ResponseEntity.ok(stats);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.notFound().build();
    }
} 
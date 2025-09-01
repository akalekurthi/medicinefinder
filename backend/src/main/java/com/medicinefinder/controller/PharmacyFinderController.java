package com.medicinefinder.controller;

import com.medicinefinder.dto.PharmacySearchResult;
import com.medicinefinder.dto.NearestPharmacyRequest;
import com.medicinefinder.service.PharmacyFinderService;
import com.medicinefinder.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmacy-finder")
@CrossOrigin(origins = "*")
public class PharmacyFinderController {

    @Autowired
    private PharmacyFinderService pharmacyFinderService;

    @Autowired
    private UserService userService;

    @PostMapping("/nearest")
    public ResponseEntity<List<PharmacySearchResult>> findNearestPharmacies(
            @Valid @RequestBody NearestPharmacyRequest request) {
        List<PharmacySearchResult> results = pharmacyFinderService.findNearestPharmaciesWithMedicine(request);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/search")
    public ResponseEntity<List<PharmacySearchResult>> findPharmaciesByMedicineName(
            @RequestParam String medicineName,
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10") Integer maxResults) {
        
        List<PharmacySearchResult> results = pharmacyFinderService.findPharmaciesByMedicineName(
            medicineName, latitude, longitude, maxResults);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/nearby")
    public ResponseEntity<?> getNearbyPharmacies(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10.0") Double radiusKm) {
        
        try {
            List<?> pharmacies = userService.getNearbyPharmacies(latitude, longitude, radiusKm);
            return ResponseEntity.ok(pharmacies);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to find nearby pharmacies");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPharmacies() {
        try {
            List<?> pharmacies = userService.getAllPharmacies();
            return ResponseEntity.ok(pharmacies);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to get pharmacies");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search-by-name")
    public ResponseEntity<?> searchPharmaciesByName(@RequestParam String name) {
        try {
            List<?> pharmacies = userService.searchPharmaciesByName(name);
            return ResponseEntity.ok(pharmacies);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to search pharmacies");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/statistics/graph")
    public ResponseEntity<Map<String, Object>> getPharmacyGraphStatistics() {
        Map<String, Object> statistics = pharmacyFinderService.getPharmacyGraphStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/statistics/priority-queue")
    public ResponseEntity<Map<String, Object>> getPriorityQueueStatistics() {
        Map<String, Object> statistics = pharmacyFinderService.getPriorityQueueStatistics();
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/refresh-dsa")
    public ResponseEntity<?> refreshDSAComponents() {
        pharmacyFinderService.refreshDSAComponents();
        Map<String, String> response = new HashMap<>();
        response.put("message", "DSA components refreshed successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getPharmacyFinderStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // Graph statistics
        Map<String, Object> graphStats = pharmacyFinderService.getPharmacyGraphStatistics();
        statistics.put("graph", graphStats);
        
        // Priority Queue statistics
        Map<String, Object> queueStats = pharmacyFinderService.getPriorityQueueStatistics();
        statistics.put("priorityQueue", queueStats);
        
        // General statistics
        statistics.put("totalPharmacies", userService.getPharmacyCount());
        
        return ResponseEntity.ok(statistics);
    }
} 
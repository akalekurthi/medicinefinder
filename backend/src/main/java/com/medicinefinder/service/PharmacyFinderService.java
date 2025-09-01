package com.medicinefinder.service;

import com.medicinefinder.model.User;
import com.medicinefinder.model.Medicine;
import com.medicinefinder.dsa.PharmacyGraph;
import com.medicinefinder.dsa.PharmacyPriorityQueue;
import com.medicinefinder.dsa.StockHashMap;
import com.medicinefinder.dto.PharmacySearchResult;
import com.medicinefinder.dto.NearestPharmacyRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PharmacyFinderService {

    @Autowired
    private UserService userService;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private StockService stockService;

    private PharmacyGraph pharmacyGraph;
    private PharmacyPriorityQueue pharmacyPriorityQueue;
    private StockHashMap stockHashMap;

    @PostConstruct
    public void initializeDSAComponents() {
        pharmacyGraph = new PharmacyGraph();
        pharmacyPriorityQueue = new PharmacyPriorityQueue();
        stockHashMap = new StockHashMap();
        
        loadPharmaciesIntoGraph();
        loadStocksIntoHashMap();
    }

    private void loadPharmaciesIntoGraph() {
        List<User> pharmacies = userService.getAllPharmacies();
        for (User pharmacy : pharmacies) {
            pharmacyGraph.addPharmacy(pharmacy.getId(), pharmacy.getLatitude(), pharmacy.getLongitude(), pharmacy.getName());
        }
        
        // Add edges between nearby pharmacies (within 10km)
        for (int i = 0; i < pharmacies.size(); i++) {
            for (int j = i + 1; j < pharmacies.size(); j++) {
                User pharm1 = pharmacies.get(i);
                User pharm2 = pharmacies.get(j);
                
                double distance = calculateHaversineDistance(
                    pharm1.getLatitude(), pharm1.getLongitude(),
                    pharm2.getLatitude(), pharm2.getLongitude()
                );
                
                if (distance <= 10.0) { // 10km radius
                    pharmacyGraph.addEdge(pharm1.getId(), pharm2.getId(), distance);
                }
            }
        }
    }

    private void loadStocksIntoHashMap() {
        // This will be called from StockService after it initializes
        // For now, we'll use the stockService's hashmap
    }

    public List<PharmacySearchResult> findNearestPharmaciesWithMedicine(NearestPharmacyRequest request) {
        Long medicineId = request.getMedicineId();
        Double userLatitude = request.getUserLatitude();
        Double userLongitude = request.getUserLongitude();
        Integer quantityNeeded = request.getQuantityNeeded();
        Double maxDistance = request.getMaxDistance();
        Integer maxResults = request.getMaxResults();

        // Get pharmacies that have the medicine in stock
        List<Long> pharmaciesWithMedicine = stockService.getPharmaciesWithMedicine(medicineId);
        
        if (pharmaciesWithMedicine.isEmpty()) {
            return List.of();
        }

        // Find nearest pharmacies using Graph
        List<PharmacyGraph.PharmacyDistance> nearestPharmacies = 
            pharmacyGraph.findNearestPharmacies(userLatitude, userLongitude, maxDistance);

        // Filter pharmacies that have the medicine and add to priority queue
        pharmacyPriorityQueue.clear();
        
        for (PharmacyGraph.PharmacyDistance pharmacyDistance : nearestPharmacies) {
            Long pharmacyId = pharmacyDistance.getPharmacyId();
            
            if (pharmaciesWithMedicine.contains(pharmacyId)) {
                // Get stock information
                Integer availableQuantity = stockService.getStockQuantity(pharmacyId, medicineId);
                Double price = getMedicinePrice(pharmacyId, medicineId);
                
                if (availableQuantity >= quantityNeeded) {
                    // Calculate availability score (higher is better)
                    double availabilityScore = calculateAvailabilityScore(availableQuantity, quantityNeeded);
                    
                    // Add to priority queue with ranking based on distance and availability
                    pharmacyPriorityQueue.addPharmacy(
                        pharmacyId,
                        pharmacyDistance.getDistance(),
                        availabilityScore,
                        availableQuantity,
                        price
                    );
                }
            }
        }

        // Get top K results from priority queue
        List<PharmacyPriorityQueue.PharmacyRanking> topPharmacies = 
            pharmacyPriorityQueue.getTopK(maxResults != null ? maxResults : 10);

        // Convert to DTOs
        return topPharmacies.stream()
            .map(ranking -> createPharmacySearchResult(ranking, medicineId))
            .collect(Collectors.toList());
    }

    public List<PharmacySearchResult> findPharmaciesByMedicineName(String medicineName, 
                                                                  Double userLatitude, 
                                                                  Double userLongitude,
                                                                  Integer maxResults) {
        // Search for medicine by name
        List<Medicine> medicines = medicineService.searchMedicines(medicineName);
        
        if (medicines.isEmpty()) {
            return List.of();
        }

        // For simplicity, use the first medicine found
        Medicine medicine = medicines.get(0);
        
        NearestPharmacyRequest request = new NearestPharmacyRequest();
        request.setMedicineId(medicine.getId());
        request.setUserLatitude(userLatitude);
        request.setUserLongitude(userLongitude);
        request.setQuantityNeeded(1);
        request.setMaxDistance(50.0); // 50km
        request.setMaxResults(maxResults);

        return findNearestPharmaciesWithMedicine(request);
    }

    public Map<String, Object> getPharmacyGraphStatistics() {
        return Map.of(
            "totalPharmacies", pharmacyGraph.getPharmacyCount(),
            "totalEdges", pharmacyGraph.getEdgeCount(),
            "graphDensity", pharmacyGraph.getDensity()
        );
    }

    public Map<String, Object> getPriorityQueueStatistics() {
        return Map.of(
            "queueSize", pharmacyPriorityQueue.size(),
            "isEmpty", pharmacyPriorityQueue.isEmpty()
        );
    }

    public void refreshDSAComponents() {
        pharmacyGraph.clear();
        pharmacyPriorityQueue.clear();
        stockHashMap.clear();
        
        loadPharmaciesIntoGraph();
        loadStocksIntoHashMap();
    }

    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in kilometers

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }

    private double calculateAvailabilityScore(Integer availableQuantity, Integer quantityNeeded) {
        if (availableQuantity == null || quantityNeeded == null) {
            return 0.0;
        }
        
        double ratio = (double) availableQuantity / quantityNeeded;
        
        // Score based on availability ratio
        if (ratio >= 2.0) return 1.0; // Excellent availability
        if (ratio >= 1.5) return 0.8; // Good availability
        if (ratio >= 1.0) return 0.6; // Sufficient availability
        return 0.0; // Insufficient
    }

    private Double getMedicinePrice(Long pharmacyId, Long medicineId) {
        try {
            // This would typically come from the stock service
            // For now, return a default price
            return 10.0;
        } catch (Exception e) {
            return null;
        }
    }

    private PharmacySearchResult createPharmacySearchResult(PharmacyPriorityQueue.PharmacyRanking ranking, Long medicineId) {
        try {
            User pharmacy = userService.getUserById(ranking.getPharmacyId());
            Medicine medicine = medicineService.getMedicineById(medicineId);
            
            PharmacySearchResult result = new PharmacySearchResult();
            result.setPharmacyId(pharmacy.getId());
            result.setPharmacyName(pharmacy.getName());
            result.setPharmacyAddress(pharmacy.getAddress());
            result.setPharmacyPhone(pharmacy.getPhone());
            result.setDistance(ranking.getDistance());
            result.setAvailableQuantity(ranking.getAvailableQuantity());
            result.setPrice(ranking.getPrice());
            result.setAvailabilityScore(ranking.getAvailabilityScore());
            result.setMedicineId(medicine.getId());
            result.setMedicineName(medicine.getName());
            result.setMedicineType(medicine.getType());
            
            return result;
        } catch (Exception e) {
            return null;
        }
    }
} 
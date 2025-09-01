package com.medicinefinder.controller;

import com.medicinefinder.model.Medicine;
import com.medicinefinder.model.MedicineType;
import com.medicinefinder.service.MedicineService;
import com.medicinefinder.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public ResponseEntity<List<Medicine>> getAllMedicines() {
        List<Medicine> medicines = medicineService.getAllMedicines();
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getMedicineById(@PathVariable Long id) {
        try {
            Medicine medicine = medicineService.getMedicineById(id);
            return ResponseEntity.ok(medicine);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Medicine>> searchMedicines(@RequestParam String query) {
        List<Medicine> medicines = medicineService.searchMedicines(query);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<Set<String>> getAutoCompleteSuggestions(@RequestParam String prefix) {
        Set<String> suggestions = medicineService.getAutoCompleteSuggestions(prefix);
        return ResponseEntity.ok(suggestions);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Medicine>> getMedicinesByType(@PathVariable MedicineType type) {
        List<Medicine> medicines = medicineService.getMedicinesByType(type);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/prescription-required")
    public ResponseEntity<List<Medicine>> getPrescriptionRequiredMedicines() {
        List<Medicine> medicines = medicineService.getPrescriptionRequiredMedicines();
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/controlled-substances")
    public ResponseEntity<List<Medicine>> getControlledSubstances() {
        List<Medicine> medicines = medicineService.getControlledSubstances();
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/manufacturer")
    public ResponseEntity<List<Medicine>> getMedicinesByManufacturer(@RequestParam String manufacturer) {
        List<Medicine> medicines = medicineService.getMedicinesByManufacturer(manufacturer);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/strength")
    public ResponseEntity<List<Medicine>> getMedicinesByStrength(@RequestParam String strength) {
        List<Medicine> medicines = medicineService.getMedicinesByStrength(strength);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/dosage-form")
    public ResponseEntity<List<Medicine>> getMedicinesByDosageForm(@RequestParam String dosageForm) {
        List<Medicine> medicines = medicineService.getMedicinesByDosageForm(dosageForm);
        return ResponseEntity.ok(medicines);
    }

    @PostMapping
    public ResponseEntity<Medicine> createMedicine(@Valid @RequestBody Medicine medicine) {
        Medicine createdMedicine = medicineService.createMedicine(medicine);
        return ResponseEntity.ok(createdMedicine);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> updateMedicine(@PathVariable Long id, @Valid @RequestBody Medicine medicineDetails) {
        try {
            Medicine updatedMedicine = medicineService.updateMedicine(id, medicineDetails);
            return ResponseEntity.ok(updatedMedicine);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMedicine(@PathVariable Long id) {
        try {
            medicineService.deleteMedicine(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Medicine deleted successfully");
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkMedicineExists(@RequestParam String name) {
        boolean exists = medicineService.medicineExists(name);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getMedicineCount() {
        long count = medicineService.getMedicineCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/type/{type}")
    public ResponseEntity<Long> getMedicineCountByType(@PathVariable MedicineType type) {
        long count = medicineService.getMedicineCountByType(type);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/by-type")
    public ResponseEntity<List<Object[]>> getMedicineCountByType() {
        List<Object[]> countByType = medicineService.getMedicineCountByType();
        return ResponseEntity.ok(countByType);
    }

    @GetMapping("/trie/size")
    public ResponseEntity<Integer> getTrieSize() {
        int size = medicineService.getTrieSize();
        return ResponseEntity.ok(size);
    }

    @GetMapping("/trie/empty")
    public ResponseEntity<Boolean> isTrieEmpty() {
        boolean isEmpty = medicineService.isTrieEmpty();
        return ResponseEntity.ok(isEmpty);
    }

    @PostMapping("/trie/refresh")
    public ResponseEntity<?> refreshTrie() {
        medicineService.refreshTrie();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Trie refreshed successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getMedicineStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalMedicines", medicineService.getMedicineCount());
        statistics.put("trieSize", medicineService.getTrieSize());
        statistics.put("trieEmpty", medicineService.isTrieEmpty());
        statistics.put("prescriptionRequired", medicineService.getPrescriptionRequiredMedicines().size());
        statistics.put("controlledSubstances", medicineService.getControlledSubstances().size());
        
        return ResponseEntity.ok(statistics);
    }
} 
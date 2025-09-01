package com.medicinefinder.service;

import com.medicinefinder.model.Medicine;
import com.medicinefinder.model.MedicineType;
import com.medicinefinder.repository.MedicineRepository;
import com.medicinefinder.dsa.Trie;
import com.medicinefinder.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    private Trie medicineTrie;

    @PostConstruct
    public void initializeTrie() {
        medicineTrie = new Trie();
        loadMedicinesIntoTrie();
    }

    private void loadMedicinesIntoTrie() {
        List<Medicine> medicines = medicineRepository.findAll();
        for (Medicine medicine : medicines) {
            medicineTrie.insert(medicine.getName().toLowerCase());
            if (medicine.getGenericName() != null && !medicine.getGenericName().isEmpty()) {
                medicineTrie.insert(medicine.getGenericName().toLowerCase());
            }
        }
    }

    public Medicine createMedicine(Medicine medicine) {
        Medicine savedMedicine = medicineRepository.save(medicine);
        // Update Trie with new medicine
        medicineTrie.insert(savedMedicine.getName().toLowerCase());
        if (savedMedicine.getGenericName() != null && !savedMedicine.getGenericName().isEmpty()) {
            medicineTrie.insert(savedMedicine.getGenericName().toLowerCase());
        }
        return savedMedicine;
    }

    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + id));
    }

    public Medicine getMedicineByName(String name) {
        return medicineRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with name: " + name));
    }

    @Cacheable(value = "medicines", key = "'all'")
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public List<Medicine> getMedicinesByType(MedicineType type) {
        return medicineRepository.findByType(type);
    }

    public List<Medicine> searchMedicines(String query) {
        return medicineRepository.searchMedicines(query);
    }

    public Set<String> getAutoCompleteSuggestions(String prefix) {
        return medicineTrie.searchPrefix(prefix.toLowerCase());
    }

    public List<Medicine> getMedicinesStartingWith(String prefix) {
        return medicineRepository.findByNameStartingWith(prefix);
    }

    public List<Medicine> getPrescriptionRequiredMedicines() {
        return medicineRepository.findByPrescriptionRequired(true);
    }

    public List<Medicine> getControlledSubstances() {
        return medicineRepository.findByControlledSubstance(true);
    }

    public List<Medicine> getMedicinesByManufacturer(String manufacturer) {
        return medicineRepository.findByManufacturerContaining(manufacturer);
    }

    public List<Medicine> getMedicinesByStrength(String strength) {
        return medicineRepository.findByStrengthContaining(strength);
    }

    public List<Medicine> getMedicinesByDosageForm(String dosageForm) {
        return medicineRepository.findByDosageFormContaining(dosageForm);
    }

    @CacheEvict(value = "medicines", key = "#id")
    public Medicine updateMedicine(Long id, Medicine medicineDetails) {
        Medicine medicine = getMedicineById(id);
        
        // Remove old names from Trie
        medicineTrie.remove(medicine.getName().toLowerCase());
        if (medicine.getGenericName() != null && !medicine.getGenericName().isEmpty()) {
            medicineTrie.remove(medicine.getGenericName().toLowerCase());
        }

        // Update medicine details
        medicine.setName(medicineDetails.getName());
        medicine.setGenericName(medicineDetails.getGenericName());
        medicine.setDescription(medicineDetails.getDescription());
        medicine.setType(medicineDetails.getType());
        medicine.setStrength(medicineDetails.getStrength());
        medicine.setDosageForm(medicineDetails.getDosageForm());
        medicine.setManufacturer(medicineDetails.getManufacturer());
        medicine.setPrescriptionRequired(medicineDetails.isPrescriptionRequired());
        medicine.setControlledSubstance(medicineDetails.isControlledSubstance());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        // Add new names to Trie
        medicineTrie.insert(updatedMedicine.getName().toLowerCase());
        if (updatedMedicine.getGenericName() != null && !updatedMedicine.getGenericName().isEmpty()) {
            medicineTrie.insert(updatedMedicine.getGenericName().toLowerCase());
        }

        return updatedMedicine;
    }

    @CacheEvict(value = "medicines", key = "#id")
    public void deleteMedicine(Long id) {
        Medicine medicine = getMedicineById(id);
        
        // Remove from Trie
        medicineTrie.remove(medicine.getName().toLowerCase());
        if (medicine.getGenericName() != null && !medicine.getGenericName().isEmpty()) {
            medicineTrie.remove(medicine.getGenericName().toLowerCase());
        }

        medicineRepository.deleteById(id);
    }

    public boolean medicineExists(String name) {
        return medicineRepository.existsByName(name);
    }

    public long getMedicineCount() {
        return medicineRepository.count();
    }

    public long getMedicineCountByType(MedicineType type) {
        return medicineRepository.countByType(type);
    }

    public List<Object[]> getMedicineCountByType() {
        return medicineRepository.getMedicineCountByType();
    }

    public void refreshTrie() {
        medicineTrie.clear();
        loadMedicinesIntoTrie();
    }

    public int getTrieSize() {
        return medicineTrie.size();
    }

    public boolean isTrieEmpty() {
        return medicineTrie.isEmpty();
    }
} 
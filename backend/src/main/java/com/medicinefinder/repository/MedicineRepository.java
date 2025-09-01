package com.medicinefinder.repository;

import com.medicinefinder.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    
    Optional<Medicine> findByName(String name);
    
    List<Medicine> findByType(Medicine.MedicineType type);
    
    List<Medicine> findByTypeAndIsActiveTrue(Medicine.MedicineType type);
    
    List<Medicine> findByIsActiveTrue();
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "(LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(m.genericName) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Medicine> searchMedicines(@Param("query") String query);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "LOWER(m.name) LIKE LOWER(CONCAT(:prefix, '%'))")
    List<Medicine> findByNameStartingWith(@Param("prefix") String prefix);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "m.isPrescriptionRequired = :prescriptionRequired")
    List<Medicine> findByPrescriptionRequired(@Param("prescriptionRequired") Boolean prescriptionRequired);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "m.isControlledSubstance = :controlledSubstance")
    List<Medicine> findByControlledSubstance(@Param("controlledSubstance") Boolean controlledSubstance);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "m.manufacturer LIKE %:manufacturer%")
    List<Medicine> findByManufacturerContaining(@Param("manufacturer") String manufacturer);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "m.strength LIKE %:strength%")
    List<Medicine> findByStrengthContaining(@Param("strength") String strength);
    
    @Query("SELECT m FROM Medicine m WHERE m.isActive = true AND " +
           "m.dosageForm LIKE %:dosageForm%")
    List<Medicine> findByDosageFormContaining(@Param("dosageForm") String dosageForm);
    
    boolean existsByName(String name);
    
    boolean existsByNameAndIsActiveTrue(String name);
    
    @Query("SELECT COUNT(m) FROM Medicine m WHERE m.type = :type")
    long countByType(@Param("type") Medicine.MedicineType type);
    
    @Query("SELECT COUNT(m) FROM Medicine m WHERE m.type = :type AND m.isActive = true")
    long countByTypeAndIsActiveTrue(@Param("type") Medicine.MedicineType type);
    
    @Query("SELECT m.type, COUNT(m) FROM Medicine m WHERE m.isActive = true GROUP BY m.type")
    List<Object[]> getMedicineCountByType();
} 
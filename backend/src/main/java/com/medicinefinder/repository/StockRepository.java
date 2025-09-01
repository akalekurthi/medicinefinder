package com.medicinefinder.repository;

import com.medicinefinder.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByPharmacyIdAndMedicineId(Long pharmacyId, Long medicineId);

    List<Stock> findByPharmacyId(Long pharmacyId);

    List<Stock> findByMedicineId(Long medicineId);

    List<Stock> findByMedicineIdAndIsAvailableTrue(Long medicineId);

    List<Stock> findByIsAvailableTrue();

    List<Stock> findByQuantityLessThanAndPharmacyId(Integer minimumStockLevel, Long pharmacyId);

    List<Stock> findByExpiryDateBeforeAndPharmacyId(LocalDate date, Long pharmacyId);

    @Query("SELECT s FROM Stock s WHERE s.quantity <= s.minimumStockLevel AND s.pharmacy.id = :pharmacyId")
    List<Stock> findLowStockItems(@Param("pharmacyId") Long pharmacyId);

    @Query("SELECT s FROM Stock s WHERE s.expiryDate < CURRENT_DATE AND s.pharmacy.id = :pharmacyId")
    List<Stock> findExpiredStocks(@Param("pharmacyId") Long pharmacyId);

    @Query("SELECT s FROM Stock s WHERE s.quantity <= s.minimumStockLevel")
    List<Stock> findAllLowStockItems();

    @Query("SELECT s FROM Stock s WHERE s.expiryDate < CURRENT_DATE")
    List<Stock> findAllExpiredStocks();

    @Query("SELECT s FROM Stock s WHERE s.pharmacy.id = :pharmacyId AND s.medicine.name LIKE %:medicineName%")
    List<Stock> findByPharmacyIdAndMedicineNameContaining(@Param("pharmacyId") Long pharmacyId, 
                                                         @Param("medicineName") String medicineName);

    @Query("SELECT s FROM Stock s WHERE s.medicine.id = :medicineId AND s.quantity > 0 ORDER BY s.price ASC")
    List<Stock> findAvailableStocksByMedicineOrderByPrice(@Param("medicineId") Long medicineId);

    @Query("SELECT s FROM Stock s WHERE s.pharmacy.id = :pharmacyId AND s.quantity > 0")
    List<Stock> findAvailableStocksByPharmacy(@Param("pharmacyId") Long pharmacyId);

    @Query("SELECT s FROM Stock s WHERE s.pharmacy.id = :pharmacyId AND s.quantity = 0")
    List<Stock> findOutOfStockByPharmacy(@Param("pharmacyId") Long pharmacyId);

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.isAvailable = true")
    long countByIsAvailableTrue();

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.quantity <= s.minimumStockLevel")
    long countLowStockItems();

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.expiryDate < CURRENT_DATE")
    long countExpiredStocks();

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.pharmacy.id = :pharmacyId")
    long countByPharmacyId(@Param("pharmacyId") Long pharmacyId);

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.medicine.id = :medicineId")
    long countByMedicineId(@Param("medicineId") Long medicineId);

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.medicine.id = :medicineId AND s.quantity > 0")
    long countAvailableByMedicineId(@Param("medicineId") Long medicineId);

    @Query("SELECT SUM(s.quantity) FROM Stock s WHERE s.medicine.id = :medicineId")
    Integer sumQuantityByMedicineId(@Param("medicineId") Long medicineId);

    @Query("SELECT AVG(s.price) FROM Stock s WHERE s.medicine.id = :medicineId AND s.quantity > 0")
    Double getAveragePriceByMedicineId(@Param("medicineId") Long medicineId);

    @Query("SELECT MIN(s.price) FROM Stock s WHERE s.medicine.id = :medicineId AND s.quantity > 0")
    Double getMinPriceByMedicineId(@Param("medicineId") Long medicineId);

    @Query("SELECT MAX(s.price) FROM Stock s WHERE s.medicine.id = :medicineId AND s.quantity > 0")
    Double getMaxPriceByMedicineId(@Param("medicineId") Long medicineId);
} 
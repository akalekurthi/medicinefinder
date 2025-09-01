package com.medicinefinder.repository;

import com.medicinefinder.model.Request;
import com.medicinefinder.model.RequestType;
import com.medicinefinder.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    List<Request> findByUserId(Long userId);

    List<Request> findByRequestType(RequestType requestType);

    List<Request> findByStatus(RequestStatus status);

    List<Request> findByRequestTypeAndStatus(RequestType requestType, RequestStatus status);

    List<Request> findByUserIdAndRequestType(Long userId, RequestType requestType);

    List<Request> findByUserIdAndStatus(Long userId, RequestStatus status);

    List<Request> findByMedicineId(Long medicineId);

    List<Request> findByUrgencyLevelGreaterThan(Integer urgencyLevel);

    List<Request> findByRequestTypeAndUrgencyLevelGreaterThan(RequestType requestType, Integer urgencyLevel);

    List<Request> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<Request> findByRequestTypeAndCreatedAtBetween(RequestType requestType, LocalDateTime startDate, LocalDateTime endDate);

    List<Request> findByPreferredPharmacyId(Long pharmacyId);

    @Query("SELECT r FROM Request r WHERE r.requestType = :requestType AND r.createdAt >= :since")
    List<Request> findRecentRequestsByType(@Param("requestType") RequestType requestType, @Param("since") LocalDateTime since);

    @Query("SELECT r FROM Request r WHERE r.status = :status AND r.createdAt >= :since")
    List<Request> findRecentRequestsByStatus(@Param("status") RequestStatus status, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(r) FROM Request r WHERE r.requestType = :requestType")
    long countByRequestType(@Param("requestType") RequestType requestType);

    @Query("SELECT COUNT(r) FROM Request r WHERE r.status = :status")
    long countByStatus(@Param("status") RequestStatus status);

    @Query("SELECT COUNT(r) FROM Request r WHERE r.requestType = :requestType AND r.status = :status")
    long countByRequestTypeAndStatus(@Param("requestType") RequestType requestType, @Param("status") RequestStatus status);

    @Query("SELECT COUNT(r) FROM Request r WHERE r.user.id = :userId AND r.requestType = :requestType")
    long countByUserIdAndRequestType(@Param("userId") Long userId, @Param("requestType") RequestType requestType);

    @Query("SELECT COUNT(r) FROM Request r WHERE r.urgencyLevel >= :urgencyLevel")
    long countByUrgencyLevelGreaterThan(@Param("urgencyLevel") Integer urgencyLevel);

    @Query("SELECT r FROM Request r WHERE r.requestType = :requestType ORDER BY r.urgencyLevel DESC, r.createdAt ASC")
    List<Request> findRequestsByTypeOrderByUrgency(@Param("requestType") RequestType requestType);

    @Query("SELECT r FROM Request r WHERE r.status = :status ORDER BY r.createdAt DESC")
    List<Request> findRequestsByStatusOrderByCreatedAt(@Param("status") RequestStatus status);
} 
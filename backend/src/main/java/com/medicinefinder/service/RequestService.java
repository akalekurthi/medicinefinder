package com.medicinefinder.service;

import com.medicinefinder.model.Request;
import com.medicinefinder.repository.RequestRepository;
import com.medicinefinder.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    public Request createRequest(Long userId, Long pharmacyId, Long medicineId, 
                               Integer quantity, String requestType, 
                               Integer urgencyLevel, String notes) {
        Request request = new Request();
        request.setUserId(userId);
        request.setPharmacyId(pharmacyId);
        request.setMedicineId(medicineId);
        request.setQuantity(quantity);
        request.setRequestType(requestType);
        request.setUrgencyLevel(urgencyLevel);
        request.setNotes(notes);
        request.setStatus("PENDING");
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        
        return requestRepository.save(request);
    }

    public Request getRequestById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found with id: " + id));
    }

    public List<Request> getRequestsByUser(Long userId) {
        return requestRepository.findByUserId(userId);
    }

    public List<Request> getRequestsByPharmacy(Long pharmacyId) {
        return requestRepository.findByPharmacyId(pharmacyId);
    }

    public List<Request> getRequestsByType(String requestType) {
        return requestRepository.findByRequestType(requestType);
    }

    public List<Request> getRequestsByStatus(String status) {
        return requestRepository.findByStatus(status);
    }

    public List<Request> getUrgentRequests() {
        return requestRepository.findByUrgencyLevelGreaterThan(5);
    }

    public Request processRequest(Long id, String status, String notes) {
        Request request = getRequestById(id);
        request.setStatus(status);
        request.setNotes(notes);
        request.setUpdatedAt(LocalDateTime.now());
        return requestRepository.save(request);
    }

    public Request completeRequest(Long id) {
        Request request = getRequestById(id);
        request.setStatus("COMPLETED");
        request.setUpdatedAt(LocalDateTime.now());
        return requestRepository.save(request);
    }

    public void deleteRequest(Long id) {
        Request request = getRequestById(id);
        requestRepository.delete(request);
    }

    public List<Request> getPendingRequests(Long pharmacyId) {
        return requestRepository.findByPharmacyIdAndStatus(pharmacyId, "PENDING");
    }

    public List<Request> getRecentRequests(Long userId) {
        if (userId != null) {
            return requestRepository.findByUserIdOrderByCreatedAtDesc(userId);
        }
        return requestRepository.findAllByOrderByCreatedAtDesc();
    }

    public Map<String, Object> getRequestStatistics(Long userId) {
        Map<String, Object> statistics = new HashMap<>();
        
        if (userId != null) {
            statistics.put("totalRequests", requestRepository.countByUserId(userId));
            statistics.put("pendingRequests", requestRepository.countByUserIdAndStatus(userId, "PENDING"));
            statistics.put("completedRequests", requestRepository.countByUserIdAndStatus(userId, "COMPLETED"));
            statistics.put("urgentRequests", requestRepository.countByUserIdAndUrgencyLevelGreaterThan(userId, 5));
        } else {
            statistics.put("totalRequests", requestRepository.count());
            statistics.put("pendingRequests", requestRepository.countByStatus("PENDING"));
            statistics.put("completedRequests", requestRepository.countByStatus("COMPLETED"));
            statistics.put("urgentRequests", requestRepository.countByUrgencyLevelGreaterThan(5));
        }
        
        return statistics;
    }

    public long getRequestCount(String status) {
        if (status != null) {
            return requestRepository.countByStatus(status);
        }
        return requestRepository.count();
    }

    public Map<String, Long> getRequestCountByType() {
        List<Object[]> results = requestRepository.countByRequestType();
        Map<String, Long> countByType = new HashMap<>();
        
        for (Object[] result : results) {
            String type = (String) result[0];
            Long count = (Long) result[1];
            countByType.put(type, count);
        }
        
        return countByType;
    }

    public Map<String, Long> getRequestCountByStatus() {
        List<Object[]> results = requestRepository.countByStatus();
        Map<String, Long> countByStatus = new HashMap<>();
        
        for (Object[] result : results) {
            String status = (String) result[0];
            Long count = (Long) result[1];
            countByStatus.put(status, count);
        }
        
        return countByStatus;
    }
} 
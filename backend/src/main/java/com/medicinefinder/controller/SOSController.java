package com.medicinefinder.controller;

import com.medicinefinder.dto.SOSRequestDto;
import com.medicinefinder.model.Request;
import com.medicinefinder.model.RequestStatus;
import com.medicinefinder.service.SOSService;
import com.medicinefinder.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sos")
@CrossOrigin(origins = "*")
public class SOSController {

    @Autowired
    private SOSService sosService;

    @PostMapping("/request")
    public ResponseEntity<?> createSOSRequest(@Valid @RequestBody SOSRequestDto sosRequestDto) {
        try {
            Request request = sosService.createSOSRequest(sosRequestDto);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "SOS request created successfully");
            response.put("request", request);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create SOS request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/request/{requestId}")
    public ResponseEntity<Request> getSOSRequest(@PathVariable Long requestId) {
        try {
            Request request = sosService.getSOSRequestById(requestId);
            return ResponseEntity.ok(request);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Request>> getSOSRequestsByUser(@PathVariable Long userId) {
        List<Request> requests = sosService.getSOSRequestsByUser(userId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Request>> getPendingSOSRequests() {
        List<Request> requests = sosService.getPendingSOSRequests();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/urgent")
    public ResponseEntity<List<Request>> getUrgentSOSRequests() {
        List<Request> requests = sosService.getUrgentSOSRequests();
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/request/{requestId}/process")
    public ResponseEntity<?> processSOSRequest(
            @PathVariable Long requestId,
            @RequestParam RequestStatus status,
            @RequestParam(required = false) String notes) {
        
        try {
            Request request = sosService.processSOSRequest(requestId, status, notes);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "SOS request processed successfully");
            response.put("request", request);
            
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to process SOS request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/request/{requestId}/complete")
    public ResponseEntity<?> completeSOSRequest(
            @PathVariable Long requestId,
            @RequestParam Long pharmacyId,
            @RequestParam(required = false) String notes) {
        
        try {
            Request request = sosService.completeSOSRequest(requestId, pharmacyId, notes);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "SOS request completed successfully");
            response.put("request", request);
            
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to complete SOS request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/request/{requestId}/broadcast")
    public ResponseEntity<?> broadcastSOSRequest(@PathVariable Long requestId) {
        try {
            sosService.broadcastSOSRequest(requestId);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "SOS request broadcasted successfully");
            
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to broadcast SOS request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/notifications/pharmacy/{pharmacyId}")
    public ResponseEntity<?> getSOSNotificationsForPharmacy(@PathVariable Long pharmacyId) {
        try {
            List<Map<String, Object>> notifications = sosService.getSOSNotificationsForPharmacy(pharmacyId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to get SOS notifications");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/notifications/pharmacy/{pharmacyId}/pending")
    public ResponseEntity<?> getPendingSOSNotificationsForPharmacy(@PathVariable Long pharmacyId) {
        try {
            List<Map<String, Object>> notifications = sosService.getPendingSOSNotificationsForPharmacy(pharmacyId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to get pending SOS notifications");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/notifications/urgent")
    public ResponseEntity<?> getUrgentSOSNotifications() {
        try {
            List<Map<String, Object>> notifications = sosService.getUrgentSOSNotifications();
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to get urgent SOS notifications");
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/notifications/cleanup")
    public ResponseEntity<?> removeExpiredSOSNotifications() {
        sosService.removeExpiredSOSNotifications();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Expired SOS notifications removed successfully");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/queue/statistics")
    public ResponseEntity<Map<String, Object>> getSOSQueueStatistics() {
        Map<String, Object> statistics = sosService.getSOSQueueStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/queue/size")
    public ResponseEntity<Integer> getSOSQueueSize() {
        int size = sosService.getSOSQueueSize();
        return ResponseEntity.ok(size);
    }

    @GetMapping("/queue/empty")
    public ResponseEntity<Boolean> isSOSQueueEmpty() {
        boolean isEmpty = sosService.isSOSQueueEmpty();
        return ResponseEntity.ok(isEmpty);
    }

    @PostMapping("/queue/clear")
    public ResponseEntity<?> clearSOSQueue() {
        sosService.clearSOSQueue();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "SOS queue cleared successfully");
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/queue/refresh")
    public ResponseEntity<?> refreshSOSQueue() {
        sosService.refreshSOSQueue();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "SOS queue refreshed successfully");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getSOSStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalRequests", sosService.getSOSRequestCount());
        statistics.put("pendingRequests", sosService.getPendingSOSRequestCount());
        statistics.put("completedRequests", sosService.getCompletedSOSRequestCount());
        statistics.put("failedRequests", sosService.getFailedSOSRequestCount());
        statistics.put("queueSize", sosService.getSOSQueueSize());
        statistics.put("queueEmpty", sosService.isSOSQueueEmpty());
        
        return ResponseEntity.ok(statistics);
    }
} 
package com.medicinefinder.controller;

import com.medicinefinder.dto.RequestDto;
import com.medicinefinder.dto.RequestProcessDto;
import com.medicinefinder.exception.ResourceNotFoundException;
import com.medicinefinder.model.Request;
import com.medicinefinder.service.RequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class RequestController {

    @Autowired
    private RequestService requestService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<Request> createRequest(@Valid @RequestBody RequestDto requestDto) {
        Request request = requestService.createRequest(
            requestDto.getUserId(),
            requestDto.getPharmacyId(),
            requestDto.getMedicineId(),
            requestDto.getQuantity(),
            requestDto.getRequestType(),
            requestDto.getUrgencyLevel(),
            requestDto.getNotes()
        );
        return ResponseEntity.ok(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<Request> getRequestById(@PathVariable Long id) {
        Request request = requestService.getRequestById(id);
        return ResponseEntity.ok(request);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<List<Request>> getRequestsByUser(@PathVariable Long userId) {
        List<Request> requests = requestService.getRequestsByUser(userId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/pharmacy/{pharmacyId}")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<List<Request>> getRequestsByPharmacy(@PathVariable Long pharmacyId) {
        List<Request> requests = requestService.getRequestsByPharmacy(pharmacyId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/type/{requestType}")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<List<Request>> getRequestsByType(@PathVariable String requestType) {
        List<Request> requests = requestService.getRequestsByType(requestType);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<List<Request>> getRequestsByStatus(@PathVariable String status) {
        List<Request> requests = requestService.getRequestsByStatus(status);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/urgent")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<List<Request>> getUrgentRequests() {
        List<Request> requests = requestService.getUrgentRequests();
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/{id}/process")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Request> processRequest(
            @PathVariable Long id,
            @Valid @RequestBody RequestProcessDto processDto) {
        Request request = requestService.processRequest(id, processDto.getStatus(), processDto.getNotes());
        return ResponseEntity.ok(request);
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<Request> completeRequest(@PathVariable Long id) {
        Request request = requestService.completeRequest(id);
        return ResponseEntity.ok(request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        requestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<Map<String, Object>> getRequestStatistics(@RequestParam(required = false) Long userId) {
        Map<String, Object> statistics = requestService.getRequestStatistics(userId);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('PHARMACY')")
    public ResponseEntity<List<Request>> getPendingRequests(@RequestParam Long pharmacyId) {
        List<Request> requests = requestService.getPendingRequests(pharmacyId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('USER', 'PHARMACY')")
    public ResponseEntity<List<Request>> getRecentRequests(@RequestParam(required = false) Long userId) {
        List<Request> requests = requestService.getRecentRequests(userId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getRequestCount(@RequestParam(required = false) String status) {
        long count = requestService.getRequestCount(status);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/by-type")
    public ResponseEntity<Map<String, Long>> getRequestCountByType() {
        Map<String, Long> countByType = requestService.getRequestCountByType();
        return ResponseEntity.ok(countByType);
    }

    @GetMapping("/count/by-status")
    public ResponseEntity<Map<String, Long>> getRequestCountByStatus() {
        Map<String, Long> countByStatus = requestService.getRequestCountByStatus();
        return ResponseEntity.ok(countByStatus);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.notFound().build();
    }
} 
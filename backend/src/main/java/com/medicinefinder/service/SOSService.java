package com.medicinefinder.service;

import com.medicinefinder.model.Request;
import com.medicinefinder.model.User;
import com.medicinefinder.model.Medicine;
import com.medicinefinder.model.RequestType;
import com.medicinefinder.model.RequestStatus;
import com.medicinefinder.repository.RequestRepository;
import com.medicinefinder.dsa.SOSNotificationQueue;
import com.medicinefinder.dto.SOSRequestDto;
import com.medicinefinder.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SOSService {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private StockService stockService;

    private SOSNotificationQueue sosQueue;

    @PostConstruct
    public void initializeSOSQueue() {
        sosQueue = new SOSNotificationQueue();
        loadPendingSOSRequests();
    }

    private void loadPendingSOSRequests() {
        List<Request> pendingRequests = requestRepository.findByRequestTypeAndStatus(
            RequestType.SOS, RequestStatus.PENDING);
        
        for (Request request : pendingRequests) {
            sosQueue.enqueue(
                request.getId(),
                request.getUser().getId(),
                request.getMedicine().getId(),
                request.getQuantityNeeded(),
                request.getUrgencyLevel(),
                request.getNotes(),
                request.getCreatedAt()
            );
        }
    }

    public Request createSOSRequest(SOSRequestDto sosRequestDto) {
        User user = userService.getUserById(sosRequestDto.getUserId());
        Medicine medicine = medicineService.getMedicineById(sosRequestDto.getMedicineId());

        Request request = new Request();
        request.setUser(user);
        request.setMedicine(medicine);
        request.setRequestType(RequestType.SOS);
        request.setStatus(RequestStatus.PENDING);
        request.setQuantityNeeded(sosRequestDto.getQuantityNeeded());
        request.setUrgencyLevel(sosRequestDto.getUrgencyLevel());
        request.setNotes(sosRequestDto.getNotes());
        request.setContactPreference(sosRequestDto.getContactPreference());
        request.setPreferredPharmacyId(sosRequestDto.getPreferredPharmacyId());

        Request savedRequest = requestRepository.save(request);

        // Add to SOS queue
        sosQueue.enqueue(
            savedRequest.getId(),
            user.getId(),
            medicine.getId(),
            sosRequestDto.getQuantityNeeded(),
            sosRequestDto.getUrgencyLevel(),
            sosRequestDto.getNotes(),
            savedRequest.getCreatedAt()
        );

        return savedRequest;
    }

    public Request getSOSRequestById(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("SOS request not found with id: " + requestId));
    }

    public List<Request> getSOSRequestsByUser(Long userId) {
        return requestRepository.findByUserIdAndRequestType(userId, RequestType.SOS);
    }

    public List<Request> getPendingSOSRequests() {
        return requestRepository.findByRequestTypeAndStatus(RequestType.SOS, RequestStatus.PENDING);
    }

    public List<Request> getUrgentSOSRequests() {
        return requestRepository.findByRequestTypeAndUrgencyLevelGreaterThan(RequestType.SOS, 7);
    }

    public Request processSOSRequest(Long requestId, RequestStatus status, String notes) {
        Request request = getSOSRequestById(requestId);
        request.setStatus(status);
        request.setNotes(notes);
        request.setProcessedAt(LocalDateTime.now());

        if (status == RequestStatus.COMPLETED) {
            request.setCompletedAt(LocalDateTime.now());
            sosQueue.markCompleted(requestId);
        } else if (status == RequestStatus.FAILED) {
            sosQueue.markFailed(requestId);
        }

        return requestRepository.save(request);
    }

    public Request completeSOSRequest(Long requestId, Long pharmacyId, String notes) {
        Request request = getSOSRequestById(requestId);
        request.setStatus(RequestStatus.COMPLETED);
        request.setPreferredPharmacyId(pharmacyId);
        request.setNotes(notes);
        request.setProcessedAt(LocalDateTime.now());
        request.setCompletedAt(LocalDateTime.now());

        // Mark as completed in queue
        sosQueue.markCompleted(requestId);

        return requestRepository.save(request);
    }

    public void broadcastSOSRequest(Long requestId) {
        Request request = getSOSRequestById(requestId);
        
        // Get nearby pharmacies
        List<User> nearbyPharmacies = userService.getNearbyPharmacies(
            request.getUser().getLatitude(),
            request.getUser().getLongitude(),
            20.0 // 20km radius
        );

        // Broadcast to all nearby pharmacies
        for (User pharmacy : nearbyPharmacies) {
            sosQueue.broadcastSOS(requestId, pharmacy.getId());
        }
    }

    public List<Map<String, Object>> getSOSNotificationsForPharmacy(Long pharmacyId) {
        return sosQueue.getNotificationsForPharmacy(pharmacyId);
    }

    public List<Map<String, Object>> getPendingSOSNotificationsForPharmacy(Long pharmacyId) {
        return sosQueue.getPendingNotificationsForPharmacy(pharmacyId);
    }

    public Map<String, Object> getSOSNotificationStatus(Long requestId) {
        return sosQueue.getNotificationStatus(requestId);
    }

    public List<Map<String, Object>> getUrgentSOSNotifications() {
        return sosQueue.getUrgentNotifications();
    }

    public void removeExpiredSOSNotifications() {
        sosQueue.removeExpiredNotifications();
    }

    public Map<String, Object> getSOSQueueStatistics() {
        return sosQueue.getStatistics();
    }

    public boolean isSOSQueueEmpty() {
        return sosQueue.isEmpty();
    }

    public int getSOSQueueSize() {
        return sosQueue.size();
    }

    public void clearSOSQueue() {
        sosQueue.clear();
    }

    public List<Request> getAllSOSRequests() {
        return requestRepository.findByRequestType(RequestType.SOS);
    }

    public long getSOSRequestCount() {
        return requestRepository.countByRequestType(RequestType.SOS);
    }

    public long getPendingSOSRequestCount() {
        return requestRepository.countByRequestTypeAndStatus(RequestType.SOS, RequestStatus.PENDING);
    }

    public long getCompletedSOSRequestCount() {
        return requestRepository.countByRequestTypeAndStatus(RequestType.SOS, RequestStatus.COMPLETED);
    }

    public long getFailedSOSRequestCount() {
        return requestRepository.countByRequestTypeAndStatus(RequestType.SOS, RequestStatus.FAILED);
    }

    public void refreshSOSQueue() {
        sosQueue.clear();
        loadPendingSOSRequests();
    }
} 
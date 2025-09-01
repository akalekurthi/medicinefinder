package com.medicinefinder.dsa;

import java.util.*;
import java.time.LocalDateTime;

/**
 * Queue implementation for SOS notifications using BFS-style broadcast
 * Time Complexity: O(1) for enqueue/dequeue, O(n) for broadcast
 * Space Complexity: O(n) where n is the number of notifications
 */
public class SOSNotificationQueue {
    
    private Queue<SOSNotification> notificationQueue;
    private Map<Long, List<SOSNotification>> pharmacyNotifications;
    private Map<Long, NotificationStatus> notificationStatuses;
    
    public SOSNotificationQueue() {
        this.notificationQueue = new LinkedList<>();
        this.pharmacyNotifications = new HashMap<>();
        this.notificationStatuses = new HashMap<>();
    }
    
    /**
     * Add an SOS notification to the queue
     * @param notification the SOS notification to add
     */
    public void enqueue(SOSNotification notification) {
        notificationQueue.offer(notification);
        notificationStatuses.put(notification.getId(), NotificationStatus.PENDING);
        
        // Add to pharmacy-specific notifications
        pharmacyNotifications.computeIfAbsent(notification.getPharmacyId(), k -> new ArrayList<>())
                           .add(notification);
    }
    
    /**
     * Get the next notification from the queue without removing it
     * @return the next notification or null if queue is empty
     */
    public SOSNotification peek() {
        return notificationQueue.peek();
    }
    
    /**
     * Remove and return the next notification from the queue
     * @return the next notification or null if queue is empty
     */
    public SOSNotification dequeue() {
        SOSNotification notification = notificationQueue.poll();
        if (notification != null) {
            notificationStatuses.put(notification.getId(), NotificationStatus.PROCESSING);
        }
        return notification;
    }
    
    /**
     * Broadcast SOS notification to multiple pharmacies in order of priority
     * @param sosRequest the SOS request details
     * @param pharmacyIds list of pharmacy IDs to notify (ordered by priority)
     * @return list of notifications created
     */
    public List<SOSNotification> broadcastSOS(SOSRequest sosRequest, List<Long> pharmacyIds) {
        List<SOSNotification> notifications = new ArrayList<>();
        
        for (int i = 0; i < pharmacyIds.size(); i++) {
            Long pharmacyId = pharmacyIds.get(i);
            int priority = i + 1; // Lower number = higher priority
            
            SOSNotification notification = new SOSNotification(
                generateNotificationId(),
                sosRequest.getUserId(),
                pharmacyId,
                sosRequest.getMedicineId(),
                sosRequest.getMedicineName(),
                sosRequest.getQuantityNeeded(),
                sosRequest.getUrgencyLevel(),
                sosRequest.getNotes(),
                priority,
                LocalDateTime.now()
            );
            
            enqueue(notification);
            notifications.add(notification);
        }
        
        return notifications;
    }
    
    /**
     * Mark a notification as completed
     * @param notificationId the notification ID to mark as completed
     * @param response the pharmacy's response
     */
    public void markCompleted(Long notificationId, String response) {
        notificationStatuses.put(notificationId, NotificationStatus.COMPLETED);
        
        // Update the notification with response
        for (SOSNotification notification : notificationQueue) {
            if (notification.getId().equals(notificationId)) {
                notification.setResponse(response);
                notification.setCompletedAt(LocalDateTime.now());
                break;
            }
        }
    }
    
    /**
     * Mark a notification as failed (pharmacy unavailable)
     * @param notificationId the notification ID to mark as failed
     * @param reason reason for failure
     */
    public void markFailed(Long notificationId, String reason) {
        notificationStatuses.put(notificationId, NotificationStatus.FAILED);
        
        // Update the notification with failure reason
        for (SOSNotification notification : notificationQueue) {
            if (notification.getId().equals(notificationId)) {
                notification.setFailureReason(reason);
                notification.setCompletedAt(LocalDateTime.now());
                break;
            }
        }
    }
    
    /**
     * Get all notifications for a specific pharmacy
     * @param pharmacyId the pharmacy ID
     * @return list of notifications for the pharmacy
     */
    public List<SOSNotification> getNotificationsForPharmacy(Long pharmacyId) {
        return pharmacyNotifications.getOrDefault(pharmacyId, new ArrayList<>());
    }
    
    /**
     * Get pending notifications for a pharmacy
     * @param pharmacyId the pharmacy ID
     * @return list of pending notifications
     */
    public List<SOSNotification> getPendingNotificationsForPharmacy(Long pharmacyId) {
        List<SOSNotification> pendingNotifications = new ArrayList<>();
        
        for (SOSNotification notification : pharmacyNotifications.getOrDefault(pharmacyId, new ArrayList<>())) {
            if (notificationStatuses.get(notification.getId()) == NotificationStatus.PENDING) {
                pendingNotifications.add(notification);
            }
        }
        
        return pendingNotifications;
    }
    
    /**
     * Get notification status
     * @param notificationId the notification ID
     * @return the status of the notification
     */
    public NotificationStatus getNotificationStatus(Long notificationId) {
        return notificationStatuses.getOrDefault(notificationId, NotificationStatus.UNKNOWN);
    }
    
    /**
     * Get urgent notifications (urgency level >= 4)
     * @return list of urgent notifications
     */
    public List<SOSNotification> getUrgentNotifications() {
        List<SOSNotification> urgentNotifications = new ArrayList<>();
        
        for (SOSNotification notification : notificationQueue) {
            if (notification.getUrgencyLevel() >= 4) {
                urgentNotifications.add(notification);
            }
        }
        
        return urgentNotifications;
    }
    
    /**
     * Remove expired notifications (older than specified hours)
     * @param maxAgeHours maximum age in hours
     * @return number of notifications removed
     */
    public int removeExpiredNotifications(int maxAgeHours) {
        int removedCount = 0;
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(maxAgeHours);
        
        Iterator<SOSNotification> iterator = notificationQueue.iterator();
        while (iterator.hasNext()) {
            SOSNotification notification = iterator.next();
            if (notification.getCreatedAt().isBefore(cutoffTime)) {
                iterator.remove();
                notificationStatuses.remove(notification.getId());
                removedCount++;
            }
        }
        
        return removedCount;
    }
    
    /**
     * Get queue statistics
     * @return queue statistics
     */
    public QueueStatistics getStatistics() {
        Map<NotificationStatus, Integer> statusCounts = new HashMap<>();
        
        for (NotificationStatus status : notificationStatuses.values()) {
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
        }
        
        return new QueueStatistics(
            notificationQueue.size(),
            statusCounts,
            getUrgentNotifications().size()
        );
    }
    
    /**
     * Check if the queue is empty
     * @return true if no notifications are in the queue
     */
    public boolean isEmpty() {
        return notificationQueue.isEmpty();
    }
    
    /**
     * Get the number of notifications in the queue
     * @return size of the notification queue
     */
    public int size() {
        return notificationQueue.size();
    }
    
    /**
     * Clear all notifications from the queue
     */
    public void clear() {
        notificationQueue.clear();
        pharmacyNotifications.clear();
        notificationStatuses.clear();
    }
    
    // Private helper methods
    
    private Long generateNotificationId() {
        return System.currentTimeMillis() + new Random().nextInt(1000);
    }
    
    // Inner classes
    
    public static class SOSNotification {
        private Long id;
        private Long userId;
        private Long pharmacyId;
        private Long medicineId;
        private String medicineName;
        private Integer quantityNeeded;
        private Integer urgencyLevel;
        private String notes;
        private Integer priority;
        private LocalDateTime createdAt;
        private String response;
        private String failureReason;
        private LocalDateTime completedAt;
        
        public SOSNotification(Long id, Long userId, Long pharmacyId, Long medicineId, 
                             String medicineName, Integer quantityNeeded, Integer urgencyLevel, 
                             String notes, Integer priority, LocalDateTime createdAt) {
            this.id = id;
            this.userId = userId;
            this.pharmacyId = pharmacyId;
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.quantityNeeded = quantityNeeded;
            this.urgencyLevel = urgencyLevel;
            this.notes = notes;
            this.priority = priority;
            this.createdAt = createdAt;
        }
        
        // Getters and Setters
        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public Long getPharmacyId() { return pharmacyId; }
        public Long getMedicineId() { return medicineId; }
        public String getMedicineName() { return medicineName; }
        public Integer getQuantityNeeded() { return quantityNeeded; }
        public Integer getUrgencyLevel() { return urgencyLevel; }
        public String getNotes() { return notes; }
        public Integer getPriority() { return priority; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public String getResponse() { return response; }
        public void setResponse(String response) { this.response = response; }
        public String getFailureReason() { return failureReason; }
        public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
        public LocalDateTime getCompletedAt() { return completedAt; }
        public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
        
        public boolean isUrgent() {
            return urgencyLevel >= 4;
        }
    }
    
    public static class SOSRequest {
        private Long userId;
        private Long medicineId;
        private String medicineName;
        private Integer quantityNeeded;
        private Integer urgencyLevel;
        private String notes;
        
        public SOSRequest(Long userId, Long medicineId, String medicineName, 
                         Integer quantityNeeded, Integer urgencyLevel, String notes) {
            this.userId = userId;
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.quantityNeeded = quantityNeeded;
            this.urgencyLevel = urgencyLevel;
            this.notes = notes;
        }
        
        // Getters
        public Long getUserId() { return userId; }
        public Long getMedicineId() { return medicineId; }
        public String getMedicineName() { return medicineName; }
        public Integer getQuantityNeeded() { return quantityNeeded; }
        public Integer getUrgencyLevel() { return urgencyLevel; }
        public String getNotes() { return notes; }
    }
    
    public static class QueueStatistics {
        private int totalNotifications;
        private Map<NotificationStatus, Integer> statusCounts;
        private int urgentNotifications;
        
        public QueueStatistics(int totalNotifications, Map<NotificationStatus, Integer> statusCounts, 
                             int urgentNotifications) {
            this.totalNotifications = totalNotifications;
            this.statusCounts = statusCounts;
            this.urgentNotifications = urgentNotifications;
        }
        
        // Getters
        public int getTotalNotifications() { return totalNotifications; }
        public Map<NotificationStatus, Integer> getStatusCounts() { return statusCounts; }
        public int getUrgentNotifications() { return urgentNotifications; }
    }
    
    public enum NotificationStatus {
        PENDING, PROCESSING, COMPLETED, FAILED, UNKNOWN
    }
} 
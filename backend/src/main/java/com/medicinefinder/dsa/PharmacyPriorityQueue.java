package com.medicinefinder.dsa;

import java.util.*;

/**
 * Priority Queue implementation for ranking pharmacies by distance and availability
 * Time Complexity: O(log n) for insertion and removal, O(1) for peek
 * Space Complexity: O(n) where n is the number of pharmacies
 */
public class PharmacyPriorityQueue {
    
    private List<PharmacyRanking> heap;
    private Map<Long, Integer> pharmacyIndexMap;
    
    public PharmacyPriorityQueue() {
        this.heap = new ArrayList<>();
        this.pharmacyIndexMap = new HashMap<>();
    }
    
    /**
     * Add a pharmacy to the priority queue
     * @param pharmacyId unique identifier for the pharmacy
     * @param distance distance from user location (in km)
     * @param availabilityScore availability score (0-100)
     * @param stockQuantity current stock quantity
     */
    public void addPharmacy(Long pharmacyId, double distance, int availabilityScore, int stockQuantity) {
        PharmacyRanking ranking = new PharmacyRanking(pharmacyId, distance, availabilityScore, stockQuantity);
        heap.add(ranking);
        pharmacyIndexMap.put(pharmacyId, heap.size() - 1);
        heapifyUp(heap.size() - 1);
    }
    
    /**
     * Get the top-ranked pharmacy without removing it
     * @return the pharmacy with the best ranking
     */
    public PharmacyRanking peek() {
        if (isEmpty()) {
            return null;
        }
        return heap.get(0);
    }
    
    /**
     * Remove and return the top-ranked pharmacy
     * @return the pharmacy with the best ranking
     */
    public PharmacyRanking poll() {
        if (isEmpty()) {
            return null;
        }
        
        PharmacyRanking top = heap.get(0);
        PharmacyRanking last = heap.remove(heap.size() - 1);
        
        if (!heap.isEmpty()) {
            heap.set(0, last);
            pharmacyIndexMap.put(last.pharmacyId, 0);
            heapifyDown(0);
        }
        
        pharmacyIndexMap.remove(top.pharmacyId);
        return top;
    }
    
    /**
     * Update pharmacy ranking
     * @param pharmacyId pharmacy ID to update
     * @param newDistance new distance value
     * @param newAvailabilityScore new availability score
     * @param newStockQuantity new stock quantity
     */
    public void updatePharmacy(Long pharmacyId, double newDistance, int newAvailabilityScore, int newStockQuantity) {
        Integer index = pharmacyIndexMap.get(pharmacyId);
        if (index == null) {
            return;
        }
        
        PharmacyRanking oldRanking = heap.get(index);
        PharmacyRanking newRanking = new PharmacyRanking(pharmacyId, newDistance, newAvailabilityScore, newStockQuantity);
        
        heap.set(index, newRanking);
        
        // Re-heapify based on whether the new ranking is better or worse
        if (newRanking.compareTo(oldRanking) < 0) {
            heapifyUp(index);
        } else {
            heapifyDown(index);
        }
    }
    
    /**
     * Remove a pharmacy from the priority queue
     * @param pharmacyId pharmacy ID to remove
     * @return true if the pharmacy was found and removed
     */
    public boolean removePharmacy(Long pharmacyId) {
        Integer index = pharmacyIndexMap.get(pharmacyId);
        if (index == null) {
            return false;
        }
        
        // Replace with the last element
        PharmacyRanking last = heap.remove(heap.size() - 1);
        
        if (index < heap.size()) {
            heap.set(index, last);
            pharmacyIndexMap.put(last.pharmacyId, index);
            heapifyDown(index);
        }
        
        pharmacyIndexMap.remove(pharmacyId);
        return true;
    }
    
    /**
     * Get top k pharmacies
     * @param k number of top pharmacies to return
     * @return list of top k pharmacies
     */
    public List<PharmacyRanking> getTopK(int k) {
        List<PharmacyRanking> result = new ArrayList<>();
        PharmacyPriorityQueue tempQueue = new PharmacyPriorityQueue();
        
        // Copy all elements to temporary queue
        for (PharmacyRanking ranking : heap) {
            tempQueue.addPharmacy(ranking.pharmacyId, ranking.distance, 
                                ranking.availabilityScore, ranking.stockQuantity);
        }
        
        // Extract top k elements
        for (int i = 0; i < k && !tempQueue.isEmpty(); i++) {
            result.add(tempQueue.poll());
        }
        
        return result;
    }
    
    /**
     * Check if the priority queue is empty
     * @return true if no pharmacies are in the queue
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }
    
    /**
     * Get the number of pharmacies in the queue
     * @return size of the priority queue
     */
    public int size() {
        return heap.size();
    }
    
    /**
     * Clear all pharmacies from the queue
     */
    public void clear() {
        heap.clear();
        pharmacyIndexMap.clear();
    }
    
    /**
     * Check if a pharmacy exists in the queue
     * @param pharmacyId pharmacy ID to check
     * @return true if the pharmacy is in the queue
     */
    public boolean contains(Long pharmacyId) {
        return pharmacyIndexMap.containsKey(pharmacyId);
    }
    
    // Private helper methods
    
    private void heapifyUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            
            if (heap.get(index).compareTo(heap.get(parentIndex)) >= 0) {
                break;
            }
            
            swap(index, parentIndex);
            index = parentIndex;
        }
    }
    
    private void heapifyDown(int index) {
        int size = heap.size();
        
        while (true) {
            int smallest = index;
            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;
            
            if (leftChild < size && heap.get(leftChild).compareTo(heap.get(smallest)) < 0) {
                smallest = leftChild;
            }
            
            if (rightChild < size && heap.get(rightChild).compareTo(heap.get(smallest)) < 0) {
                smallest = rightChild;
            }
            
            if (smallest == index) {
                break;
            }
            
            swap(index, smallest);
            index = smallest;
        }
    }
    
    private void swap(int i, int j) {
        PharmacyRanking temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
        
        pharmacyIndexMap.put(heap.get(i).pharmacyId, i);
        pharmacyIndexMap.put(heap.get(j).pharmacyId, j);
    }
    
    /**
     * Pharmacy ranking class that implements Comparable for priority queue ordering
     */
    public static class PharmacyRanking implements Comparable<PharmacyRanking> {
        private Long pharmacyId;
        private double distance;
        private int availabilityScore;
        private int stockQuantity;
        private double rankingScore;
        
        public PharmacyRanking(Long pharmacyId, double distance, int availabilityScore, int stockQuantity) {
            this.pharmacyId = pharmacyId;
            this.distance = distance;
            this.availabilityScore = availabilityScore;
            this.stockQuantity = stockQuantity;
            this.rankingScore = calculateRankingScore();
        }
        
        /**
         * Calculate ranking score based on distance and availability
         * Lower score = higher priority
         * Formula: (distance * 0.6) + ((100 - availabilityScore) * 0.4)
         */
        private double calculateRankingScore() {
            // Distance has 60% weight, availability has 40% weight
            double distanceWeight = 0.6;
            double availabilityWeight = 0.4;
            
            // Normalize availability score (higher is better, so we invert it)
            double normalizedAvailability = 100 - availabilityScore;
            
            return (distance * distanceWeight) + (normalizedAvailability * availabilityWeight);
        }
        
        @Override
        public int compareTo(PharmacyRanking other) {
            return Double.compare(this.rankingScore, other.rankingScore);
        }
        
        // Getters
        public Long getPharmacyId() { return pharmacyId; }
        public double getDistance() { return distance; }
        public int getAvailabilityScore() { return availabilityScore; }
        public int getStockQuantity() { return stockQuantity; }
        public double getRankingScore() { return rankingScore; }
        
        @Override
        public String toString() {
            return String.format("PharmacyRanking{pharmacyId=%d, distance=%.2f, availability=%d, stock=%d, score=%.2f}",
                    pharmacyId, distance, availabilityScore, stockQuantity, rankingScore);
        }
    }
} 
package com.medicinefinder.dsa;

import java.util.*;

/**
 * Graph data structure for finding nearest pharmacies using Dijkstra's algorithm
 * Time Complexity: O((V + E) log V) for Dijkstra's algorithm
 * Space Complexity: O(V + E) where V is vertices and E is edges
 */
public class PharmacyGraph {
    
    private Map<Long, PharmacyNode> nodes;
    private Map<Long, List<Edge>> adjacencyList;
    
    public PharmacyGraph() {
        this.nodes = new HashMap<>();
        this.adjacencyList = new HashMap<>();
    }
    
    /**
     * Add a pharmacy node to the graph
     * @param pharmacyId unique identifier for the pharmacy
     * @param latitude latitude coordinate
     * @param longitude longitude coordinate
     * @param name pharmacy name
     */
    public void addPharmacy(Long pharmacyId, double latitude, double longitude, String name) {
        PharmacyNode node = new PharmacyNode(pharmacyId, latitude, longitude, name);
        nodes.put(pharmacyId, node);
        adjacencyList.putIfAbsent(pharmacyId, new ArrayList<>());
    }
    
    /**
     * Add an edge between two pharmacies (representing a road connection)
     * @param fromPharmacyId source pharmacy ID
     * @param toPharmacyId destination pharmacy ID
     * @param distance distance in kilometers
     */
    public void addEdge(Long fromPharmacyId, Long toPharmacyId, double distance) {
        if (!nodes.containsKey(fromPharmacyId) || !nodes.containsKey(toPharmacyId)) {
            return;
        }
        
        Edge edge = new Edge(fromPharmacyId, toPharmacyId, distance);
        adjacencyList.get(fromPharmacyId).add(edge);
        
        // Add reverse edge for undirected graph
        Edge reverseEdge = new Edge(toPharmacyId, fromPharmacyId, distance);
        adjacencyList.get(toPharmacyId).add(reverseEdge);
    }
    
    /**
     * Find the nearest pharmacies to a given location using Dijkstra's algorithm
     * @param userLatitude user's latitude
     * @param userLongitude user's longitude
     * @param maxDistance maximum distance to search (in km)
     * @param maxResults maximum number of results to return
     * @return list of nearest pharmacies sorted by distance
     */
    public List<PharmacyDistance> findNearestPharmacies(double userLatitude, double userLongitude, 
                                                       double maxDistance, int maxResults) {
        List<PharmacyDistance> results = new ArrayList<>();
        
        for (PharmacyNode pharmacy : nodes.values()) {
            double distance = calculateDistance(userLatitude, userLongitude, 
                                             pharmacy.latitude, pharmacy.longitude);
            
            if (distance <= maxDistance) {
                results.add(new PharmacyDistance(pharmacy, distance));
            }
        }
        
        // Sort by distance and limit results
        results.sort(Comparator.comparingDouble(PharmacyDistance::getDistance));
        
        if (results.size() > maxResults) {
            results = results.subList(0, maxResults);
        }
        
        return results;
    }
    
    /**
     * Find shortest path between two pharmacies using Dijkstra's algorithm
     * @param startPharmacyId starting pharmacy ID
     * @param endPharmacyId destination pharmacy ID
     * @return shortest path information
     */
    public ShortestPath findShortestPath(Long startPharmacyId, Long endPharmacyId) {
        if (!nodes.containsKey(startPharmacyId) || !nodes.containsKey(endPharmacyId)) {
            return null;
        }
        
        Map<Long, Double> distances = new HashMap<>();
        Map<Long, Long> previous = new HashMap<>();
        PriorityQueue<DistanceNode> pq = new PriorityQueue<>();
        
        // Initialize distances
        for (Long pharmacyId : nodes.keySet()) {
            distances.put(pharmacyId, Double.MAX_VALUE);
        }
        distances.put(startPharmacyId, 0.0);
        
        pq.offer(new DistanceNode(startPharmacyId, 0.0));
        
        while (!pq.isEmpty()) {
            DistanceNode current = pq.poll();
            Long currentId = current.pharmacyId;
            double currentDistance = current.distance;
            
            if (currentDistance > distances.get(currentId)) {
                continue; // Skip if we found a shorter path already
            }
            
            if (currentId.equals(endPharmacyId)) {
                break; // Found the destination
            }
            
            // Explore neighbors
            for (Edge edge : adjacencyList.get(currentId)) {
                Long neighborId = edge.toPharmacyId;
                double newDistance = currentDistance + edge.distance;
                
                if (newDistance < distances.get(neighborId)) {
                    distances.put(neighborId, newDistance);
                    previous.put(neighborId, currentId);
                    pq.offer(new DistanceNode(neighborId, newDistance));
                }
            }
        }
        
        // Reconstruct path
        List<Long> path = new ArrayList<>();
        Long current = endPharmacyId;
        
        while (current != null) {
            path.add(0, current);
            current = previous.get(current);
        }
        
        double totalDistance = distances.get(endPharmacyId);
        
        return new ShortestPath(path, totalDistance);
    }
    
    /**
     * Calculate distance between two points using Haversine formula
     * @param lat1 latitude of first point
     * @param lon1 longitude of first point
     * @param lat2 latitude of second point
     * @param lon2 longitude of second point
     * @return distance in kilometers
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in kilometers
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    /**
     * Get all pharmacies in the graph
     * @return list of all pharmacy nodes
     */
    public List<PharmacyNode> getAllPharmacies() {
        return new ArrayList<>(nodes.values());
    }
    
    /**
     * Remove a pharmacy from the graph
     * @param pharmacyId ID of the pharmacy to remove
     */
    public void removePharmacy(Long pharmacyId) {
        nodes.remove(pharmacyId);
        adjacencyList.remove(pharmacyId);
        
        // Remove all edges to/from this pharmacy
        for (List<Edge> edges : adjacencyList.values()) {
            edges.removeIf(edge -> edge.fromPharmacyId.equals(pharmacyId) || 
                                 edge.toPharmacyId.equals(pharmacyId));
        }
    }
    
    /**
     * Get the number of pharmacies in the graph
     * @return number of pharmacy nodes
     */
    public int size() {
        return nodes.size();
    }
    
    /**
     * Check if the graph is empty
     * @return true if no pharmacies are in the graph
     */
    public boolean isEmpty() {
        return nodes.isEmpty();
    }
    
    /**
     * Clear all pharmacies from the graph
     */
    public void clear() {
        nodes.clear();
        adjacencyList.clear();
    }
    
    // Inner classes
    
    public static class PharmacyNode {
        private Long id;
        private double latitude;
        private double longitude;
        private String name;
        
        public PharmacyNode(Long id, double latitude, double longitude, String name) {
            this.id = id;
            this.latitude = latitude;
            this.longitude = longitude;
            this.name = name;
        }
        
        // Getters
        public Long getId() { return id; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public String getName() { return name; }
    }
    
    public static class Edge {
        private Long fromPharmacyId;
        private Long toPharmacyId;
        private double distance;
        
        public Edge(Long fromPharmacyId, Long toPharmacyId, double distance) {
            this.fromPharmacyId = fromPharmacyId;
            this.toPharmacyId = toPharmacyId;
            this.distance = distance;
        }
        
        // Getters
        public Long getFromPharmacyId() { return fromPharmacyId; }
        public Long getToPharmacyId() { return toPharmacyId; }
        public double getDistance() { return distance; }
    }
    
    public static class PharmacyDistance {
        private PharmacyNode pharmacy;
        private double distance;
        
        public PharmacyDistance(PharmacyNode pharmacy, double distance) {
            this.pharmacy = pharmacy;
            this.distance = distance;
        }
        
        // Getters
        public PharmacyNode getPharmacy() { return pharmacy; }
        public double getDistance() { return distance; }
    }
    
    public static class ShortestPath {
        private List<Long> path;
        private double totalDistance;
        
        public ShortestPath(List<Long> path, double totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }
        
        // Getters
        public List<Long> getPath() { return path; }
        public double getTotalDistance() { return totalDistance; }
    }
    
    private static class DistanceNode implements Comparable<DistanceNode> {
        private Long pharmacyId;
        private double distance;
        
        public DistanceNode(Long pharmacyId, double distance) {
            this.pharmacyId = pharmacyId;
            this.distance = distance;
        }
        
        @Override
        public int compareTo(DistanceNode other) {
            return Double.compare(this.distance, other.distance);
        }
    }
} 
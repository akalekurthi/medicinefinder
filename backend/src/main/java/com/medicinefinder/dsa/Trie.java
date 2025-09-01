package com.medicinefinder.dsa;

import java.util.*;

/**
 * Trie data structure for efficient medicine name auto-complete
 * Time Complexity: O(m) for search, O(m) for insertion where m is the length of the string
 * Space Complexity: O(ALPHABET_SIZE * m * n) where n is the number of strings
 */
public class Trie {
    
    private TrieNode root;
    
    public Trie() {
        this.root = new TrieNode();
    }
    
    /**
     * Insert a medicine name into the trie
     * @param medicineName the medicine name to insert
     */
    public void insert(String medicineName) {
        if (medicineName == null || medicineName.trim().isEmpty()) {
            return;
        }
        
        String normalizedName = medicineName.toLowerCase().trim();
        TrieNode current = root;
        
        for (char c : normalizedName.toCharArray()) {
            current.children.putIfAbsent(c, new TrieNode());
            current = current.children.get(c);
        }
        
        current.isEndOfWord = true;
        current.medicineNames.add(medicineName); // Store original case
    }
    
    /**
     * Search for medicine names that start with the given prefix
     * @param prefix the search prefix
     * @param maxResults maximum number of results to return
     * @return list of matching medicine names
     */
    public List<String> searchPrefix(String prefix, int maxResults) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String normalizedPrefix = prefix.toLowerCase().trim();
        TrieNode current = root;
        
        // Navigate to the node representing the prefix
        for (char c : normalizedPrefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return new ArrayList<>(); // Prefix not found
            }
            current = current.children.get(c);
        }
        
        // Collect all medicine names from this node and its descendants
        List<String> results = new ArrayList<>();
        collectMedicineNames(current, results, maxResults);
        
        return results;
    }
    
    /**
     * Search for exact medicine name
     * @param medicineName the exact medicine name to search
     * @return true if the medicine name exists in the trie
     */
    public boolean searchExact(String medicineName) {
        if (medicineName == null || medicineName.trim().isEmpty()) {
            return false;
        }
        
        String normalizedName = medicineName.toLowerCase().trim();
        TrieNode current = root;
        
        for (char c : normalizedName.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return false;
            }
            current = current.children.get(c);
        }
        
        return current.isEndOfWord;
    }
    
    /**
     * Get all medicine names in the trie
     * @return list of all medicine names
     */
    public List<String> getAllMedicineNames() {
        List<String> allNames = new ArrayList<>();
        collectMedicineNames(root, allNames, Integer.MAX_VALUE);
        return allNames;
    }
    
    /**
     * Remove a medicine name from the trie
     * @param medicineName the medicine name to remove
     * @return true if the medicine name was found and removed
     */
    public boolean remove(String medicineName) {
        if (medicineName == null || medicineName.trim().isEmpty()) {
            return false;
        }
        
        String normalizedName = medicineName.toLowerCase().trim();
        return removeHelper(root, normalizedName, 0);
    }
    
    /**
     * Get the total number of medicine names in the trie
     * @return count of medicine names
     */
    public int size() {
        return countMedicineNames(root);
    }
    
    /**
     * Check if the trie is empty
     * @return true if no medicine names are stored
     */
    public boolean isEmpty() {
        return root.children.isEmpty();
    }
    
    /**
     * Clear all medicine names from the trie
     */
    public void clear() {
        root = new TrieNode();
    }
    
    // Private helper methods
    
    private void collectMedicineNames(TrieNode node, List<String> results, int maxResults) {
        if (results.size() >= maxResults) {
            return;
        }
        
        if (node.isEndOfWord) {
            results.addAll(node.medicineNames);
        }
        
        for (TrieNode child : node.children.values()) {
            collectMedicineNames(child, results, maxResults);
        }
    }
    
    private boolean removeHelper(TrieNode node, String medicineName, int index) {
        if (index == medicineName.length()) {
            if (!node.isEndOfWord) {
                return false;
            }
            node.isEndOfWord = false;
            node.medicineNames.clear();
            return node.children.isEmpty();
        }
        
        char c = medicineName.charAt(index);
        TrieNode child = node.children.get(c);
        
        if (child == null) {
            return false;
        }
        
        boolean shouldDeleteChild = removeHelper(child, medicineName, index + 1);
        
        if (shouldDeleteChild) {
            node.children.remove(c);
            return node.children.isEmpty() && !node.isEndOfWord;
        }
        
        return false;
    }
    
    private int countMedicineNames(TrieNode node) {
        int count = node.isEndOfWord ? node.medicineNames.size() : 0;
        
        for (TrieNode child : node.children.values()) {
            count += countMedicineNames(child);
        }
        
        return count;
    }
    
    /**
     * TrieNode class representing a node in the trie
     */
    private static class TrieNode {
        Map<Character, TrieNode> children;
        boolean isEndOfWord;
        Set<String> medicineNames; // Store original case medicine names
        
        TrieNode() {
            this.children = new HashMap<>();
            this.isEndOfWord = false;
            this.medicineNames = new HashSet<>();
        }
    }
} 
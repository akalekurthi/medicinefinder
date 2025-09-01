import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  TextField,
  Autocomplete,
  Card,
  CardContent,
  Grid,
  Button,
  Box,
  Chip,
  Alert,
  CircularProgress,
  Divider,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Paper
} from '@mui/material';
import {
  Search as SearchIcon,
  LocalPharmacy as PharmacyIcon,
  Inventory as InventoryIcon,
  Warning as WarningIcon,
  CheckCircle as CheckCircleIcon,
  LocationOn as LocationIcon
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

// Trie implementation for frontend auto-complete
class Trie {
  constructor() {
    this.root = new TrieNode();
  }

  insert(word) {
    let node = this.root;
    for (const char of word.toLowerCase()) {
      if (!node.children[char]) {
        node.children[char] = new TrieNode();
      }
      node = node.children[char];
    }
    node.isEndOfWord = true;
    node.originalWord = word;
  }

  searchPrefix(prefix) {
    let node = this.root;
    for (const char of prefix.toLowerCase()) {
      if (!node.children[char]) {
        return [];
      }
      node = node.children[char];
    }
    return this.collectWords(node, prefix.toLowerCase());
  }

  collectWords(node, prefix) {
    const words = [];
    if (node.isEndOfWord) {
      words.push(node.originalWord);
    }
    for (const [char, childNode] of Object.entries(node.children)) {
      words.push(...this.collectWords(childNode, prefix + char));
    }
    return words.slice(0, 10); // Limit to 10 suggestions
  }
}

class TrieNode {
  constructor() {
    this.children = {};
    this.isEndOfWord = false;
    this.originalWord = '';
  }
}

const MedicineSearch = () => {
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState('');
  const [suggestions, setSuggestions] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [selectedMedicine, setSelectedMedicine] = useState(null);
  const [pharmacies, setPharmacies] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [trie, setTrie] = useState(new Trie());

  // Load medicine names into Trie on component mount
  useEffect(() => {
    loadMedicines();
  }, []);

  const loadMedicines = async () => {
    try {
      setLoading(true);
      const response = await axios.get('/api/medicines');
      const medicineNames = response.data.map(medicine => medicine.name);
      
      // Build Trie with medicine names
      const newTrie = new Trie();
      medicineNames.forEach(name => newTrie.insert(name));
      setTrie(newTrie);
      
      setMedicines(response.data);
    } catch (error) {
      console.error('Error loading medicines:', error);
      setError('Failed to load medicines');
    } finally {
      setLoading(false);
    }
  };

  const handleSearchChange = (event, value) => {
    setSearchQuery(value);
    
    if (value && value.length >= 2) {
      const suggestions = trie.searchPrefix(value);
      setSuggestions(suggestions);
    } else {
      setSuggestions([]);
    }
  };

  const handleMedicineSelect = async (medicineName) => {
    if (!medicineName) return;

    try {
      setLoading(true);
      setError('');

      // Find the selected medicine
      const medicine = medicines.find(m => m.name === medicineName);
      if (!medicine) {
        setError('Medicine not found');
        return;
      }

      setSelectedMedicine(medicine);

      // Search for pharmacies with this medicine
      const response = await axios.get(`/api/medicines/${medicine.id}/availability`);
      setPharmacies(response.data);
    } catch (error) {
      console.error('Error searching medicine availability:', error);
      setError('Failed to search medicine availability');
    } finally {
      setLoading(false);
    }
  };

  const getAvailabilityColor = (quantity) => {
    if (quantity === 0) return 'error';
    if (quantity <= 10) return 'warning';
    return 'success';
  };

  const getAvailabilityText = (quantity) => {
    if (quantity === 0) return 'Out of Stock';
    if (quantity <= 10) return 'Low Stock';
    return 'In Stock';
  };

  const handlePharmacyClick = (pharmacy) => {
    navigate('/pharmacy-finder', { 
      state: { 
        selectedPharmacy: pharmacy,
        selectedMedicine: selectedMedicine 
      } 
    });
  };

  const handleSOS = () => {
    if (selectedMedicine) {
      navigate('/sos', { 
        state: { 
          selectedMedicine: selectedMedicine 
        } 
      });
    }
  };

  return (
    <Container maxWidth="lg">
      <Typography variant="h4" component="h1" gutterBottom sx={{ mb: 4 }}>
        Medicine Search
      </Typography>

      {/* Search Section */}
      <Paper sx={{ p: 3, mb: 4 }}>
        <Typography variant="h6" gutterBottom>
          Search for Medicines
        </Typography>
        <Typography variant="body2" color="text.secondary" paragraph>
          Use our intelligent search powered by Trie data structure for instant auto-complete suggestions.
        </Typography>
        
        <Autocomplete
          freeSolo
          options={suggestions}
          value={searchQuery}
          onChange={(event, value) => handleMedicineSelect(value)}
          onInputChange={handleSearchChange}
          loading={loading}
          renderInput={(params) => (
            <TextField
              {...params}
              label="Search medicines..."
              variant="outlined"
              fullWidth
              InputProps={{
                ...params.InputProps,
                endAdornment: (
                  <>
                    {loading ? <CircularProgress color="inherit" size={20} /> : null}
                    {params.InputProps.endAdornment}
                  </>
                ),
              }}
            />
          )}
          renderOption={(props, option) => (
            <li {...props}>
              <SearchIcon sx={{ mr: 1, color: 'primary.main' }} />
              {option}
            </li>
          )}
        />

        {error && (
          <Alert severity="error" sx={{ mt: 2 }}>
            {error}
          </Alert>
        )}
      </Paper>

      {/* Selected Medicine Details */}
      {selectedMedicine && (
        <Paper sx={{ p: 3, mb: 4 }}>
          <Typography variant="h6" gutterBottom>
            Medicine Details
          </Typography>
          <Grid container spacing={2}>
            <Grid item xs={12} md={6}>
              <Typography variant="subtitle1" color="primary">
                {selectedMedicine.name}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Generic: {selectedMedicine.genericName || 'N/A'}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Type: {selectedMedicine.type}
              </Typography>
            </Grid>
            <Grid item xs={12} md={6}>
              <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
                {selectedMedicine.isPrescriptionRequired && (
                  <Chip label="Prescription Required" color="warning" size="small" />
                )}
                {selectedMedicine.isControlledSubstance && (
                  <Chip label="Controlled Substance" color="error" size="small" />
                )}
                <Chip label={selectedMedicine.strength || 'N/A'} variant="outlined" size="small" />
              </Box>
            </Grid>
          </Grid>
          
          <Box sx={{ mt: 2 }}>
            <Button
              variant="contained"
              color="error"
              startIcon={<WarningIcon />}
              onClick={handleSOS}
            >
              Send SOS Request
            </Button>
          </Box>
        </Paper>
      )}

      {/* Pharmacy Results */}
      {pharmacies.length > 0 && (
        <Paper sx={{ p: 3 }}>
          <Typography variant="h6" gutterBottom>
            Available at Pharmacies
          </Typography>
          <Grid container spacing={3}>
            {pharmacies.map((pharmacy) => (
              <Grid item xs={12} md={6} lg={4} key={pharmacy.id}>
                <Card 
                  sx={{ 
                    cursor: 'pointer',
                    '&:hover': { boxShadow: 3 }
                  }}
                  onClick={() => handlePharmacyClick(pharmacy)}
                >
                  <CardContent>
                    <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                      <PharmacyIcon sx={{ mr: 1, color: 'primary.main' }} />
                      <Typography variant="h6" component="div">
                        {pharmacy.name}
                      </Typography>
                    </Box>
                    
                    <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                      <LocationIcon sx={{ mr: 1, fontSize: 'small', color: 'text.secondary' }} />
                      <Typography variant="body2" color="text.secondary">
                        {pharmacy.address}
                      </Typography>
                    </Box>
                    
                    <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                      <InventoryIcon sx={{ mr: 1, fontSize: 'small', color: 'text.secondary' }} />
                      <Typography variant="body2" color="text.secondary">
                        Stock: {pharmacy.stockQuantity}
                      </Typography>
                    </Box>
                    
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <Chip
                        label={getAvailabilityText(pharmacy.stockQuantity)}
                        color={getAvailabilityColor(pharmacy.stockQuantity)}
                        size="small"
                        icon={pharmacy.stockQuantity > 0 ? <CheckCircleIcon /> : <WarningIcon />}
                      />
                      <Typography variant="body2" color="primary">
                        ${pharmacy.price || 'N/A'}
                      </Typography>
                    </Box>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </Paper>
      )}

      {/* No Results */}
      {selectedMedicine && pharmacies.length === 0 && !loading && (
        <Paper sx={{ p: 3, textAlign: 'center' }}>
          <WarningIcon sx={{ fontSize: 60, color: 'warning.main', mb: 2 }} />
          <Typography variant="h6" gutterBottom>
            No Pharmacies Found
          </Typography>
          <Typography variant="body2" color="text.secondary" paragraph>
            This medicine is currently not available at any nearby pharmacies.
          </Typography>
          <Button
            variant="contained"
            color="error"
            startIcon={<WarningIcon />}
            onClick={handleSOS}
          >
            Send SOS Request
          </Button>
        </Paper>
      )}

      {/* DSA Information */}
      <Paper sx={{ p: 3, mt: 4, bgcolor: 'grey.50' }}>
        <Typography variant="h6" gutterBottom>
          🧩 Data Structure Implementation
        </Typography>
        <Typography variant="body2" paragraph>
          This search feature is powered by a <strong>Trie (Prefix Tree)</strong> data structure:
        </Typography>
        <List dense>
          <ListItem>
            <ListItemIcon>
              <CheckCircleIcon color="primary" />
            </ListItemIcon>
            <ListItemText 
              primary="Auto-complete Suggestions" 
              secondary="O(m) time complexity for prefix search where m is the length of the prefix"
            />
          </ListItem>
          <ListItem>
            <ListItemIcon>
              <CheckCircleIcon color="primary" />
            </ListItemIcon>
            <ListItemText 
              primary="Fast Lookup" 
              secondary="Instant medicine name suggestions as you type"
            />
          </ListItem>
          <ListItem>
            <ListItemIcon>
              <CheckCircleIcon color="primary" />
            </ListItemIcon>
            <ListItemText 
              primary="Memory Efficient" 
              secondary="Shared prefixes reduce memory usage"
            />
          </ListItem>
        </List>
      </Paper>
    </Container>
  );
};

export default MedicineSearch; 
import React, { useState, useEffect } from 'react';
import {
  Container,
  Paper,
  TextField,
  Button,
  Typography,
  Box,
  Card,
  CardContent,
  Grid,
  Chip,
  Alert,
  CircularProgress,
  Divider,
  Accordion,
  AccordionSummary,
  AccordionDetails
} from '@mui/material';
import {
  Search as SearchIcon,
  LocationOn as LocationIcon,
  Phone as PhoneIcon,
  LocalPharmacy as PharmacyIcon,
  ExpandMore as ExpandMoreIcon
} from '@mui/icons-material';
import axios from 'axios';

const PharmacyFinder = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const [userLocation, setUserLocation] = useState(null);
  const [pharmacies, setPharmacies] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [selectedMedicine, setSelectedMedicine] = useState(null);

  // Client-side Graph implementation for demonstration
  const [graphStats, setGraphStats] = useState({
    nodes: 0,
    edges: 0,
    density: 0
  });

  // Client-side Priority Queue implementation for demonstration
  const [priorityQueueStats, setPriorityQueueStats] = useState({
    size: 0,
    isEmpty: true
  });

  useEffect(() => {
    getCurrentLocation();
  }, []);

  const getCurrentLocation = () => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setUserLocation({
            latitude: position.coords.latitude,
            longitude: position.coords.longitude
          });
        },
        (error) => {
          setError('Unable to get your location. Please enter coordinates manually.');
        }
      );
    } else {
      setError('Geolocation is not supported by this browser.');
    }
  };

  const searchPharmacies = async () => {
    if (!searchQuery.trim() || !userLocation) {
      setError('Please enter a medicine name and ensure location is available.');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const response = await axios.get('/api/pharmacy-finder/search', {
        params: {
          medicineName: searchQuery,
          latitude: userLocation.latitude,
          longitude: userLocation.longitude,
          maxResults: 10
        }
      });

      setPharmacies(response.data);
      
      // Update DSA statistics
      updateDSAStats();
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to search pharmacies');
    } finally {
      setLoading(false);
    }
  };

  const updateDSAStats = () => {
    // Simulate Graph statistics
    setGraphStats({
      nodes: pharmacies.length,
      edges: Math.floor(pharmacies.length * 0.3), // Simulate connections
      density: (pharmacies.length * 0.3) / (pharmacies.length * (pharmacies.length - 1) / 2)
    });

    // Simulate Priority Queue statistics
    setPriorityQueueStats({
      size: pharmacies.length,
      isEmpty: pharmacies.length === 0
    });
  };

  const calculateDistance = (lat1, lon1, lat2, lon2) => {
    const R = 6371; // Earth's radius in kilometers
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
              Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
              Math.sin(dLon/2) * Math.sin(dLon/2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    return R * c;
  };

  return (
    <Container maxWidth="lg">
      <Box sx={{ mt: 4, mb: 4 }}>
        <Typography variant="h4" component="h1" gutterBottom align="center">
          Find Nearest Pharmacies
        </Typography>
        
        <Typography variant="body1" color="text.secondary" align="center" sx={{ mb: 4 }}>
          Search for medicines and find the nearest pharmacies with availability
        </Typography>

        {/* Search Section */}
        <Paper elevation={3} sx={{ p: 3, mb: 3 }}>
          <Grid container spacing={2} alignItems="center">
            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                label="Search Medicine"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Enter medicine name..."
                onKeyPress={(e) => e.key === 'Enter' && searchPharmacies()}
              />
            </Grid>
            <Grid item xs={12} md={3}>
              <Button
                fullWidth
                variant="contained"
                startIcon={<SearchIcon />}
                onClick={searchPharmacies}
                disabled={loading || !userLocation}
              >
                {loading ? <CircularProgress size={20} /> : 'Search'}
              </Button>
            </Grid>
            <Grid item xs={12} md={3}>
              <Button
                fullWidth
                variant="outlined"
                startIcon={<LocationIcon />}
                onClick={getCurrentLocation}
              >
                Get Location
              </Button>
            </Grid>
          </Grid>

          {userLocation && (
            <Box sx={{ mt: 2 }}>
              <Chip
                icon={<LocationIcon />}
                label={`Location: ${userLocation.latitude.toFixed(4)}, ${userLocation.longitude.toFixed(4)}`}
                color="primary"
                variant="outlined"
              />
            </Box>
          )}
        </Paper>

        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* DSA Information Section */}
        <Accordion sx={{ mb: 3 }}>
          <AccordionSummary expandIcon={<ExpandMoreIcon />}>
            <Typography variant="h6">DSA Integration Details</Typography>
          </AccordionSummary>
          <AccordionDetails>
            <Grid container spacing={3}>
              <Grid item xs={12} md={6}>
                <Typography variant="h6" gutterBottom>Graph (Dijkstra's Algorithm)</Typography>
                <Typography variant="body2" color="text.secondary">
                  Used to find the shortest path between pharmacies and calculate distances efficiently.
                </Typography>
                <Box sx={{ mt: 2 }}>
                  <Chip label={`Nodes: ${graphStats.nodes}`} size="small" sx={{ mr: 1 }} />
                  <Chip label={`Edges: ${graphStats.edges}`} size="small" sx={{ mr: 1 }} />
                  <Chip label={`Density: ${graphStats.density.toFixed(3)}`} size="small" />
                </Box>
              </Grid>
              <Grid item xs={12} md={6}>
                <Typography variant="h6" gutterBottom>Priority Queue (Min-Heap)</Typography>
                <Typography variant="body2" color="text.secondary">
                  Used to rank pharmacies by distance and availability score for optimal results.
                </Typography>
                <Box sx={{ mt: 2 }}>
                  <Chip label={`Size: ${priorityQueueStats.size}`} size="small" sx={{ mr: 1 }} />
                  <Chip 
                    label={priorityQueueStats.isEmpty ? 'Empty' : 'Has Items'} 
                    size="small" 
                    color={priorityQueueStats.isEmpty ? 'error' : 'success'}
                  />
                </Box>
              </Grid>
            </Grid>
          </AccordionDetails>
        </Accordion>

        {/* Results Section */}
        {pharmacies.length > 0 && (
          <Box>
            <Typography variant="h5" gutterBottom>
              Found {pharmacies.length} Pharmacies
            </Typography>
            
            <Grid container spacing={3}>
              {pharmacies.map((pharmacy, index) => (
                <Grid item xs={12} md={6} lg={4} key={pharmacy.pharmacyId}>
                  <Card elevation={2}>
                    <CardContent>
                      <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                        <PharmacyIcon color="primary" sx={{ mr: 1 }} />
                        <Typography variant="h6" component="h2">
                          {pharmacy.pharmacyName}
                        </Typography>
                      </Box>
                      
                      <Typography variant="body2" color="text.secondary" gutterBottom>
                        <LocationIcon fontSize="small" sx={{ mr: 0.5, verticalAlign: 'middle' }} />
                        {pharmacy.pharmacyAddress}
                      </Typography>
                      
                      <Typography variant="body2" color="text.secondary" gutterBottom>
                        <PhoneIcon fontSize="small" sx={{ mr: 0.5, verticalAlign: 'middle' }} />
                        {pharmacy.pharmacyPhone}
                      </Typography>
                      
                      <Divider sx={{ my: 1 }} />
                      
                      <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                        <Typography variant="body2">
                          Distance: {pharmacy.distance.toFixed(2)} km
                        </Typography>
                        <Typography variant="body2">
                          Price: ${pharmacy.price}
                        </Typography>
                      </Box>
                      
                      <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                        <Typography variant="body2">
                          Available: {pharmacy.availableQuantity}
                        </Typography>
                        <Typography variant="body2">
                          Score: {(pharmacy.availabilityScore * 100).toFixed(1)}%
                        </Typography>
                      </Box>
                      
                      <Box sx={{ mt: 2 }}>
                        <Chip 
                          label={pharmacy.medicineName} 
                          size="small" 
                          color="primary" 
                          variant="outlined"
                        />
                      </Box>
                    </CardContent>
                  </Card>
                </Grid>
              ))}
            </Grid>
          </Box>
        )}

        {loading && (
          <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
            <CircularProgress />
          </Box>
        )}
      </Box>
    </Container>
  );
};

export default PharmacyFinder; 
import React, { useState, useEffect, useContext } from 'react';
import {
  Container,
  Grid,
  Paper,
  Typography,
  Box,
  Card,
  CardContent,
  Button,
  Avatar,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Chip,
  Divider,
  Alert,
  CircularProgress,
  IconButton,
  Tooltip
} from '@mui/material';
import {
  Person as PersonIcon,
  Search as SearchIcon,
  LocalPharmacy as PharmacyIcon,
  Warning as WarningIcon,
  LocationOn as LocationIcon,
  Phone as PhoneIcon,
  Email as EmailIcon,
  Edit as EditIcon,
  History as HistoryIcon,
  Favorite as FavoriteIcon,
  Notifications as NotificationsIcon
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import axios from 'axios';

const UserDashboard = () => {
  const { user, logout } = useContext(AuthContext);
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [userStats, setUserStats] = useState({
    totalSearches: 0,
    favoritePharmacies: 0,
    emergencyRequests: 0
  });
  const [recentSearches, setRecentSearches] = useState([]);
  const [nearbyPharmacies, setNearbyPharmacies] = useState([]);
  const [userLocation, setUserLocation] = useState(null);

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    
    loadDashboardData();
    getCurrentLocation();
  }, [user, navigate]);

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
          console.log('Location not available:', error);
        }
      );
    }
  };

  const loadDashboardData = async () => {
    try {
      setLoading(true);
      
      // Load user statistics
      const statsResponse = await axios.get('/api/users/statistics', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setUserStats(statsResponse.data);

      // Load recent searches
      const searchesResponse = await axios.get('/api/users/recent-searches', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setRecentSearches(searchesResponse.data);

      // Load nearby pharmacies
      if (userLocation) {
        const pharmaciesResponse = await axios.get('/api/pharmacy-finder/nearby', {
          params: {
            latitude: userLocation.latitude,
            longitude: userLocation.longitude,
            maxDistance: 5,
            maxResults: 5
          },
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
        setNearbyPharmacies(pharmaciesResponse.data);
      }
    } catch (err) {
      setError('Failed to load dashboard data');
      console.error('Dashboard load error:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const handleEditProfile = () => {
    navigate('/profile/edit');
  };

  const handleSearchMedicine = () => {
    navigate('/medicine-search');
  };

  const handleFindPharmacy = () => {
    navigate('/pharmacy-finder');
  };

  const handleSOS = () => {
    navigate('/sos');
  };

  if (loading) {
    return (
      <Container maxWidth="lg">
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}>
          <CircularProgress />
        </Box>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Box sx={{ mt: 4, mb: 4 }}>
        {/* Header */}
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
          <Typography variant="h4" component="h1">
            Welcome back, {user?.name}!
          </Typography>
          <Button variant="outlined" onClick={handleLogout}>
            Logout
          </Button>
        </Box>

        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        <Grid container spacing={3}>
          {/* User Profile Card */}
          <Grid item xs={12} md={4}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ width: 64, height: 64, mr: 2 }}>
                  <PersonIcon fontSize="large" />
                </Avatar>
                <Box>
                  <Typography variant="h6">{user?.name}</Typography>
                  <Typography variant="body2" color="text.secondary">
                    {user?.email}
                  </Typography>
                </Box>
                <Tooltip title="Edit Profile">
                  <IconButton size="small" onClick={handleEditProfile} sx={{ ml: 'auto' }}>
                    <EditIcon />
                  </IconButton>
                </Tooltip>
              </Box>
              
              <Divider sx={{ my: 2 }} />
              
              <List dense>
                <ListItem>
                  <ListItemIcon>
                    <PhoneIcon fontSize="small" />
                  </ListItemIcon>
                  <ListItemText 
                    primary="Phone" 
                    secondary={user?.phone || 'Not provided'} 
                  />
                </ListItem>
                <ListItem>
                  <ListItemIcon>
                    <LocationIcon fontSize="small" />
                  </ListItemIcon>
                  <ListItemText 
                    primary="Location" 
                    secondary={user?.address || 'Not provided'} 
                  />
                </ListItem>
              </List>
            </Paper>
          </Grid>

          {/* Quick Actions */}
          <Grid item xs={12} md={8}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Typography variant="h6" gutterBottom>
                Quick Actions
              </Typography>
              
              <Grid container spacing={2}>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    startIcon={<SearchIcon />}
                    onClick={handleSearchMedicine}
                    sx={{ height: 80 }}
                  >
                    Search Medicine
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    startIcon={<PharmacyIcon />}
                    onClick={handleFindPharmacy}
                    sx={{ height: 80 }}
                  >
                    Find Pharmacy
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    color="error"
                    startIcon={<WarningIcon />}
                    onClick={handleSOS}
                    sx={{ height: 80 }}
                  >
                    Emergency SOS
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="outlined"
                    startIcon={<NotificationsIcon />}
                    onClick={() => navigate('/notifications')}
                    sx={{ height: 80 }}
                  >
                    Notifications
                  </Button>
                </Grid>
              </Grid>
            </Paper>
          </Grid>

          {/* Statistics */}
          <Grid item xs={12}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Typography variant="h6" gutterBottom>
                Your Activity
              </Typography>
              
              <Grid container spacing={3}>
                <Grid item xs={12} sm={4}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <SearchIcon color="primary" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="primary">
                        {userStats.totalSearches}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Total Searches
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={4}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <FavoriteIcon color="secondary" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="secondary">
                        {userStats.favoritePharmacies}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Favorite Pharmacies
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={4}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <WarningIcon color="error" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="error">
                        {userStats.emergencyRequests}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Emergency Requests
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
              </Grid>
            </Paper>
          </Grid>

          {/* Recent Searches */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <HistoryIcon sx={{ mr: 1 }} />
                <Typography variant="h6">
                  Recent Searches
                </Typography>
              </Box>
              
              {recentSearches.length > 0 ? (
                <List dense>
                  {recentSearches.slice(0, 5).map((search, index) => (
                    <ListItem key={index} divider>
                      <ListItemIcon>
                        <SearchIcon fontSize="small" />
                      </ListItemIcon>
                      <ListItemText
                        primary={search.medicineName}
                        secondary={`${search.pharmacyCount} pharmacies found`}
                      />
                      <Chip 
                        label={search.date} 
                        size="small" 
                        variant="outlined"
                      />
                    </ListItem>
                  ))}
                </List>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  No recent searches
                </Typography>
              )}
            </Paper>
          </Grid>

          {/* Nearby Pharmacies */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <LocationIcon sx={{ mr: 1 }} />
                <Typography variant="h6">
                  Nearby Pharmacies
                </Typography>
              </Box>
              
              {nearbyPharmacies.length > 0 ? (
                <List dense>
                  {nearbyPharmacies.map((pharmacy, index) => (
                    <ListItem key={index} divider>
                      <ListItemIcon>
                        <PharmacyIcon fontSize="small" />
                      </ListItemIcon>
                      <ListItemText
                        primary={pharmacy.name}
                        secondary={`${pharmacy.distance.toFixed(2)} km away`}
                      />
                      <Chip 
                        label="Open" 
                        size="small" 
                        color="success"
                        variant="outlined"
                      />
                    </ListItem>
                  ))}
                </List>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  No nearby pharmacies found
                </Typography>
              )}
            </Paper>
          </Grid>
        </Grid>
      </Box>
    </Container>
  );
};

export default UserDashboard; 
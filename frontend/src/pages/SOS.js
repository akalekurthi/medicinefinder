import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  TextField,
  Button,
  Card,
  CardContent,
  Grid,
  Box,
  Alert,
  CircularProgress,
  Slider,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Chip,
  Paper,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Divider
} from '@mui/material';
import {
  Emergency as EmergencyIcon,
  Warning as WarningIcon,
  CheckCircle as CheckCircleIcon,
  Schedule as ScheduleIcon,
  LocationOn as LocationIcon,
  Phone as PhoneIcon,
  Email as EmailIcon,
  PriorityHigh as PriorityIcon
} from '@mui/icons-material';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import axios from 'axios';

// Queue implementation for SOS notifications
class SOSQueue {
  constructor() {
    this.queue = [];
    this.processing = false;
  }

  enqueue(request) {
    this.queue.push({
      ...request,
      id: Date.now() + Math.random(),
      timestamp: new Date(),
      status: 'pending'
    });
    return this.queue[this.queue.length - 1];
  }

  dequeue() {
    if (this.isEmpty()) return null;
    return this.queue.shift();
  }

  peek() {
    if (this.isEmpty()) return null;
    return this.queue[0];
  }

  isEmpty() {
    return this.queue.length === 0;
  }

  size() {
    return this.queue.length;
  }

  getUrgentRequests() {
    return this.queue.filter(request => request.urgencyLevel >= 4);
  }

  clear() {
    this.queue = [];
  }
}

const SOS = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();
  
  const [sosQueue] = useState(new SOSQueue());
  const [selectedMedicine, setSelectedMedicine] = useState(null);
  const [formData, setFormData] = useState({
    medicineName: '',
    quantityNeeded: 1,
    urgencyLevel: 3,
    notes: '',
    contactPreference: 'EMAIL',
    preferredPharmacy: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [pharmacies, setPharmacies] = useState([]);

  useEffect(() => {
    if (location.state?.selectedMedicine) {
      const medicine = location.state.selectedMedicine;
      setSelectedMedicine(medicine);
      setFormData(prev => ({
        ...prev,
        medicineName: medicine.name
      }));
    }
    loadPharmacies();
  }, [location.state]);

  const loadPharmacies = async () => {
    try {
      const response = await axios.get('/api/pharmacies');
      setPharmacies(response.data);
    } catch (error) {
      console.error('Error loading pharmacies:', error);
    }
  };

  const handleInputChange = (field, value) => {
    setFormData(prev => ({
      ...prev,
      [field]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!isAuthenticated()) {
      setError('Please login to send SOS requests');
      return;
    }

    if (!formData.medicineName.trim()) {
      setError('Please enter a medicine name');
      return;
    }

    try {
      setLoading(true);
      setError('');
      setSuccess('');

      // Create SOS request
      const sosRequest = {
        userId: user.id,
        medicineName: formData.medicineName,
        quantityNeeded: formData.quantityNeeded,
        urgencyLevel: formData.urgencyLevel,
        notes: formData.notes,
        contactPreference: formData.contactPreference,
        preferredPharmacyId: formData.preferredPharmacy || null
      };

      // Add to local queue
      const queuedRequest = sosQueue.enqueue(sosRequest);

      // Send to backend
      const response = await axios.post('/api/sos', sosRequest, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      });

      setSuccess(`SOS request sent successfully! Request ID: ${queuedRequest.id}`);
      
      // Reset form
      setFormData({
        medicineName: '',
        quantityNeeded: 1,
        urgencyLevel: 3,
        notes: '',
        contactPreference: 'EMAIL',
        preferredPharmacy: ''
      });
      setSelectedMedicine(null);

    } catch (error) {
      console.error('Error sending SOS request:', error);
      setError(error.response?.data?.message || 'Failed to send SOS request');
    } finally {
      setLoading(false);
    }
  };

  const getUrgencyColor = (level) => {
    if (level >= 4) return 'error';
    if (level >= 3) return 'warning';
    return 'success';
  };

  const getUrgencyText = (level) => {
    if (level >= 5) return 'Critical';
    if (level >= 4) return 'High';
    if (level >= 3) return 'Medium';
    return 'Low';
  };

  const getUrgencyDescription = (level) => {
    if (level >= 5) return 'Life-threatening emergency';
    if (level >= 4) return 'Urgent medical need';
    if (level >= 3) return 'Important medication';
    return 'Regular medication';
  };

  return (
    <Container maxWidth="lg">
      <Typography variant="h4" component="h1" gutterBottom sx={{ mb: 4 }}>
        🚨 Emergency SOS Request
      </Typography>

      <Alert severity="warning" sx={{ mb: 4 }}>
        <Typography variant="body1" fontWeight="bold">
          Emergency Medicine Request System
        </Typography>
        <Typography variant="body2">
          Use this feature only for urgent medicine needs. Your request will be prioritized and sent to nearby pharmacies immediately.
        </Typography>
      </Alert>

      <Grid container spacing={4}>
        {/* SOS Form */}
        <Grid item xs={12} md={8}>
          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              Send Emergency Request
            </Typography>
            
            <form onSubmit={handleSubmit}>
              <Grid container spacing={3}>
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Medicine Name"
                    value={formData.medicineName}
                    onChange={(e) => handleInputChange('medicineName', e.target.value)}
                    required
                    placeholder="Enter medicine name..."
                  />
                </Grid>

                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    type="number"
                    label="Quantity Needed"
                    value={formData.quantityNeeded}
                    onChange={(e) => handleInputChange('quantityNeeded', parseInt(e.target.value))}
                    inputProps={{ min: 1, max: 100 }}
                    required
                  />
                </Grid>

                <Grid item xs={12} sm={6}>
                  <FormControl fullWidth>
                    <InputLabel>Contact Preference</InputLabel>
                    <Select
                      value={formData.contactPreference}
                      onChange={(e) => handleInputChange('contactPreference', e.target.value)}
                      label="Contact Preference"
                    >
                      <MenuItem value="EMAIL">Email</MenuItem>
                      <MenuItem value="PHONE">Phone</MenuItem>
                      <MenuItem value="SMS">SMS</MenuItem>
                    </Select>
                  </FormControl>
                </Grid>

                <Grid item xs={12}>
                  <Typography gutterBottom>
                    Urgency Level: {getUrgencyText(formData.urgencyLevel)}
                  </Typography>
                  <Slider
                    value={formData.urgencyLevel}
                    onChange={(e, value) => handleInputChange('urgencyLevel', value)}
                    min={1}
                    max={5}
                    marks
                    valueLabelDisplay="auto"
                    color={getUrgencyColor(formData.urgencyLevel)}
                  />
                  <Typography variant="body2" color="text.secondary">
                    {getUrgencyDescription(formData.urgencyLevel)}
                  </Typography>
                </Grid>

                <Grid item xs={12}>
                  <FormControl fullWidth>
                    <InputLabel>Preferred Pharmacy (Optional)</InputLabel>
                    <Select
                      value={formData.preferredPharmacy}
                      onChange={(e) => handleInputChange('preferredPharmacy', e.target.value)}
                      label="Preferred Pharmacy (Optional)"
                    >
                      <MenuItem value="">Any Pharmacy</MenuItem>
                      {pharmacies.map((pharmacy) => (
                        <MenuItem key={pharmacy.id} value={pharmacy.id}>
                          {pharmacy.name}
                        </MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>

                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    multiline
                    rows={3}
                    label="Additional Notes"
                    value={formData.notes}
                    onChange={(e) => handleInputChange('notes', e.target.value)}
                    placeholder="Any additional information about your emergency..."
                  />
                </Grid>

                <Grid item xs={12}>
                  <Button
                    type="submit"
                    variant="contained"
                    color="error"
                    size="large"
                    fullWidth
                    disabled={loading}
                    startIcon={loading ? <CircularProgress size={20} /> : <EmergencyIcon />}
                  >
                    {loading ? 'Sending SOS Request...' : 'Send Emergency SOS Request'}
                  </Button>
                </Grid>
              </Grid>
            </form>

            {error && (
              <Alert severity="error" sx={{ mt: 2 }}>
                {error}
              </Alert>
            )}

            {success && (
              <Alert severity="success" sx={{ mt: 2 }}>
                {success}
              </Alert>
            )}
          </Paper>
        </Grid>

        {/* Information Panel */}
        <Grid item xs={12} md={4}>
          <Paper sx={{ p: 3, mb: 3 }}>
            <Typography variant="h6" gutterBottom>
              <EmergencyIcon sx={{ mr: 1, color: 'error.main' }} />
              How SOS Works
            </Typography>
            <List dense>
              <ListItem>
                <ListItemIcon>
                  <PriorityIcon color="primary" />
                </ListItemIcon>
                <ListItemText 
                  primary="Priority Queue" 
                  secondary="Requests are processed by urgency level"
                />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <LocationIcon color="primary" />
                </ListItemIcon>
                <ListItemText 
                  primary="Nearest Pharmacies" 
                  secondary="Sent to closest available pharmacies"
                />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <ScheduleIcon color="primary" />
                </ListItemIcon>
                <ListItemText 
                  primary="Real-time Processing" 
                  secondary="Immediate notification to pharmacies"
                />
              </ListItem>
            </List>
          </Paper>

          <Paper sx={{ p: 3, mb: 3 }}>
            <Typography variant="h6" gutterBottom>
              Queue Status
            </Typography>
            <Box sx={{ textAlign: 'center', py: 2 }}>
              <Typography variant="h4" color="primary">
                {sosQueue.size()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Pending Requests
              </Typography>
            </Box>
            <Box sx={{ textAlign: 'center', py: 2 }}>
              <Typography variant="h4" color="error">
                {sosQueue.getUrgentRequests().length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Urgent Requests
              </Typography>
            </Box>
          </Paper>

          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              🧩 Queue Data Structure
            </Typography>
            <Typography variant="body2" paragraph>
              SOS requests use a <strong>Queue (FIFO)</strong> with priority handling:
            </Typography>
            <List dense>
              <ListItem>
                <ListItemIcon>
                  <CheckCircleIcon color="primary" />
                </ListItemIcon>
                <ListItemText 
                  primary="First In, First Out" 
                  secondary="O(1) enqueue and dequeue operations"
                />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <CheckCircleIcon color="primary" />
                </ListItemIcon>
                <ListItemText 
                  primary="Priority Processing" 
                  secondary="High urgency requests processed first"
                />
              </ListItem>
              <ListItem>
                <ListItemIcon>
                  <CheckCircleIcon color="primary" />
                </ListItemIcon>
                <ListItemText 
                  primary="BFS-style Broadcast" 
                  secondary="Notifications sent to multiple pharmacies"
                />
              </ListItem>
            </List>
          </Paper>
        </Grid>
      </Grid>

      {/* Selected Medicine Info */}
      {selectedMedicine && (
        <Paper sx={{ p: 3, mt: 4 }}>
          <Typography variant="h6" gutterBottom>
            Selected Medicine Information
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
              </Box>
            </Grid>
          </Grid>
        </Paper>
      )}
    </Container>
  );
};

export default SOS; 
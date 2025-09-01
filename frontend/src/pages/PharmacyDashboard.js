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
  Tooltip,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow
} from '@mui/material';
import {
  LocalPharmacy as PharmacyIcon,
  Inventory as InventoryIcon,
  Notifications as NotificationsIcon,
  Warning as WarningIcon,
  TrendingUp as TrendingUpIcon,
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  Visibility as ViewIcon,
  CheckCircle as CheckCircleIcon,
  Cancel as CancelIcon
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import axios from 'axios';

const PharmacyDashboard = () => {
  const { user, logout } = useContext(AuthContext);
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [pharmacyStats, setPharmacyStats] = useState({
    totalMedicines: 0,
    lowStockItems: 0,
    pendingRequests: 0,
    totalRevenue: 0
  });
  const [lowStockItems, setLowStockItems] = useState([]);
  const [pendingRequests, setPendingRequests] = useState([]);
  const [recentTransactions, setRecentTransactions] = useState([]);

  useEffect(() => {
    if (!user || user.role !== 'PHARMACY') {
      navigate('/login');
      return;
    }
    
    loadDashboardData();
  }, [user, navigate]);

  const loadDashboardData = async () => {
    try {
      setLoading(true);
      
      // Load pharmacy statistics
      const statsResponse = await axios.get('/api/pharmacies/statistics', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setPharmacyStats(statsResponse.data);

      // Load low stock items
      const lowStockResponse = await axios.get('/api/stocks/low-stock', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setLowStockItems(lowStockResponse.data);

      // Load pending requests
      const requestsResponse = await axios.get('/api/requests/pending', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setPendingRequests(requestsResponse.data);

      // Load recent transactions
      const transactionsResponse = await axios.get('/api/pharmacies/recent-transactions', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setRecentTransactions(transactionsResponse.data);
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

  const handleManageInventory = () => {
    navigate('/pharmacy/inventory');
  };

  const handleViewRequests = () => {
    navigate('/pharmacy/requests');
  };

  const handleAddMedicine = () => {
    navigate('/pharmacy/add-medicine');
  };

  const handleProcessRequest = async (requestId, action) => {
    try {
      if (action === 'approve') {
        await axios.put(`/api/requests/${requestId}/process`, {
          status: 'APPROVED'
        }, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
      } else {
        await axios.put(`/api/requests/${requestId}/process`, {
          status: 'REJECTED'
        }, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
      }
      
      // Reload data
      loadDashboardData();
    } catch (err) {
      setError('Failed to process request');
    }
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
            Pharmacy Dashboard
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
          {/* Pharmacy Info Card */}
          <Grid item xs={12} md={4}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ width: 64, height: 64, mr: 2 }}>
                  <PharmacyIcon fontSize="large" />
                </Avatar>
                <Box>
                  <Typography variant="h6">{user?.name}</Typography>
                  <Typography variant="body2" color="text.secondary">
                    {user?.email}
                  </Typography>
                </Box>
                <Tooltip title="Edit Profile">
                  <IconButton size="small" onClick={() => navigate('/pharmacy/profile')} sx={{ ml: 'auto' }}>
                    <EditIcon />
                  </IconButton>
                </Tooltip>
              </Box>
              
              <Divider sx={{ my: 2 }} />
              
              <List dense>
                <ListItem>
                  <ListItemIcon>
                    <PharmacyIcon fontSize="small" />
                  </ListItemIcon>
                  <ListItemText 
                    primary="Pharmacy Name" 
                    secondary={user?.name} 
                  />
                </ListItem>
                <ListItem>
                  <ListItemIcon>
                    <InventoryIcon fontSize="small" />
                  </ListItemIcon>
                  <ListItemText 
                    primary="Total Medicines" 
                    secondary={pharmacyStats.totalMedicines} 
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
                    startIcon={<InventoryIcon />}
                    onClick={handleManageInventory}
                    sx={{ height: 80 }}
                  >
                    Manage Inventory
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    startIcon={<NotificationsIcon />}
                    onClick={handleViewRequests}
                    sx={{ height: 80 }}
                  >
                    View Requests
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    startIcon={<AddIcon />}
                    onClick={handleAddMedicine}
                    sx={{ height: 80 }}
                  >
                    Add Medicine
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="outlined"
                    startIcon={<TrendingUpIcon />}
                    onClick={() => navigate('/pharmacy/analytics')}
                    sx={{ height: 80 }}
                  >
                    Analytics
                  </Button>
                </Grid>
              </Grid>
            </Paper>
          </Grid>

          {/* Statistics */}
          <Grid item xs={12}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Typography variant="h6" gutterBottom>
                Business Overview
              </Typography>
              
              <Grid container spacing={3}>
                <Grid item xs={12} sm={6} md={3}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <InventoryIcon color="primary" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="primary">
                        {pharmacyStats.totalMedicines}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Total Medicines
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <WarningIcon color="warning" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="warning.main">
                        {pharmacyStats.lowStockItems}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Low Stock Items
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <NotificationsIcon color="info" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="info.main">
                        {pharmacyStats.pendingRequests}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Pending Requests
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <TrendingUpIcon color="success" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="success.main">
                        ${pharmacyStats.totalRevenue}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Total Revenue
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
              </Grid>
            </Paper>
          </Grid>

          {/* Low Stock Items */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <WarningIcon sx={{ mr: 1, color: 'warning.main' }} />
                <Typography variant="h6">
                  Low Stock Items
                </Typography>
              </Box>
              
              {lowStockItems.length > 0 ? (
                <TableContainer>
                  <Table size="small">
                    <TableHead>
                      <TableRow>
                        <TableCell>Medicine</TableCell>
                        <TableCell>Current Stock</TableCell>
                        <TableCell>Min Required</TableCell>
                        <TableCell>Action</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {lowStockItems.slice(0, 5).map((item) => (
                        <TableRow key={item.id}>
                          <TableCell>{item.medicineName}</TableCell>
                          <TableCell>
                            <Chip 
                              label={item.quantity} 
                              size="small" 
                              color="warning"
                            />
                          </TableCell>
                          <TableCell>{item.minQuantity}</TableCell>
                          <TableCell>
                            <Button
                              size="small"
                              variant="outlined"
                              onClick={() => navigate(`/pharmacy/restock/${item.id}`)}
                            >
                              Restock
                            </Button>
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  All items are well stocked
                </Typography>
              )}
            </Paper>
          </Grid>

          {/* Pending Requests */}
          <Grid item xs={12} md={6}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <NotificationsIcon sx={{ mr: 1, color: 'info.main' }} />
                <Typography variant="h6">
                  Pending Requests
                </Typography>
              </Box>
              
              {pendingRequests.length > 0 ? (
                <List dense>
                  {pendingRequests.slice(0, 5).map((request) => (
                    <ListItem key={request.id} divider>
                      <ListItemIcon>
                        <NotificationsIcon fontSize="small" color="info" />
                      </ListItemIcon>
                      <ListItemText
                        primary={request.medicineName}
                        secondary={`${request.quantity} units - ${request.userName}`}
                      />
                      <Box>
                        <IconButton
                          size="small"
                          color="success"
                          onClick={() => handleProcessRequest(request.id, 'approve')}
                        >
                          <CheckCircleIcon />
                        </IconButton>
                        <IconButton
                          size="small"
                          color="error"
                          onClick={() => handleProcessRequest(request.id, 'reject')}
                        >
                          <CancelIcon />
                        </IconButton>
                      </Box>
                    </ListItem>
                  ))}
                </List>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  No pending requests
                </Typography>
              )}
            </Paper>
          </Grid>

          {/* Recent Transactions */}
          <Grid item xs={12}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Typography variant="h6" gutterBottom>
                Recent Transactions
              </Typography>
              
              {recentTransactions.length > 0 ? (
                <TableContainer>
                  <Table>
                    <TableHead>
                      <TableRow>
                        <TableCell>Date</TableCell>
                        <TableCell>Medicine</TableCell>
                        <TableCell>Quantity</TableCell>
                        <TableCell>User</TableCell>
                        <TableCell>Amount</TableCell>
                        <TableCell>Status</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {recentTransactions.map((transaction) => (
                        <TableRow key={transaction.id}>
                          <TableCell>{new Date(transaction.date).toLocaleDateString()}</TableCell>
                          <TableCell>{transaction.medicineName}</TableCell>
                          <TableCell>{transaction.quantity}</TableCell>
                          <TableCell>{transaction.userName}</TableCell>
                          <TableCell>${transaction.amount}</TableCell>
                          <TableCell>
                            <Chip 
                              label={transaction.status} 
                              size="small" 
                              color={transaction.status === 'COMPLETED' ? 'success' : 'warning'}
                            />
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  No recent transactions
                </Typography>
              )}
            </Paper>
          </Grid>
        </Grid>
      </Box>
    </Container>
  );
};

export default PharmacyDashboard; 
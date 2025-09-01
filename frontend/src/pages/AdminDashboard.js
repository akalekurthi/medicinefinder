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
  TableRow,
  Tabs,
  Tab
} from '@mui/material';
import {
  AdminPanelSettings as AdminIcon,
  People as PeopleIcon,
  LocalPharmacy as PharmacyIcon,
  Medication as MedicineIcon,
  Notifications as NotificationsIcon,
  TrendingUp as TrendingUpIcon,
  Warning as WarningIcon,
  CheckCircle as CheckCircleIcon,
  Block as BlockIcon,
  Visibility as ViewIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  Add as AddIcon,
  Security as SecurityIcon,
  Analytics as AnalyticsIcon
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import axios from 'axios';

const AdminDashboard = () => {
  const { user, logout } = useContext(AuthContext);
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState(0);
  const [systemStats, setSystemStats] = useState({
    totalUsers: 0,
    totalPharmacies: 0,
    totalMedicines: 0,
    totalRequests: 0,
    activeUsers: 0,
    pendingApprovals: 0
  });
  const [recentUsers, setRecentUsers] = useState([]);
  const [recentPharmacies, setRecentPharmacies] = useState([]);
  const [systemAlerts, setSystemAlerts] = useState([]);
  const [pendingApprovals, setPendingApprovals] = useState([]);

  useEffect(() => {
    if (!user || user.role !== 'ADMIN') {
      navigate('/login');
      return;
    }
    
    loadDashboardData();
  }, [user, navigate]);

  const loadDashboardData = async () => {
    try {
      setLoading(true);
      
      // Load system statistics
      const statsResponse = await axios.get('/api/admin/statistics', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setSystemStats(statsResponse.data);

      // Load recent users
      const usersResponse = await axios.get('/api/admin/recent-users', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setRecentUsers(usersResponse.data);

      // Load recent pharmacies
      const pharmaciesResponse = await axios.get('/api/admin/recent-pharmacies', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setRecentPharmacies(pharmaciesResponse.data);

      // Load system alerts
      const alertsResponse = await axios.get('/api/admin/system-alerts', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setSystemAlerts(alertsResponse.data);

      // Load pending approvals
      const approvalsResponse = await axios.get('/api/admin/pending-approvals', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setPendingApprovals(approvalsResponse.data);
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

  const handleTabChange = (event, newValue) => {
    setActiveTab(newValue);
  };

  const handleApproveUser = async (userId) => {
    try {
      await axios.put(`/api/admin/users/${userId}/approve`, {}, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      loadDashboardData();
    } catch (err) {
      setError('Failed to approve user');
    }
  };

  const handleBlockUser = async (userId) => {
    try {
      await axios.put(`/api/admin/users/${userId}/block`, {}, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      loadDashboardData();
    } catch (err) {
      setError('Failed to block user');
    }
  };

  const handleDeleteUser = async (userId) => {
    if (window.confirm('Are you sure you want to delete this user?')) {
      try {
        await axios.delete(`/api/admin/users/${userId}`, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
        loadDashboardData();
      } catch (err) {
        setError('Failed to delete user');
      }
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
            Admin Dashboard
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
          {/* Admin Info Card */}
          <Grid item xs={12} md={4}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Avatar sx={{ width: 64, height: 64, mr: 2 }}>
                  <AdminIcon fontSize="large" />
                </Avatar>
                <Box>
                  <Typography variant="h6">{user?.name}</Typography>
                  <Typography variant="body2" color="text.secondary">
                    System Administrator
                  </Typography>
                </Box>
                <Tooltip title="Edit Profile">
                  <IconButton size="small" onClick={() => navigate('/admin/profile')} sx={{ ml: 'auto' }}>
                    <EditIcon />
                  </IconButton>
                </Tooltip>
              </Box>
              
              <Divider sx={{ my: 2 }} />
              
              <List dense>
                <ListItem>
                  <ListItemIcon>
                    <SecurityIcon fontSize="small" />
                  </ListItemIcon>
                  <ListItemText 
                    primary="Role" 
                    secondary="Administrator" 
                  />
                </ListItem>
                <ListItem>
                  <ListItemIcon>
                    <AnalyticsIcon fontSize="small" />
                  </ListItemIcon>
                  <ListItemText 
                    primary="System Status" 
                    secondary="Healthy" 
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
                    startIcon={<PeopleIcon />}
                    onClick={() => navigate('/admin/users')}
                    sx={{ height: 80 }}
                  >
                    Manage Users
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    startIcon={<PharmacyIcon />}
                    onClick={() => navigate('/admin/pharmacies')}
                    sx={{ height: 80 }}
                  >
                    Manage Pharmacies
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="contained"
                    startIcon={<MedicineIcon />}
                    onClick={() => navigate('/admin/medicines')}
                    sx={{ height: 80 }}
                  >
                    Manage Medicines
                  </Button>
                </Grid>
                <Grid item xs={12} sm={6} md={3}>
                  <Button
                    fullWidth
                    variant="outlined"
                    startIcon={<AnalyticsIcon />}
                    onClick={() => navigate('/admin/analytics')}
                    sx={{ height: 80 }}
                  >
                    System Analytics
                  </Button>
                </Grid>
              </Grid>
            </Paper>
          </Grid>

          {/* System Statistics */}
          <Grid item xs={12}>
            <Paper elevation={3} sx={{ p: 3 }}>
              <Typography variant="h6" gutterBottom>
                System Overview
              </Typography>
              
              <Grid container spacing={3}>
                <Grid item xs={12} sm={6} md={2}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <PeopleIcon color="primary" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="primary">
                        {systemStats.totalUsers}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Total Users
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={2}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <PharmacyIcon color="secondary" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="secondary">
                        {systemStats.totalPharmacies}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Pharmacies
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={2}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <MedicineIcon color="info" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="info.main">
                        {systemStats.totalMedicines}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Medicines
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={2}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <NotificationsIcon color="warning" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="warning.main">
                        {systemStats.totalRequests}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Total Requests
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={2}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <CheckCircleIcon color="success" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="success.main">
                        {systemStats.activeUsers}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Active Users
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
                <Grid item xs={12} sm={6} md={2}>
                  <Card variant="outlined">
                    <CardContent sx={{ textAlign: 'center' }}>
                      <WarningIcon color="error" sx={{ fontSize: 40, mb: 1 }} />
                      <Typography variant="h4" color="error">
                        {systemStats.pendingApprovals}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Pending Approvals
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
              </Grid>
            </Paper>
          </Grid>

          {/* Tabs for different sections */}
          <Grid item xs={12}>
            <Paper elevation={3}>
              <Tabs value={activeTab} onChange={handleTabChange} sx={{ borderBottom: 1, borderColor: 'divider' }}>
                <Tab label="Recent Users" />
                <Tab label="Recent Pharmacies" />
                <Tab label="System Alerts" />
                <Tab label="Pending Approvals" />
              </Tabs>

              {/* Recent Users Tab */}
              {activeTab === 0 && (
                <Box sx={{ p: 3 }}>
                  <Typography variant="h6" gutterBottom>
                    Recently Registered Users
                  </Typography>
                  
                  {recentUsers.length > 0 ? (
                    <TableContainer>
                      <Table>
                        <TableHead>
                          <TableRow>
                            <TableCell>Name</TableCell>
                            <TableCell>Email</TableCell>
                            <TableCell>Role</TableCell>
                            <TableCell>Status</TableCell>
                            <TableCell>Registration Date</TableCell>
                            <TableCell>Actions</TableCell>
                          </TableRow>
                        </TableHead>
                        <TableBody>
                          {recentUsers.map((user) => (
                            <TableRow key={user.id}>
                              <TableCell>{user.name}</TableCell>
                              <TableCell>{user.email}</TableCell>
                              <TableCell>
                                <Chip 
                                  label={user.role} 
                                  size="small" 
                                  color={user.role === 'ADMIN' ? 'error' : user.role === 'PHARMACY' ? 'secondary' : 'primary'}
                                />
                              </TableCell>
                              <TableCell>
                                <Chip 
                                  label={user.status} 
                                  size="small" 
                                  color={user.status === 'ACTIVE' ? 'success' : 'warning'}
                                />
                              </TableCell>
                              <TableCell>{new Date(user.createdAt).toLocaleDateString()}</TableCell>
                              <TableCell>
                                <IconButton size="small" onClick={() => navigate(`/admin/users/${user.id}`)}>
                                  <ViewIcon />
                                </IconButton>
                                <IconButton size="small" onClick={() => handleBlockUser(user.id)}>
                                  <BlockIcon />
                                </IconButton>
                                <IconButton size="small" color="error" onClick={() => handleDeleteUser(user.id)}>
                                  <DeleteIcon />
                                </IconButton>
                              </TableCell>
                            </TableRow>
                          ))}
                        </TableBody>
                      </Table>
                    </TableContainer>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      No recent users
                    </Typography>
                  )}
                </Box>
              )}

              {/* Recent Pharmacies Tab */}
              {activeTab === 1 && (
                <Box sx={{ p: 3 }}>
                  <Typography variant="h6" gutterBottom>
                    Recently Registered Pharmacies
                  </Typography>
                  
                  {recentPharmacies.length > 0 ? (
                    <TableContainer>
                      <Table>
                        <TableHead>
                          <TableRow>
                            <TableCell>Pharmacy Name</TableCell>
                            <TableCell>Owner</TableCell>
                            <TableCell>Location</TableCell>
                            <TableCell>Status</TableCell>
                            <TableCell>Registration Date</TableCell>
                            <TableCell>Actions</TableCell>
                          </TableRow>
                        </TableHead>
                        <TableBody>
                          {recentPharmacies.map((pharmacy) => (
                            <TableRow key={pharmacy.id}>
                              <TableCell>{pharmacy.name}</TableCell>
                              <TableCell>{pharmacy.ownerName}</TableCell>
                              <TableCell>{pharmacy.address}</TableCell>
                              <TableCell>
                                <Chip 
                                  label={pharmacy.status} 
                                  size="small" 
                                  color={pharmacy.status === 'APPROVED' ? 'success' : 'warning'}
                                />
                              </TableCell>
                              <TableCell>{new Date(pharmacy.createdAt).toLocaleDateString()}</TableCell>
                              <TableCell>
                                <IconButton size="small" onClick={() => navigate(`/admin/pharmacies/${pharmacy.id}`)}>
                                  <ViewIcon />
                                </IconButton>
                                <IconButton size="small" onClick={() => handleApproveUser(pharmacy.id)}>
                                  <CheckCircleIcon />
                                </IconButton>
                                <IconButton size="small" color="error" onClick={() => handleBlockUser(pharmacy.id)}>
                                  <BlockIcon />
                                </IconButton>
                              </TableCell>
                            </TableRow>
                          ))}
                        </TableBody>
                      </Table>
                    </TableContainer>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      No recent pharmacies
                    </Typography>
                  )}
                </Box>
              )}

              {/* System Alerts Tab */}
              {activeTab === 2 && (
                <Box sx={{ p: 3 }}>
                  <Typography variant="h6" gutterBottom>
                    System Alerts
                  </Typography>
                  
                  {systemAlerts.length > 0 ? (
                    <List>
                      {systemAlerts.map((alert, index) => (
                        <ListItem key={index} divider>
                          <ListItemIcon>
                            <WarningIcon color={alert.severity === 'HIGH' ? 'error' : 'warning'} />
                          </ListItemIcon>
                          <ListItemText
                            primary={alert.title}
                            secondary={alert.message}
                          />
                          <Chip 
                            label={alert.severity} 
                            size="small" 
                            color={alert.severity === 'HIGH' ? 'error' : 'warning'}
                          />
                        </ListItem>
                      ))}
                    </List>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      No system alerts
                    </Typography>
                  )}
                </Box>
              )}

              {/* Pending Approvals Tab */}
              {activeTab === 3 && (
                <Box sx={{ p: 3 }}>
                  <Typography variant="h6" gutterBottom>
                    Pending Approvals
                  </Typography>
                  
                  {pendingApprovals.length > 0 ? (
                    <List>
                      {pendingApprovals.map((approval) => (
                        <ListItem key={approval.id} divider>
                          <ListItemIcon>
                            <NotificationsIcon color="warning" />
                          </ListItemIcon>
                          <ListItemText
                            primary={approval.title}
                            secondary={approval.description}
                          />
                          <Box>
                            <IconButton
                              size="small"
                              color="success"
                              onClick={() => handleApproveUser(approval.id)}
                            >
                              <CheckCircleIcon />
                            </IconButton>
                            <IconButton
                              size="small"
                              color="error"
                              onClick={() => handleBlockUser(approval.id)}
                            >
                              <BlockIcon />
                            </IconButton>
                          </Box>
                        </ListItem>
                      ))}
                    </List>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      No pending approvals
                    </Typography>
                  )}
                </Box>
              )}
            </Paper>
          </Grid>
        </Grid>
      </Box>
    </Container>
  );
};

export default AdminDashboard; 
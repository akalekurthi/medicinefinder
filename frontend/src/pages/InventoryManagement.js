import React, { useState, useEffect, useContext } from 'react';
import {
  Container,
  Grid,
  Paper,
  Typography,
  Box,
  Button,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  IconButton,
  Chip,
  Alert,
  CircularProgress,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  InputAdornment
} from '@mui/material';
import {
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  Warning as WarningIcon,
  Inventory as InventoryIcon,
  TrendingUp as TrendingUpIcon,
  TrendingDown as TrendingDownIcon
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import axios from 'axios';

const InventoryManagement = () => {
  const { user } = useContext(AuthContext);
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [inventory, setInventory] = useState([]);
  const [medicines, setMedicines] = useState([]);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingStock, setEditingStock] = useState(null);
  const [formData, setFormData] = useState({
    medicineId: '',
    quantity: '',
    price: '',
    expiryDate: ''
  });

  useEffect(() => {
    if (!user || user.role !== 'PHARMACY') {
      navigate('/login');
      return;
    }
    
    loadInventory();
    loadMedicines();
  }, [user, navigate]);

  const loadInventory = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`/api/stocks/pharmacy/${user.id}`, {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setInventory(response.data);
    } catch (err) {
      setError('Failed to load inventory');
      console.error('Inventory load error:', err);
    } finally {
      setLoading(false);
    }
  };

  const loadMedicines = async () => {
    try {
      const response = await axios.get('/api/medicines', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
      });
      setMedicines(response.data);
    } catch (err) {
      console.error('Medicines load error:', err);
    }
  };

  const handleOpenDialog = (stock = null) => {
    if (stock) {
      setEditingStock(stock);
      setFormData({
        medicineId: stock.medicine.id.toString(),
        quantity: stock.quantity.toString(),
        price: stock.price.toString(),
        expiryDate: stock.expiryDate
      });
    } else {
      setEditingStock(null);
      setFormData({
        medicineId: '',
        quantity: '',
        price: '',
        expiryDate: ''
      });
    }
    setOpenDialog(true);
  };

  const handleCloseDialog = () => {
    setOpenDialog(false);
    setEditingStock(null);
    setFormData({
      medicineId: '',
      quantity: '',
      price: '',
      expiryDate: ''
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    try {
      const stockData = {
        pharmacyId: user.id,
        medicineId: parseInt(formData.medicineId),
        quantity: parseInt(formData.quantity),
        price: parseFloat(formData.price),
        expiryDate: formData.expiryDate
      };

      if (editingStock) {
        await axios.put(`/api/stocks/${editingStock.id}`, {
          quantity: parseInt(formData.quantity)
        }, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
      } else {
        await axios.post('/api/stocks', stockData, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
      }

      handleCloseDialog();
      loadInventory();
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to save stock');
    }
  };

  const handleDeleteStock = async (stockId) => {
    if (window.confirm('Are you sure you want to delete this stock item?')) {
      try {
        await axios.delete(`/api/stocks/${stockId}`, {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
        });
        loadInventory();
      } catch (err) {
        setError('Failed to delete stock item');
      }
    }
  };

  const getStockStatus = (quantity, minQuantity = 10) => {
    if (quantity === 0) return { status: 'Out of Stock', color: 'error' };
    if (quantity <= minQuantity) return { status: 'Low Stock', color: 'warning' };
    return { status: 'In Stock', color: 'success' };
  };

  const isExpired = (expiryDate) => {
    return new Date(expiryDate) < new Date();
  };

  const isExpiringSoon = (expiryDate) => {
    const expiry = new Date(expiryDate);
    const now = new Date();
    const thirtyDaysFromNow = new Date(now.getTime() + (30 * 24 * 60 * 60 * 1000));
    return expiry <= thirtyDaysFromNow && expiry > now;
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
            Inventory Management
          </Typography>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => handleOpenDialog()}
          >
            Add Stock
          </Button>
        </Box>

        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* Inventory Statistics */}
        <Grid container spacing={3} sx={{ mb: 4 }}>
          <Grid item xs={12} sm={6} md={3}>
            <Paper elevation={3} sx={{ p: 3, textAlign: 'center' }}>
              <InventoryIcon color="primary" sx={{ fontSize: 40, mb: 1 }} />
              <Typography variant="h4" color="primary">
                {inventory.length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Total Items
              </Typography>
            </Paper>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Paper elevation={3} sx={{ p: 3, textAlign: 'center' }}>
              <TrendingUpIcon color="success" sx={{ fontSize: 40, mb: 1 }} />
              <Typography variant="h4" color="success.main">
                {inventory.filter(item => item.quantity > 10).length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Well Stocked
              </Typography>
            </Paper>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Paper elevation={3} sx={{ p: 3, textAlign: 'center' }}>
              <WarningIcon color="warning" sx={{ fontSize: 40, mb: 1 }} />
              <Typography variant="h4" color="warning.main">
                {inventory.filter(item => item.quantity <= 10 && item.quantity > 0).length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Low Stock
              </Typography>
            </Paper>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Paper elevation={3} sx={{ p: 3, textAlign: 'center' }}>
              <TrendingDownIcon color="error" sx={{ fontSize: 40, mb: 1 }} />
              <Typography variant="h4" color="error">
                {inventory.filter(item => item.quantity === 0).length}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Out of Stock
              </Typography>
            </Paper>
          </Grid>
        </Grid>

        {/* Inventory Table */}
        <Paper elevation={3}>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Medicine</TableCell>
                  <TableCell>Quantity</TableCell>
                  <TableCell>Price</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Expiry Date</TableCell>
                  <TableCell>Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {inventory.map((stock) => {
                  const stockStatus = getStockStatus(stock.quantity);
                  const expired = isExpired(stock.expiryDate);
                  const expiringSoon = isExpiringSoon(stock.expiryDate);
                  
                  return (
                    <TableRow key={stock.id}>
                      <TableCell>
                        <Box>
                          <Typography variant="subtitle2">
                            {stock.medicine.name}
                          </Typography>
                          <Typography variant="body2" color="text.secondary">
                            {stock.medicine.manufacturer}
                          </Typography>
                        </Box>
                      </TableCell>
                      <TableCell>
                        <Typography variant="body1">
                          {stock.quantity}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        <Typography variant="body1">
                          ${stock.price}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        <Chip 
                          label={stockStatus.status} 
                          color={stockStatus.color}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        <Box>
                          <Typography variant="body2">
                            {new Date(stock.expiryDate).toLocaleDateString()}
                          </Typography>
                          {(expired || expiringSoon) && (
                            <Chip 
                              label={expired ? 'Expired' : 'Expiring Soon'} 
                              color={expired ? 'error' : 'warning'}
                              size="small"
                              sx={{ mt: 0.5 }}
                            />
                          )}
                        </Box>
                      </TableCell>
                      <TableCell>
                        <IconButton
                          size="small"
                          onClick={() => handleOpenDialog(stock)}
                        >
                          <EditIcon />
                        </IconButton>
                        <IconButton
                          size="small"
                          color="error"
                          onClick={() => handleDeleteStock(stock.id)}
                        >
                          <DeleteIcon />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          </TableContainer>
        </Paper>

        {/* Add/Edit Stock Dialog */}
        <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
          <DialogTitle>
            {editingStock ? 'Edit Stock' : 'Add New Stock'}
          </DialogTitle>
          <DialogContent>
            <Box component="form" onSubmit={handleSubmit} sx={{ mt: 2 }}>
              <Grid container spacing={2}>
                <Grid item xs={12}>
                  <FormControl fullWidth>
                    <InputLabel>Medicine</InputLabel>
                    <Select
                      value={formData.medicineId}
                      onChange={(e) => setFormData({...formData, medicineId: e.target.value})}
                      disabled={!!editingStock}
                      required
                    >
                      {medicines.map((medicine) => (
                        <MenuItem key={medicine.id} value={medicine.id}>
                          {medicine.name} - {medicine.manufacturer}
                        </MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>
                
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Quantity"
                    type="number"
                    value={formData.quantity}
                    onChange={(e) => setFormData({...formData, quantity: e.target.value})}
                    required
                    InputProps={{
                      inputProps: { min: 0 }
                    }}
                  />
                </Grid>
                
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Price"
                    type="number"
                    value={formData.price}
                    onChange={(e) => setFormData({...formData, price: e.target.value})}
                    required
                    disabled={!!editingStock}
                    InputProps={{
                      startAdornment: <InputAdornment position="start">$</InputAdornment>,
                      inputProps: { min: 0, step: 0.01 }
                    }}
                  />
                </Grid>
                
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Expiry Date"
                    type="date"
                    value={formData.expiryDate}
                    onChange={(e) => setFormData({...formData, expiryDate: e.target.value})}
                    required
                    disabled={!!editingStock}
                    InputLabelProps={{
                      shrink: true,
                    }}
                  />
                </Grid>
              </Grid>
            </Box>
          </DialogContent>
          <DialogActions>
            <Button onClick={handleCloseDialog}>Cancel</Button>
            <Button onClick={handleSubmit} variant="contained">
              {editingStock ? 'Update' : 'Add'}
            </Button>
          </DialogActions>
        </Dialog>
      </Box>
    </Container>
  );
};

export default InventoryManagement; 
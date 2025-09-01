import React, { useState } from 'react';
import {
  AppBar,
  Toolbar,
  Typography,
  Button,
  IconButton,
  Menu,
  MenuItem,
  Box,
  Avatar,
  Chip,
  useTheme,
  useMediaQuery
} from '@mui/material';
import {
  Menu as MenuIcon,
  Search as SearchIcon,
  LocationOn as LocationIcon,
  Emergency as EmergencyIcon,
  Dashboard as DashboardIcon,
  Person as PersonIcon,
  Logout as LogoutIcon
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Navbar = () => {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));
  const navigate = useNavigate();
  const { user, isAuthenticated, isPharmacy, isAdmin, logout } = useAuth();
  
  const [mobileMenuAnchor, setMobileMenuAnchor] = useState(null);
  const [userMenuAnchor, setUserMenuAnchor] = useState(null);

  const handleMobileMenuOpen = (event) => {
    setMobileMenuAnchor(event.currentTarget);
  };

  const handleMobileMenuClose = () => {
    setMobileMenuAnchor(null);
  };

  const handleUserMenuOpen = (event) => {
    setUserMenuAnchor(event.currentTarget);
  };

  const handleUserMenuClose = () => {
    setUserMenuAnchor(null);
  };

  const handleLogout = () => {
    logout();
    handleUserMenuClose();
    navigate('/');
  };

  const handleNavigation = (path) => {
    navigate(path);
    handleMobileMenuClose();
  };

  const getRoleColor = () => {
    if (isAdmin()) return 'error';
    if (isPharmacy()) return 'warning';
    return 'success';
  };

  const getRoleText = () => {
    if (isAdmin()) return 'Admin';
    if (isPharmacy()) return 'Pharmacy';
    return 'User';
  };

  const renderDesktopMenu = () => (
    <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
      <Button
        color="inherit"
        startIcon={<SearchIcon />}
        onClick={() => navigate('/search')}
      >
        Search Medicines
      </Button>
      <Button
        color="inherit"
        startIcon={<LocationIcon />}
        onClick={() => navigate('/pharmacy-finder')}
      >
        Find Pharmacies
      </Button>
      <Button
        color="inherit"
        startIcon={<EmergencyIcon />}
        onClick={() => navigate('/sos')}
        sx={{ color: 'error.light' }}
      >
        SOS
      </Button>
      {isAuthenticated() && (
        <Button
          color="inherit"
          startIcon={<DashboardIcon />}
          onClick={() => navigate(isPharmacy() ? '/pharmacy-dashboard' : '/user-dashboard')}
        >
          Dashboard
        </Button>
      )}
    </Box>
  );

  const renderMobileMenu = () => (
    <>
      <IconButton
        color="inherit"
        onClick={handleMobileMenuOpen}
        sx={{ display: { md: 'none' } }}
      >
        <MenuIcon />
      </IconButton>
      <Menu
        anchorEl={mobileMenuAnchor}
        open={Boolean(mobileMenuAnchor)}
        onClose={handleMobileMenuClose}
        sx={{ display: { md: 'none' } }}
      >
        <MenuItem onClick={() => handleNavigation('/search')}>
          <SearchIcon sx={{ mr: 1 }} />
          Search Medicines
        </MenuItem>
        <MenuItem onClick={() => handleNavigation('/pharmacy-finder')}>
          <LocationIcon sx={{ mr: 1 }} />
          Find Pharmacies
        </MenuItem>
        <MenuItem onClick={() => handleNavigation('/sos')}>
          <EmergencyIcon sx={{ mr: 1 }} />
          SOS
        </MenuItem>
        {isAuthenticated() && (
          <MenuItem onClick={() => handleNavigation(isPharmacy() ? '/pharmacy-dashboard' : '/user-dashboard')}>
            <DashboardIcon sx={{ mr: 1 }} />
            Dashboard
          </MenuItem>
        )}
      </Menu>
    </>
  );

  const renderAuthButtons = () => {
    if (isAuthenticated()) {
      return (
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <Chip
            label={getRoleText()}
            color={getRoleColor()}
            size="small"
            variant="outlined"
          />
          <IconButton
            onClick={handleUserMenuOpen}
            sx={{ color: 'inherit' }}
          >
            <Avatar sx={{ width: 32, height: 32, bgcolor: 'primary.main' }}>
              <PersonIcon />
            </Avatar>
          </IconButton>
          <Menu
            anchorEl={userMenuAnchor}
            open={Boolean(userMenuAnchor)}
            onClose={handleUserMenuClose}
          >
            <MenuItem disabled>
              <Typography variant="body2">
                {user?.name}
              </Typography>
            </MenuItem>
            <MenuItem onClick={() => handleNavigation('/user-dashboard')}>
              <DashboardIcon sx={{ mr: 1 }} />
              Dashboard
            </MenuItem>
            <MenuItem onClick={handleLogout}>
              <LogoutIcon sx={{ mr: 1 }} />
              Logout
            </MenuItem>
          </Menu>
        </Box>
      );
    }

    return (
      <Box sx={{ display: 'flex', gap: 1 }}>
        <Button
          color="inherit"
          onClick={() => navigate('/login')}
        >
          Login
        </Button>
        <Button
          variant="contained"
          color="secondary"
          onClick={() => navigate('/register')}
        >
          Register
        </Button>
      </Box>
    );
  };

  return (
    <AppBar position="static" elevation={1}>
      <Toolbar>
        <Typography
          variant="h6"
          component="div"
          sx={{ flexGrow: 1, cursor: 'pointer' }}
          onClick={() => navigate('/')}
        >
          🏥 Medicine Finder
        </Typography>

        {!isMobile && renderDesktopMenu()}
        {renderMobileMenu()}
        {renderAuthButtons()}
      </Toolbar>
    </AppBar>
  );
};

export default Navbar; 
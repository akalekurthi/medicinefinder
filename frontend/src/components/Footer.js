import React from 'react';
import {
  Box,
  Container,
  Typography,
  Grid,
  Link,
  Divider
} from '@mui/material';

const Footer = () => {
  return (
    <Box
      component="footer"
      sx={{
        bgcolor: 'primary.main',
        color: 'white',
        py: 3,
        mt: 'auto'
      }}
    >
      <Container maxWidth="lg">
        <Grid container spacing={3}>
          <Grid item xs={12} md={4}>
            <Typography variant="h6" gutterBottom>
              🏥 Medicine Finder
            </Typography>
            <Typography variant="body2" sx={{ opacity: 0.8 }}>
              Connecting patients with the nearest pharmacies for quick and efficient medicine availability.
              Powered by advanced algorithms and data structures.
            </Typography>
          </Grid>
          
          <Grid item xs={12} md={4}>
            <Typography variant="h6" gutterBottom>
              Quick Links
            </Typography>
            <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
              <Link href="/search" color="inherit" sx={{ textDecoration: 'none' }}>
                Search Medicines
              </Link>
              <Link href="/pharmacy-finder" color="inherit" sx={{ textDecoration: 'none' }}>
                Find Pharmacies
              </Link>
              <Link href="/sos" color="inherit" sx={{ textDecoration: 'none' }}>
                Emergency SOS
              </Link>
            </Box>
          </Grid>
          
          <Grid item xs={12} md={4}>
            <Typography variant="h6" gutterBottom>
              Data Structures Used
            </Typography>
            <Typography variant="body2" sx={{ opacity: 0.8 }}>
              • Trie (Prefix Tree) - Auto-complete search<br/>
              • HashMap - Fast stock lookup<br/>
              • Graph - Nearest pharmacy finding<br/>
              • Priority Queue - Pharmacy ranking<br/>
              • Queue - SOS notifications
            </Typography>
          </Grid>
        </Grid>
        
        <Divider sx={{ my: 2, borderColor: 'rgba(255,255,255,0.2)' }} />
        
        <Box sx={{ textAlign: 'center' }}>
          <Typography variant="body2" sx={{ opacity: 0.8 }}>
            © 2024 Medicine Finder. Built with Spring Boot, React, and advanced DSA concepts.
          </Typography>
        </Box>
      </Container>
    </Box>
  );
};

export default Footer; 
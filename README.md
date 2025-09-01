# Medicine Availability & Nearest Pharmacy Finder

A comprehensive web-based system that helps patients find the nearest pharmacy with required medicines in stock. The system integrates advanced Data Structures and Algorithms (DSA) concepts for optimized performance and provides role-based access for users, pharmacies, and administrators.

## 🚀 Features

### Core Functionality
- **Medicine Search with Auto-complete**: Fast search using Trie data structure
- **Nearest Pharmacy Finder**: Location-based search using Graph algorithms
- **Pharmacy Stock Management**: Real-time inventory tracking
- **Emergency SOS System**: Priority-based emergency notifications
- **Role-based Access Control**: User, Pharmacy, and Admin roles

### DSA Integration
- **Trie (Prefix Tree)**: Auto-complete medicine search
- **Graph (Dijkstra's Algorithm)**: Shortest path calculation for nearest pharmacies
- **Priority Queue (Min-Heap)**: Ranking pharmacies by distance and availability
- **HashMap**: Fast stock lookup per pharmacy
- **Queue (BFS)**: Emergency SOS notification broadcasting

### User Roles & Features

#### 👤 Users (Patients)
- User registration and authentication
- Medicine search with auto-complete
- Find nearest pharmacies with medicine availability
- Emergency SOS requests
- View search history and nearby pharmacies
- Profile management

#### 🏥 Pharmacies
- Pharmacy registration and authentication
- Inventory management (add, update, delete stock)
- View and process user requests
- Monitor low stock and expired items
- Business analytics and statistics
- Emergency SOS response

#### 👨‍💼 Administrators
- System-wide user and pharmacy management
- Medicine catalog management
- System analytics and monitoring
- Emergency request oversight
- DSA performance monitoring

## 🛠️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.x
- **Security**: Spring Security with JWT
- **Database**: MySQL/PostgreSQL
- **ORM**: Spring Data JPA
- **Build Tool**: Maven
- **Language**: Java 17+

### Frontend
- **Framework**: React 18
- **UI Library**: Material-UI (MUI)
- **State Management**: React Context API
- **HTTP Client**: Axios
- **Routing**: React Router
- **Maps**: Google Maps API (for location services)

### Database
- **Primary**: MySQL 8.0+ / PostgreSQL 13+
- **Connection Pool**: HikariCP
- **Migration**: Flyway (optional)

## 📁 Project Structure

```
medicine-finder/
├── backend/
│   ├── src/main/java/com/medicinefinder/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── MedicineController.java
│   │   │   ├── PharmacyFinderController.java
│   │   │   ├── SOSController.java
│   │   │   ├── StockController.java
│   │   │   └── RequestController.java
│   │   ├── dto/
│   │   │   ├── UserRegistrationDto.java
│   │   │   ├── UserLoginDto.java
│   │   │   ├── StockDto.java
│   │   │   ├── RequestDto.java
│   │   │   └── ...
│   │   ├── exception/
│   │   │   ├── ResourceNotFoundException.java
│   │   │   ├── UserAlreadyExistsException.java
│   │   │   └── InvalidCredentialsException.java
│   │   ├── model/
│   │   │   ├── User.java
│   │   │   ├── Medicine.java
│   │   │   ├── Stock.java
│   │   │   ├── Request.java
│   │   │   └── Notification.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── MedicineRepository.java
│   │   │   ├── StockRepository.java
│   │   │   └── RequestRepository.java
│   │   ├── service/
│   │   │   ├── UserService.java
│   │   │   ├── MedicineService.java
│   │   │   ├── StockService.java
│   │   │   ├── PharmacyFinderService.java
│   │   │   ├── SOSService.java
│   │   │   ├── RequestService.java
│   │   │   └── JwtService.java
│   │   └── dsa/
│   │       ├── Trie.java
│   │       ├── PharmacyGraph.java
│   │       ├── PharmacyPriorityQueue.java
│   │       ├── SOSNotificationQueue.java
│   │       └── StockHashMap.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── Navbar.js
│   │   │   └── Footer.js
│   │   ├── context/
│   │   │   └── AuthContext.js
│   │   ├── pages/
│   │   │   ├── Home.js
│   │   │   ├── Login.js
│   │   │   ├── Register.js
│   │   │   ├── UserDashboard.js
│   │   │   ├── PharmacyDashboard.js
│   │   │   ├── AdminDashboard.js
│   │   │   ├── MedicineSearch.js
│   │   │   ├── PharmacyFinder.js
│   │   │   ├── SOS.js
│   │   │   └── InventoryManagement.js
│   │   └── App.js
│   ├── public/
│   └── package.json
└── README.md
```

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- MySQL 8.0+ or PostgreSQL 13+
- Maven 3.6+

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd medicine-finder
   ```

2. **Configure database**
   ```bash
   # Create database
   CREATE DATABASE medicine_finder;
   
   # Update application.properties with your database credentials
   ```

3. **Run the backend**
   ```bash
   cd backend
   mvn spring-boot:run
   ```

### Frontend Setup

1. **Install dependencies**
   ```bash
   cd frontend
   npm install
   ```

2. **Configure environment**
   ```bash
   # Create .env file
   REACT_APP_API_URL=http://localhost:8080/api
   REACT_APP_GOOGLE_MAPS_API_KEY=your_google_maps_api_key
   ```

3. **Run the frontend**
   ```bash
   npm start
   ```

## 🔧 Configuration

### Backend Configuration (`application.properties`)

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/medicine_finder
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# JWT Configuration
jwt.secret=your_jwt_secret_key_here
jwt.expiration=86400000

# Server Configuration
server.port=8080
server.servlet.context-path=/api

# CORS Configuration
spring.web.cors.allowed-origins=http://localhost:3000
```

### Frontend Configuration

Create a `.env` file in the frontend directory:

```env
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_GOOGLE_MAPS_API_KEY=your_google_maps_api_key
```

## 📊 DSA Implementation Details

### 1. Trie (Prefix Tree) - Medicine Search
```java
// Used in MedicineService for auto-complete
public List<String> getAutoCompleteSuggestions(String prefix) {
    return trie.searchPrefix(prefix);
}
```

### 2. Graph (Dijkstra's Algorithm) - Nearest Pharmacy
```java
// Used in PharmacyFinderService for distance calculation
public List<PharmacySearchResult> findNearestPharmaciesWithMedicine(
    Long medicineId, double userLat, double userLon, int maxResults) {
    // Graph-based shortest path calculation
}
```

### 3. Priority Queue (Min-Heap) - Pharmacy Ranking
```java
// Used for ranking pharmacies by distance and availability
public void addPharmacy(PharmacyNode pharmacy) {
    priorityQueue.offer(pharmacy);
}
```

### 4. HashMap - Stock Lookup
```java
// Fast O(1) stock lookup per pharmacy
public Integer getStockQuantity(Long pharmacyId, Long medicineId) {
    String key = pharmacyId + ":" + medicineId;
    return stockHashMap.get(key);
}
```

### 5. Queue (BFS) - Emergency Notifications
```java
// Used for broadcasting SOS requests
public void broadcastSOSRequest(SOSRequest request) {
    sosQueue.offer(request);
}
```

## 🔐 Security Features

- **JWT Authentication**: Stateless authentication with token-based security
- **Role-based Authorization**: Different access levels for Users, Pharmacies, and Admins
- **Password Encryption**: BCrypt password hashing
- **CORS Configuration**: Secure cross-origin resource sharing
- **Input Validation**: Comprehensive request validation using Bean Validation

## 📱 API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/register/pharmacy` - Pharmacy registration
- `POST /api/auth/login` - User login
- `GET /api/auth/profile` - Get user profile

### Medicine Management
- `GET /api/medicines` - Get all medicines
- `GET /api/medicines/search` - Search medicines
- `GET /api/medicines/autocomplete` - Auto-complete suggestions
- `POST /api/medicines` - Add medicine (Admin only)

### Pharmacy Finder
- `GET /api/pharmacy-finder/nearest` - Find nearest pharmacies
- `GET /api/pharmacy-finder/search` - Search by medicine name
- `GET /api/pharmacy-finder/nearby` - Get nearby pharmacies

### Stock Management
- `GET /api/stocks/pharmacy/{id}` - Get pharmacy stock
- `POST /api/stocks` - Add stock (Pharmacy only)
- `PUT /api/stocks/{id}` - Update stock quantity
- `DELETE /api/stocks/{id}` - Remove stock

### Emergency SOS
- `POST /api/sos/request` - Create SOS request
- `GET /api/sos/urgent` - Get urgent requests
- `PUT /api/sos/request/{id}/process` - Process SOS request

## 🧪 Testing

### Backend Testing
```bash
cd backend
mvn test
```

### Frontend Testing
```bash
cd frontend
npm test
```

## 📈 Performance Optimizations

1. **DSA Integration**: All major operations use optimized data structures
2. **Caching**: In-memory caching for frequently accessed data
3. **Database Indexing**: Optimized database queries with proper indexing
4. **Lazy Loading**: Efficient data loading strategies
5. **Connection Pooling**: Database connection optimization

## 🚨 Emergency Features

- **SOS System**: Priority-based emergency medicine requests
- **Real-time Notifications**: Instant alerts for urgent requests
- **Geolocation Services**: Accurate location-based pharmacy finding
- **24/7 Availability**: System designed for emergency situations

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Team

- **Backend Development**: Spring Boot, Java, DSA Implementation
- **Frontend Development**: React, Material-UI, User Experience
- **Database Design**: MySQL/PostgreSQL, JPA
- **Security**: JWT, Spring Security
- **DevOps**: Maven, Node.js, Git

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

---

**Note**: This is a comprehensive healthcare application. Ensure compliance with local healthcare regulations and data protection laws before deployment in production environments. 
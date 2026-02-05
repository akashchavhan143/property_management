# Property Management System - Production Ready

A complete, enterprise-grade Real Estate Property Management application with secure authentication, property listing, lead management, and cloud storage integration.

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Deployment](#deployment)
- [Security](#security)

## ✨ Features

### Core Features
✅ **User Management & Authentication**
- JWT token-based authentication with refresh tokens
- Role-based access control (ADMIN, AGENT, BUYER, SELLER)
- Secure password hashing with BCrypt
- Email/password validation

✅ **Property Management**
- Complete CRUD operations for properties
- Multi-file image upload (local & AWS S3)
- Video upload support
- Property filtering & advanced search
- Google Maps integration ready

✅ **Lead Management**
- Inquiry submission from property listings
- Lead dashboard with status tracking
- Contact agent functionality
- Lead metrics & analytics

✅ **File Storage**
- Local file storage for development
- AWS S3 integration for production
- Automatic file cleanup & management
- Secure file serving

✅ **Security**
- JWT with access & refresh tokens
- Method-level authorization
- CORS configuration
- Input validation & sanitization
- Global exception handling

✅ **Frontend**
- Responsive mobile-first design
- Ant Design component library
- React Context for state management
- Axios interceptors for token management
- Protected routes with auth guard

## 🛠 Tech Stack

### Backend
- **Framework**: Spring Boot 3.2.1
- **Security**: Spring Security + JWT (JJWT)
- **Database**: MySQL 8
- **ORM**: Spring Data JPA / Hibernate
- **Cloud**: AWS S3
- **Build**: Maven

### Frontend
- **Framework**: React 18.2
- **Router**: React Router v6
- **UI Library**: Ant Design 5
- **HTTP Client**: Axios
- **Build Tool**: Vite
- **Styling**: SCSS

## 📁 Project Structure

```
proertyManagement/
├── backend/
│   ├── src/main/java/com/propertymanagement/
│   │   ├── config/              # Spring Security, S3, Database configs
│   │   ├── controller/          # REST API endpoints
│   │   ├── entity/              # JPA entities
│   │   ├── repository/          # Database repositories
│   │   ├── service/             # Business logic interfaces
│   │   ├── serviceImpl/          # Service implementations
│   │   ├── dto/                 # Request/Response DTOs
│   │   │   ├── request/         # Request payloads
│   │   │   └── response/        # Response payloads
│   │   ├── exception/           # Custom exceptions & handlers
│   │   ├── security/            # JWT & auth filters
│   │   └── utils/               # Utility classes
│   ├── src/main/resources/
│   │   ├── application.properties      # Dev config
│   │   └── application-prod.properties # Prod config
│   └── pom.xml
│
└── frontend/
    ├── src/
    │   ├── api/                 # Axios instance & services
    │   ├── components/          # Reusable components
    │   ├── pages/               # Page components
    │   ├── context/             # React Context (Auth)
    │   ├── routes/              # Route protection
    │   ├── styles/              # SCSS files
    │   ├── utils/               # Helper functions
    │   ├── App.jsx              # Main app component
    │   └── main.jsx             # Entry point
    ├── index.html
    ├── package.json
    ├── vite.config.js           # Vite config (dev)
    └── vite.config.prod.js      # Vite config (prod)
```

## 🚀 Setup & Installation

### Prerequisites
- Java 17+
- Node.js 16+
- MySQL 8+
- Git

### Backend Setup

1. **Clone & Navigate**
```bash
cd backend
```

2. **Configure Database**
```properties
# application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/property_management
spring.datasource.username=root
spring.datasource.password=your_password
```

3. **Build & Run**
```bash
mvn clean install
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`

### Frontend Setup

1. **Navigate & Install**
```bash
cd frontend
npm install
```

2. **Run Development Server**
```bash
npm run dev
```

Frontend runs on `http://localhost:3000`

3. **Build for Production**
```bash
npm run build
```

## ⚙️ Configuration

### Environment Variables

**Backend (.env / application.properties)**
```properties
# JWT
JWT_SECRET=your-very-secure-secret-key-min-32-chars
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000

# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=property_management
DB_USERNAME=root
DB_PASSWORD=

# AWS S3 (Production)
AWS_S3_BUCKET=property-management-bucket
AWS_REGION=us-east-1
AWS_ACCESS_KEY=your-access-key
AWS_SECRET_KEY=your-secret-key

# Environment
APP_ENV=dev  # or 'prod'
```

**Frontend (.env.local)**
```javascript
REACT_APP_API_URL=http://localhost:8080/api/v1
```

### Database Setup
```sql
CREATE DATABASE property_management;
USE property_management;

-- Tables are created automatically by Hibernate
-- If needed, run schema creation manually
```

## 📚 API Documentation

### Authentication Endpoints

**POST** `/auth/signup`
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "role": "BUYER"
}
```

**POST** `/auth/login`
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123"
}
```

**GET** `/auth/me` (Protected)
- Returns current authenticated user

### Property Endpoints

**GET** `/properties`
- Parameters: `page`, `size`, `sort`
- Returns paginated properties

**GET** `/properties/search`
- Parameters: `city`, `propertyType`, `minPrice`, `maxPrice`, `bhk`
- Advanced search functionality

**POST** `/properties` (Protected - ADMIN/AGENT)
```json
{
  "title": "Luxury Apartment",
  "description": "Beautiful 2BHK apartment",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "country": "USA",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "price": 500000,
  "propertyType": "APARTMENT",
  "bhk": 2,
  "areaInSqFt": 1200,
  "bathrooms": 2,
  "parking": true,
  "furnished": true,
  "amenities": "Pool, Gym, Parking"
}
```

### Inquiry Endpoints

**POST** `/inquiries/submit/{propertyId}`
```json
{
  "name": "John Buyer",
  "email": "buyer@example.com",
  "phone": "+1234567890",
  "message": "Interested in this property"
}
```

**GET** `/inquiries/agent/leads` (Protected - AGENT)
- Returns paginated inquiries for agent's properties

**PUT** `/inquiries/{id}/status` (Protected - AGENT)
- Parameters: `status` (NEW, IN_PROGRESS, CLOSED, CONVERTED)

## 🔒 Security

### Authentication Flow

```
User Login
    ↓
JWT Token Generated (15 min expiry)
    ↓
Stored in localStorage
    ↓
Attached to every request header
    ↓
Interceptor checks expiry
    ↓
Auto-refresh using refresh token
    ↓
404 Error → Redirect to login
```

### Best Practices Implemented

✅ **Password Security**
- BCrypt hashing with salt rounds
- Minimum 8 character requirement
- No password logging

✅ **Token Management**
- Access token: 24 hours
- Refresh token: 7 days
- Automatic renewal with interceptors

✅ **API Security**
- CORS whitelist configuration
- Method-level @PreAuthorize
- Input validation with Jakarta annotations
- SQL injection prevention with JPA

✅ **File Upload**
- File type validation
- File size limits (10MB images, 500MB videos)
- Unique filename generation
- Separate storage paths

✅ **Error Handling**
- No stack trace exposure
- Generic error messages
- Detailed logs for debugging

## 📦 File Storage

### Development (Local)
```
/uploads/
├── properties/
│   ├── thumbnails/
│   ├── images/
│   └── videos/
```

### Production (AWS S3)
```
s3://bucket-name/
├── properties/
│   ├── thumbnails/
│   ├── images/
│   └── videos/
```

### Automatic Switching
```java
@Qualifier("localFileStorageServiceImpl")  // Dev
@Qualifier("s3FileStorageServiceImpl")     // Prod
```

## 🚢 Deployment

### Backend Deployment (AWS)

1. **Create RDS MySQL Instance**
2. **Create S3 Bucket**
3. **Deploy to EC2 / Elastic Beanstalk**
```bash
mvn clean package
java -jar target/property-management-backend-1.0.0.jar
```

### Frontend Deployment

**Netlify/Vercel**
```bash
npm run build
# Deploy 'dist' folder
```

**AWS S3 + CloudFront**
```bash
npm run build
aws s3 sync dist/ s3://bucket-name/
```

## 📋 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20),
  profile_image_url TEXT,
  role ENUM('ADMIN', 'AGENT', 'BUYER', 'SELLER'),
  active BOOLEAN DEFAULT true,
  email_verified BOOLEAN DEFAULT false,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Properties Table
```sql
CREATE TABLE properties (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  description TEXT,
  address VARCHAR(500) NOT NULL,
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  zip_code VARCHAR(20) NOT NULL,
  country VARCHAR(100) NOT NULL,
  latitude DECIMAL(10, 8),
  longitude DECIMAL(11, 8),
  price DECIMAL(15, 2),
  property_type ENUM(...),
  bhk INT,
  area_in_sq_ft DECIMAL(10, 2),
  bathrooms INT,
  parking BOOLEAN DEFAULT false,
  furnished BOOLEAN DEFAULT false,
  amenities TEXT,
  agent_id BIGINT NOT NULL,
  available BOOLEAN DEFAULT true,
  thumbnail_url TEXT,
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (agent_id) REFERENCES users(id)
);
```

## 🐛 Troubleshooting

**CORS Error**
- Add domain to SecurityConfig corsConfigurationSource()

**JWT Token Expired**
- Ensure refresh token is present
- Check localStorage for token persistence

**File Upload Fails**
- Verify file size limits
- Check file type validation
- Ensure write permissions to upload directory

**Database Connection**
- Verify MySQL is running
- Check connection string
- Confirm credentials

## 📝 License

Proprietary - All Rights Reserved

## 👥 Support

For issues & questions: support@propertymanagement.com

---

**Built with ❤️ using Spring Boot & React**

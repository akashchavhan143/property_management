# 🚀 Quick Start Guide

Get the Property Management System running in **5 minutes**.

## Prerequisites

- Java 17+ (`java -version`)
- Node.js 16+ (`node --version`)
- MySQL 8+ (`mysql --version`)
- Git

## ⚡ 1-Minute Setup

### Backend

```bash
# Navigate to backend
cd backend

# Configure database
# Edit src/main/resources/application.properties
# Update: spring.datasource.url, username, password

# Build and run
mvn clean install
mvn spring-boot:run
```

✅ Backend running at `http://localhost:8080`

### Frontend

```bash
# Navigate to frontend
cd frontend

# Install dependencies
npm install

# Start dev server
npm run dev
```

✅ Frontend running at `http://localhost:3000`

---

## 📝 Database Setup

### Option 1: Manual MySQL

```bash
# Create database
mysql -u root -p

mysql> CREATE DATABASE property_management;
mysql> EXIT;
```

### Option 2: Docker

```bash
docker run -d \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=property_management \
  -p 3306:3306 \
  mysql:8
```

---

## 🔑 Default Credentials

Create test accounts:

**Admin Account**
```
Email: admin@propertymanagement.com
Password: AdminPassword123
Role: ADMIN
```

**Agent Account**
```
Email: agent@propertymanagement.com
Password: AgentPassword123
Role: AGENT
```

**Buyer Account**
```
Email: buyer@propertymanagement.com
Password: BuyerPassword123
Role: BUYER
```

---

## ✅ Verify Installation

### Check Backend
```bash
curl http://localhost:8080/api/v1/properties
# Should return JSON properties list
```

### Check Frontend
```bash
Open http://localhost:3000
# Should see login/homepage
```

### Test Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "buyer@propertymanagement.com",
    "password": "BuyerPassword123"
  }'
# Should return access token
```

---

## 📁 Project Structure Overview

```
proertyManagement/
├── backend/              # Spring Boot API
│   ├── src/
│   ├── pom.xml
│   └── README.md
│
├── frontend/             # React App
│   ├── src/
│   ├── package.json
│   └── vite.config.js
│
├── README.md             # Full documentation
├── API_REFERENCE.md      # API endpoints guide
├── BACKEND_CONFIG.md     # Configuration options
├── DEPLOYMENT.md         # Production deployment
└── QUICK_START.md        # This file
```

---

## 🎯 Common Tasks

### Create a Property (as Agent)

```bash
# 1. Login as agent
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "agent@propertymanagement.com",
    "password": "AgentPassword123"
  }' | jq -r '.accessToken')

# 2. Create property
curl -X POST http://localhost:8080/api/v1/properties \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: multipart/form-data" \
  -F "title=Luxury Apartment" \
  -F "price=500000" \
  -F "propertyType=APARTMENT" \
  -F "bhk=2" \
  -F "areaInSqFt=1200" \
  -F "bathrooms=2" \
  -F "city=New York" \
  -F "state=NY" \
  -F "zipCode=10001" \
  -F "country=USA" \
  -F "address=123 Main St" \
  -F "latitude=40.7128" \
  -F "longitude=-74.0060"
```

### Search Properties

```bash
curl "http://localhost:8080/api/v1/properties/search?city=New York&bhk=2&minPrice=300000&maxPrice=800000"
```

### Submit Inquiry

```bash
curl -X POST http://localhost:8080/api/v1/inquiries/submit/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Buyer",
    "email": "john@example.com",
    "phone": "+1234567890",
    "message": "Interested in this property"
  }'
```

---

## 🐛 Troubleshooting

### Port Already in Use
```bash
# Kill process on port 8080 (Backend)
lsof -ti:8080 | xargs kill -9

# Kill process on port 3000 (Frontend)
lsof -ti:3000 | xargs kill -9
```

### Database Connection Error
```bash
# Check MySQL is running
mysql -u root -p -e "SELECT 1"

# Verify connection string in application.properties
# spring.datasource.url=jdbc:mysql://localhost:3306/property_management
```

### Node_modules Issues
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### Maven Build Fails
```bash
cd backend
mvn clean
mvn install -DskipTests
```

---

## 🚀 Next Steps

1. **Explore API**
   - Read [API_REFERENCE.md](./API_REFERENCE.md)
   - Test endpoints with cURL or Postman

2. **Customize Frontend**
   - Edit components in `frontend/src/components/`
   - Modify styles in `frontend/src/styles/`

3. **Add Features**
   - Create new services in `backend/src/main/java/com/propertymanagement/service/`
   - Add new React pages in `frontend/src/pages/`

4. **Deploy**
   - Follow [DEPLOYMENT.md](./DEPLOYMENT.md)
   - Configure production environment variables

---

## 📞 Support

- **Documentation**: See README.md
- **API Docs**: See API_REFERENCE.md
- **Issues**: Check TROUBLESHOOTING.md

---

## 🎓 Learning Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [React Docs](https://react.dev)
- [Ant Design](https://ant.design)
- [JWT Guide](https://jwt.io)
- [REST API Best Practices](https://restfulapi.net)

---

**Happy coding! 🎉**

For detailed information, see:
- Full docs: [README.md](./README.md)
- API guide: [API_REFERENCE.md](./API_REFERENCE.md)
- Deployment: [DEPLOYMENT.md](./DEPLOYMENT.md)

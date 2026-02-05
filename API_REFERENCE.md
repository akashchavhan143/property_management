# API Reference Guide

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication

All protected endpoints require JWT token in the `Authorization` header:
```
Authorization: Bearer {accessToken}
```

Token obtained from login/signup response.

---

## Auth Endpoints

### 1. Sign Up
**POST** `/auth/signup`

Create a new user account.

**Request Body:**
```json
{
  "email": "newuser@example.com",
  "password": "SecurePass123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1 (555) 123-4567",
  "role": "BUYER"
}
```

**Valid Roles:** `ADMIN`, `AGENT`, `BUYER`, `SELLER`

**Response (201 Created):**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "email": "newuser@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1 (555) 123-4567",
    "role": "BUYER"
  }
}
```

---

### 2. Login
**POST** `/auth/login`

Authenticate user and get JWT tokens.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123"
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1 (555) 123-4567",
    "role": "BUYER"
  }
}
```

---

### 3. Get Current User
**GET** `/auth/me`

Get authenticated user's profile information.

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1 (555) 123-4567",
  "profileImageUrl": null,
  "role": "BUYER"
}
```

---

### 4. Refresh Token
**POST** `/auth/refresh`

Get new access token using refresh token.

**Query Parameters:**
```
email=user@example.com
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "user": { ... }
}
```

---

### 5. Logout
**POST** `/auth/logout`

Logout current user (invalidate tokens on frontend).

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**
```json
{}
```

---

## Property Endpoints

### 1. Get All Properties (Paginated)
**GET** `/properties`

Retrieve all available properties with pagination.

**Query Parameters:**
```
page=0          (0-indexed)
size=9
sort=createdAt,desc
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Luxury Apartment",
      "description": "Beautiful 2BHK apartment in downtown",
      "address": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "country": "USA",
      "latitude": 40.7128,
      "longitude": -74.0060,
      "price": 500000.00,
      "propertyType": "APARTMENT",
      "bhk": 2,
      "areaInSqFt": 1200.50,
      "bathrooms": 2,
      "parking": true,
      "furnished": true,
      "amenities": "Pool, Gym, Parking, Security",
      "agent": {
        "id": 5,
        "email": "agent@example.com",
        "firstName": "Jane",
        "lastName": "Smith",
        "phone": "+1 (555) 987-6543",
        "role": "AGENT"
      },
      "available": true,
      "thumbnailUrl": "https://...",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-20T15:45:00"
    }
  ],
  "totalElements": 42,
  "totalPages": 5,
  "currentPage": 0,
  "pageSize": 9
}
```

---

### 2. Search Properties
**GET** `/properties/search`

Advanced search with multiple filters.

**Query Parameters:**
```
city=New York        (optional)
propertyType=APARTMENT (optional - APARTMENT, HOUSE, VILLA, etc.)
minPrice=100000      (optional)
maxPrice=1000000     (optional)
bhk=2                (optional)
page=0               (optional)
size=9               (optional)
```

**Example Request:**
```
GET /properties/search?city=New York&bhk=2&minPrice=300000&maxPrice=800000&page=0&size=9
```

**Response (200 OK):**
```json
{
  "content": [ ... ],
  "totalElements": 15,
  "totalPages": 2,
  "currentPage": 0,
  "pageSize": 9
}
```

---

### 3. Get Property Details
**GET** `/properties/{id}`

Get detailed information about a specific property.

**Path Parameters:**
```
id = 1 (property ID)
```

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Luxury Apartment",
  "description": "Beautiful 2BHK apartment",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "country": "USA",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "price": 500000.00,
  "propertyType": "APARTMENT",
  "bhk": 2,
  "areaInSqFt": 1200.50,
  "bathrooms": 2,
  "parking": true,
  "furnished": true,
  "amenities": "Pool, Gym, Parking",
  "agent": { ... },
  "available": true,
  "thumbnailUrl": "https://...",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-20T15:45:00"
}
```

---

### 4. Create Property (Protected - AGENT/ADMIN)
**POST** `/properties`

Create a new property listing.

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: multipart/form-data
```

**Form Data:**
```
title=Luxury Apartment
description=Beautiful 2BHK apartment
address=123 Main St
city=New York
state=NY
zipCode=10001
country=USA
latitude=40.7128
longitude=-74.0060
price=500000
propertyType=APARTMENT
bhk=2
areaInSqFt=1200.50
bathrooms=2
parking=true
furnished=true
amenities=Pool,Gym,Parking
available=true
thumbnail=[FILE]
```

**Response (201 Created):**
```json
{
  "id": 1,
  "title": "Luxury Apartment",
  ...
}
```

---

### 5. Update Property (Protected - AGENT/ADMIN)
**PUT** `/properties/{id}`

Update an existing property.

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: multipart/form-data
```

**Form Data:** (Same as create, all fields optional)

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Updated Title",
  ...
}
```

---

### 6. Delete Property (Protected - AGENT/ADMIN)
**DELETE** `/properties/{id}`

Delete a property listing.

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**
```json
{
  "message": "Property deleted successfully"
}
```

---

### 7. Get Agent Properties
**GET** `/properties/agent/{agentId}`

Get all properties listed by a specific agent.

**Path Parameters:**
```
agentId = 5
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Luxury Apartment",
    ...
  },
  {
    "id": 2,
    "title": "Modern House",
    ...
  }
]
```

---

### 8. Upload Property Images
**POST** `/properties/{id}/images`

Upload multiple images for a property.

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: multipart/form-data
```

**Form Data:**
```
images=[FILE1]
images=[FILE2]
images=[FILE3]
```

**Supported Formats:** JPEG, PNG, GIF, WebP
**Max Size per Image:** 10MB

**Response (201 Created):**
```json
{
  "message": "Images uploaded successfully"
}
```

---

### 9. Upload Property Video
**POST** `/properties/{id}/video`

Upload a video for a property.

**Headers:**
```
Authorization: Bearer {accessToken}
Content-Type: multipart/form-data
```

**Form Data:**
```
video=[FILE]
```

**Supported Formats:** MP4, AVI, MOV, MKV, FLV, WebM
**Max Size:** 500MB

**Response (201 Created):**
```json
{
  "message": "Video uploaded successfully"
}
```

---

## Inquiry Endpoints

### 1. Submit Inquiry (Public)
**POST** `/inquiries/submit/{propertyId}`

Submit an inquiry for a property.

**Path Parameters:**
```
propertyId = 1
```

**Request Body:**
```json
{
  "name": "John Buyer",
  "email": "buyer@example.com",
  "phone": "+1 (555) 123-4567",
  "message": "I'm very interested in this property. Can we schedule a viewing?"
}
```

**Response (201 Created):**
```json
{
  "id": 10,
  "propertyId": 1,
  "propertyTitle": "Luxury Apartment",
  "buyerId": null,
  "name": "John Buyer",
  "email": "buyer@example.com",
  "phone": "+1 (555) 123-4567",
  "message": "I'm very interested...",
  "status": "NEW",
  "contacted": false,
  "createdAt": "2024-01-22T14:30:00",
  "updatedAt": "2024-01-22T14:30:00"
}
```

---

### 2. Get Agent Inquiries (Protected - AGENT/ADMIN)
**GET** `/inquiries/agent/leads`

Get all inquiries for agent's properties (paginated).

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Query Parameters:**
```
page=0
size=10
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 10,
      "propertyId": 1,
      "propertyTitle": "Luxury Apartment",
      "buyerId": null,
      "name": "John Buyer",
      "email": "buyer@example.com",
      "phone": "+1 (555) 123-4567",
      "message": "...",
      "status": "NEW",
      "contacted": false,
      "createdAt": "2024-01-22T14:30:00",
      "updatedAt": "2024-01-22T14:30:00"
    }
  ],
  "totalElements": 25,
  "totalPages": 3,
  "currentPage": 0
}
```

---

### 3. Update Inquiry Status (Protected - AGENT/ADMIN)
**PUT** `/inquiries/{id}/status`

Update the status of an inquiry.

**Path Parameters:**
```
id = 10 (inquiry ID)
```

**Query Parameters:**
```
status=IN_PROGRESS
```

**Valid Status Values:**
- `NEW` - New inquiry
- `IN_PROGRESS` - Being handled
- `CLOSED` - Closed without conversion
- `CONVERTED` - Customer purchased/rented

**Response (200 OK):**
```json
{
  "id": 10,
  "status": "IN_PROGRESS",
  ...
}
```

---

### 4. Mark Inquiry as Contacted
**PUT** `/inquiries/{id}/contact`

Mark an inquiry as contacted by agent.

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**
```json
{
  "id": 10,
  "contacted": true,
  ...
}
```

---

### 5. Get New Leads Count (Protected - AGENT/ADMIN)
**GET** `/inquiries/agent/leads-count`

Get count of new unhandled leads.

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**
```json
{
  "newLeadsCount": 5
}
```

---

### 6. Delete Inquiry (Protected - AGENT/ADMIN)
**DELETE** `/inquiries/{id}`

Delete an inquiry.

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**
```json
{
  "message": "Inquiry deleted successfully"
}
```

---

## Error Responses

### 400 Bad Request
```json
{
  "status": 400,
  "message": "Email is already in use",
  "error": "BAD_REQUEST",
  "timestamp": "2024-01-22T14:30:00",
  "path": "/auth/signup"
}
```

### 401 Unauthorized
```json
{
  "status": 401,
  "message": "Invalid email or password",
  "error": "UNAUTHORIZED",
  "timestamp": "2024-01-22T14:30:00",
  "path": "/auth/login"
}
```

### 403 Forbidden
```json
{
  "status": 403,
  "message": "You do not have permission to access this resource",
  "error": "ACCESS_DENIED",
  "timestamp": "2024-01-22T14:30:00",
  "path": "/properties/1"
}
```

### 404 Not Found
```json
{
  "status": 404,
  "message": "Property not found",
  "error": "RESOURCE_NOT_FOUND",
  "timestamp": "2024-01-22T14:30:00",
  "path": "/properties/999"
}
```

### 422 Validation Error
```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "email": "Email should be valid",
    "password": "Password must be at least 8 characters"
  },
  "timestamp": "2024-01-22T14:30:00",
  "path": "/auth/signup"
}
```

### 500 Internal Server Error
```json
{
  "status": 500,
  "message": "An unexpected error occurred",
  "error": "INTERNAL_SERVER_ERROR",
  "timestamp": "2024-01-22T14:30:00",
  "path": "/properties"
}
```

---

## Rate Limiting & Throttling

Current implementation: No rate limiting (implement in production)

**Recommended Settings:**
- Auth endpoints: 5 requests per minute
- Property endpoints: 100 requests per minute
- Search endpoints: 30 requests per minute

---

## CORS Configuration

Allowed Origins:
- `http://localhost:3000`
- `http://localhost:5173`
- Production domain (configure in SecurityConfig)

Allowed Methods: GET, POST, PUT, DELETE, OPTIONS, PATCH
Allowed Headers: `*`

---

## Testing API with cURL

```bash
# Sign up
curl -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "TestPass123",
    "firstName": "Test",
    "lastName": "User",
    "role": "BUYER"
  }'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "TestPass123"
  }'

# Get properties
curl -X GET "http://localhost:8080/api/v1/properties?page=0&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN"

# Search properties
curl -X GET "http://localhost:8080/api/v1/properties/search?city=NewYork&bhk=2" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## Postman Collection

Import this JSON into Postman for easy API testing:

```json
{
  "info": {
    "name": "Property Management API",
    "version": "1.0.0"
  },
  "item": [
    {
      "name": "Auth",
      "item": [
        {
          "name": "Sign Up",
          "request": {
            "method": "POST",
            "url": "{{base_url}}/auth/signup"
          }
        }
      ]
    }
  ],
  "variable": [
    {
      "key": "base_url",
      "value": "http://localhost:8080/api/v1"
    }
  ]
}
```

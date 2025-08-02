# API Design Document - Inventory Management System

## 1. API Overview

### Base URL Structure
```
Production: https://api.inventory-system.com
Development: http://localhost:8080
```

### Authentication
All API endpoints require JWT token authentication (except login/register):
```
Authorization: Bearer <jwt_token>
```

### Response Format
```json
{
  "success": true,
  "data": {},
  "message": "Operation successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Error Response Format
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input data",
    "details": []
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

## 2. User Service API

### 2.1 Authentication Endpoints

#### POST /api/auth/register
**Description**: Register a new user
**Request Body**:
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe",
  "role": "ADMIN"
}
```
**Response**:
```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "ADMIN",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "message": "User registered successfully"
}
```

#### POST /api/auth/login
**Description**: Authenticate user and get JWT token
**Request Body**:
```json
{
  "username": "john_doe",
  "password": "SecurePassword123!"
}
```
**Response**:
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com",
      "role": "ADMIN"
    }
  },
  "message": "Login successful"
}
```

### 2.2 User Management Endpoints

#### GET /api/users/profile
**Description**: Get current user profile
**Headers**: `Authorization: Bearer <token>`
**Response**:
```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "ADMIN",
    "createdAt": "2024-01-15T10:30:00Z",
    "lastLogin": "2024-01-15T10:30:00Z"
  }
}
```

#### PUT /api/users/profile
**Description**: Update user profile
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@example.com"
}
```

#### GET /api/users
**Description**: List all users (Admin only)
**Headers**: `Authorization: Bearer <token>`
**Query Parameters**:
- `page`: Page number (default: 1)
- `size`: Page size (default: 10)
- `role`: Filter by role
- `search`: Search by username or email

---

## 3. Product Service API

### 3.1 Product Management

#### GET /api/products
**Description**: List all products with pagination and filtering
**Query Parameters**:
- `page`: Page number (default: 1)
- `size`: Page size (default: 10)
- `category`: Filter by category ID
- `search`: Search by name or SKU
- `minPrice`: Minimum price filter
- `maxPrice`: Maximum price filter
- `sortBy`: Sort field (name, price, createdAt)
- `sortOrder`: Sort order (asc, desc)

**Response**:
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "name": "Laptop Dell XPS 13",
        "description": "High-performance laptop",
        "sku": "LAP-DELL-XPS13",
        "price": 1299.99,
        "category": {
          "id": 1,
          "name": "Electronics"
        },
        "specifications": {
          "processor": "Intel i7",
          "ram": "16GB",
          "storage": "512GB SSD"
        },
        "createdAt": "2024-01-15T10:30:00Z",
        "updatedAt": "2024-01-15T10:30:00Z"
      }
    ],
    "totalElements": 100,
    "totalPages": 10,
    "currentPage": 1,
    "size": 10
  }
}
```

#### POST /api/products
**Description**: Create a new product
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "name": "Laptop Dell XPS 13",
  "description": "High-performance laptop with latest specifications",
  "sku": "LAP-DELL-XPS13",
  "price": 1299.99,
  "categoryId": 1,
  "specifications": {
    "processor": "Intel i7-1165G7",
    "ram": "16GB DDR4",
    "storage": "512GB NVMe SSD",
    "display": "13.4-inch FHD",
    "weight": "1.2kg"
  }
}
```

#### GET /api/products/{id}
**Description**: Get product by ID
**Response**:
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Laptop Dell XPS 13",
    "description": "High-performance laptop",
    "sku": "LAP-DELL-XPS13",
    "price": 1299.99,
    "category": {
      "id": 1,
      "name": "Electronics"
    },
    "specifications": {
      "processor": "Intel i7",
      "ram": "16GB",
      "storage": "512GB SSD"
    },
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  }
}
```

#### PUT /api/products/{id}
**Description**: Update product
**Headers**: `Authorization: Bearer <token>`
**Request Body**: Same as POST /api/products

#### DELETE /api/products/{id}
**Description**: Delete product
**Headers**: `Authorization: Bearer <token>`

### 3.2 Category Management

#### GET /api/categories
**Description**: List all categories
**Response**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Electronics",
      "description": "Electronic devices and accessories",
      "parentId": null,
      "createdAt": "2024-01-15T10:30:00Z"
    },
    {
      "id": 2,
      "name": "Laptops",
      "description": "Portable computers",
      "parentId": 1,
      "createdAt": "2024-01-15T10:30:00Z"
    }
  ]
}
```

#### POST /api/categories
**Description**: Create new category
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "name": "Smartphones",
  "description": "Mobile phones and accessories",
  "parentId": 1
}
```

---

## 4. Inventory Service API

### 4.1 Stock Management

#### GET /api/inventory/{productId}
**Description**: Get stock levels for a product across all locations
**Response**:
```json
{
  "success": true,
  "data": {
    "productId": 1,
    "productName": "Laptop Dell XPS 13",
    "totalStock": 150,
    "reservedStock": 25,
    "availableStock": 125,
    "locations": [
      {
        "locationId": 1,
        "locationName": "Main Warehouse",
        "quantity": 100,
        "reservedQuantity": 15,
        "availableQuantity": 85,
        "reorderLevel": 20,
        "lastUpdated": "2024-01-15T10:30:00Z"
      },
      {
        "locationId": 2,
        "locationName": "Branch Office",
        "quantity": 50,
        "reservedQuantity": 10,
        "availableQuantity": 40,
        "reorderLevel": 10,
        "lastUpdated": "2024-01-15T10:30:00Z"
      }
    ]
  }
}
```

#### POST /api/inventory/stock-in
**Description**: Add stock to inventory
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "productId": 1,
  "locationId": 1,
  "quantity": 50,
  "reason": "Purchase Order #PO-001",
  "notes": "Received from supplier"
}
```

#### POST /api/inventory/stock-out
**Description**: Remove stock from inventory
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "productId": 1,
  "locationId": 1,
  "quantity": 10,
  "reason": "Sales Order #SO-001",
  "notes": "Sold to customer"
}
```

#### PUT /api/inventory/transfer
**Description**: Transfer stock between locations
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "productId": 1,
  "fromLocationId": 1,
  "toLocationId": 2,
  "quantity": 20,
  "reason": "Stock redistribution",
  "notes": "Moving stock to branch office"
}
```

### 4.2 Stock Alerts

#### GET /api/inventory/alerts
**Description**: Get low stock alerts
**Headers**: `Authorization: Bearer <token>`
**Query Parameters**:
- `locationId`: Filter by location
- `severity`: Filter by severity (LOW, MEDIUM, HIGH)
- `page`: Page number
- `size`: Page size

**Response**:
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "productId": 1,
        "productName": "Laptop Dell XPS 13",
        "locationId": 1,
        "locationName": "Main Warehouse",
        "currentStock": 15,
        "reorderLevel": 20,
        "severity": "HIGH",
        "createdAt": "2024-01-15T10:30:00Z"
      }
    ],
    "totalElements": 5,
    "totalPages": 1,
    "currentPage": 1
  }
}
```

### 4.3 Location Management

#### GET /api/inventory/locations
**Description**: List all inventory locations
**Response**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Main Warehouse",
      "address": "123 Main St, City, State",
      "type": "WAREHOUSE",
      "active": true,
      "createdAt": "2024-01-15T10:30:00Z"
    }
  ]
}
```

---

## 5. Order Service API

### 5.1 Purchase Order Management

#### GET /api/orders
**Description**: List all purchase orders
**Headers**: `Authorization: Bearer <token>`
**Query Parameters**:
- `page`: Page number
- `size`: Page size
- `status`: Filter by status (DRAFT, SUBMITTED, APPROVED, RECEIVED, CANCELLED)
- `supplierId`: Filter by supplier
- `startDate`: Filter from date
- `endDate`: Filter to date

**Response**:
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "orderNumber": "PO-2024-001",
        "supplier": {
          "id": 1,
          "name": "Dell Technologies"
        },
        "status": "APPROVED",
        "totalAmount": 2599.98,
        "orderDate": "2024-01-15T10:30:00Z",
        "expectedDelivery": "2024-01-20T10:30:00Z",
        "items": [
          {
            "id": 1,
            "productId": 1,
            "productName": "Laptop Dell XPS 13",
            "quantity": 2,
            "unitPrice": 1299.99,
            "totalPrice": 2599.98
          }
        ]
      }
    ],
    "totalElements": 50,
    "totalPages": 5,
    "currentPage": 1
  }
}
```

#### POST /api/orders
**Description**: Create new purchase order
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "supplierId": 1,
  "expectedDelivery": "2024-01-20T10:30:00Z",
  "notes": "Urgent order for Q1 inventory",
  "items": [
    {
      "productId": 1,
      "quantity": 2,
      "unitPrice": 1299.99
    },
    {
      "productId": 2,
      "quantity": 5,
      "unitPrice": 299.99
    }
  ]
}
```

#### GET /api/orders/{id}
**Description**: Get purchase order details
**Headers**: `Authorization: Bearer <token>`

#### PUT /api/orders/{id}/status
**Description**: Update order status
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "status": "APPROVED",
  "notes": "Approved by manager"
}
```

### 5.2 Supplier Management

#### GET /api/suppliers
**Description**: List all suppliers
**Headers**: `Authorization: Bearer <token>`
**Response**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Dell Technologies",
      "email": "orders@dell.com",
      "phone": "+1-800-DELL",
      "address": "One Dell Way, Round Rock, TX",
      "active": true,
      "createdAt": "2024-01-15T10:30:00Z"
    }
  ]
}
```

#### POST /api/suppliers
**Description**: Create new supplier
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "name": "HP Inc.",
  "email": "procurement@hp.com",
  "phone": "+1-800-HP",
  "address": "1501 Page Mill Road, Palo Alto, CA"
}
```

---

## 6. Notification Service API

### 6.1 Notification Management

#### POST /api/notifications/send
**Description**: Send notification
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "type": "EMAIL",
  "recipient": "admin@company.com",
  "subject": "Low Stock Alert",
  "message": "Product Laptop Dell XPS 13 is running low on stock",
  "priority": "HIGH"
}
```

#### GET /api/notifications/history
**Description**: Get notification history
**Headers**: `Authorization: Bearer <token>`
**Query Parameters**:
- `page`: Page number
- `size`: Page size
- `type`: Filter by type (EMAIL, SMS, PUSH)
- `status`: Filter by status (SENT, FAILED, PENDING)
- `startDate`: Filter from date
- `endDate`: Filter to date

#### PUT /api/notifications/preferences
**Description**: Update notification preferences
**Headers**: `Authorization: Bearer <token>`
**Request Body**:
```json
{
  "emailNotifications": true,
  "smsNotifications": false,
  "pushNotifications": true,
  "lowStockAlerts": true,
  "orderUpdates": true,
  "systemAlerts": false
}
```

---

## 7. Analytics Service API

### 7.1 Dashboard Analytics

#### GET /api/analytics/inventory-summary
**Description**: Get inventory summary for dashboard
**Headers**: `Authorization: Bearer <token>`
**Response**:
```json
{
  "success": true,
  "data": {
    "totalProducts": 150,
    "totalStockValue": 125000.00,
    "lowStockItems": 12,
    "outOfStockItems": 3,
    "topProducts": [
      {
        "productId": 1,
        "productName": "Laptop Dell XPS 13",
        "stockLevel": 85,
        "stockValue": 110499.15
      }
    ],
    "stockByCategory": [
      {
        "categoryId": 1,
        "categoryName": "Electronics",
        "totalStock": 500,
        "stockValue": 75000.00
      }
    ]
  }
}
```

#### GET /api/analytics/stock-turnover
**Description**: Get stock turnover analytics
**Headers**: `Authorization: Bearer <token>`
**Query Parameters**:
- `period`: Time period (7d, 30d, 90d, 1y)
- `productId`: Filter by product
- `categoryId`: Filter by category

**Response**:
```json
{
  "success": true,
  "data": {
    "period": "30d",
    "totalTurnover": 250,
    "averageTurnover": 8.33,
    "topTurnoverProducts": [
      {
        "productId": 1,
        "productName": "Laptop Dell XPS 13",
        "turnover": 25,
        "turnoverRate": 0.83
      }
    ],
    "turnoverByCategory": [
      {
        "categoryId": 1,
        "categoryName": "Electronics",
        "turnover": 150,
        "turnoverRate": 0.5
      }
    ]
  }
}
```

#### GET /api/analytics/low-stock-report
**Description**: Get detailed low stock report
**Headers**: `Authorization: Bearer <token>`
**Response**:
```json
{
  "success": true,
  "data": {
    "criticalItems": [
      {
        "productId": 1,
        "productName": "Laptop Dell XPS 13",
        "currentStock": 5,
        "reorderLevel": 20,
        "daysUntilStockout": 2,
        "recommendedOrderQuantity": 50
      }
    ],
    "warningItems": [
      {
        "productId": 2,
        "productName": "Wireless Mouse",
        "currentStock": 15,
        "reorderLevel": 20,
        "daysUntilStockout": 7,
        "recommendedOrderQuantity": 30
      }
    ]
  }
}
```

#### GET /api/analytics/order-analytics
**Description**: Get purchase order analytics
**Headers**: `Authorization: Bearer <token>`
**Query Parameters**:
- `period`: Time period (7d, 30d, 90d, 1y)
- `supplierId`: Filter by supplier

**Response**:
```json
{
  "success": true,
  "data": {
    "period": "30d",
    "totalOrders": 25,
    "totalValue": 45000.00,
    "averageOrderValue": 1800.00,
    "ordersByStatus": {
      "DRAFT": 5,
      "SUBMITTED": 8,
      "APPROVED": 7,
      "RECEIVED": 3,
      "CANCELLED": 2
    },
    "topSuppliers": [
      {
        "supplierId": 1,
        "supplierName": "Dell Technologies",
        "orderCount": 10,
        "totalValue": 20000.00
      }
    ]
  }
}
```

---

## 8. Error Codes

### Common Error Codes
- `VALIDATION_ERROR`: Input validation failed
- `AUTHENTICATION_ERROR`: Invalid or missing authentication
- `AUTHORIZATION_ERROR`: Insufficient permissions
- `RESOURCE_NOT_FOUND`: Requested resource not found
- `DUPLICATE_RESOURCE`: Resource already exists
- `BUSINESS_RULE_VIOLATION`: Business rule violation
- `INTERNAL_SERVER_ERROR`: Internal server error

### HTTP Status Codes
- `200`: Success
- `201`: Created
- `400`: Bad Request
- `401`: Unauthorized
- `403`: Forbidden
- `404`: Not Found
- `409`: Conflict
- `422`: Unprocessable Entity
- `500`: Internal Server Error

---

## 9. Rate Limiting

### Rate Limits
- **Authentication endpoints**: 5 requests per minute
- **Read operations**: 100 requests per minute
- **Write operations**: 20 requests per minute
- **Analytics endpoints**: 30 requests per minute

### Rate Limit Headers
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1642234567
```

---

## 10. API Versioning

### Version Strategy
- URL-based versioning: `/api/v1/products`
- Current version: v1
- Backward compatibility maintained for 12 months
- Deprecation notices sent 6 months in advance

### Version Header
```
Accept: application/vnd.inventory.v1+json
``` 
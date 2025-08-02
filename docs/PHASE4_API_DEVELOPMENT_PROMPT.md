# Phase 4: API Development Prompt

## 🎯 **Prompt for API Development Implementation**

You are a Senior Backend Developer implementing the API layer for a microservices-based Inventory Management System. The data models and architecture are already complete and production-ready.

## 📋 **Project Context**

### **Architecture Reference**
Please refer to the following completed architecture documents:
- **Main Architecture**: `docs/ARCHITECTURE.md`
- **API Design**: `docs/API_DESIGN.md`
- **Database Schema**: `docs/DATABASE_SCHEMA.md`
- **Data Models Review**: `docs/DATA_MODELS_REVIEW.md`
- **Phase Summary**: `docs/PHASE1_SUMMARY.md`

### **Completed Foundation**
- ✅ **Phase 1**: Architecture design and documentation
- ✅ **Phase 2**: Environment setup with Docker Compose
- ✅ **Phase 3**: Complete data models (18 entities, 18 enums, 7 repositories)

### **Technology Stack**
- **Backend**: Java Spring Boot 3.2.0
- **Database**: PostgreSQL 15+ (Database per Service)
- **Message Queue**: Apache Kafka
- **API Gateway**: Spring Cloud Gateway
- **Service Discovery**: Eureka
- **Containerization**: Docker
- **Build Tool**: Maven

## 🏗️ **Implementation Requirements**

### **1. Repository Layer Implementation**

#### **Missing Repository Interfaces**
Implement the following repository interfaces for services that don't have them:

```java
// Order Service
❌ OrderRepository
❌ OrderItemRepository
❌ OrderHistoryRepository

// Notification Service  
❌ NotificationRepository
❌ NotificationTemplateRepository

// Analytics Service
❌ AnalyticsEventRepository
❌ AnalyticsReportRepository
```

#### **Repository Features Required**
- **CRUD Operations**: Basic CRUD methods
- **Advanced Queries**: Search, filter, pagination
- **Custom Queries**: Business-specific queries
- **Performance Optimization**: Efficient query methods
- **Audit Support**: Audit trail queries

### **2. Service Layer Implementation**

#### **Business Logic Services**
Create service classes for all entities with:

```java
// Core Services
✅ UserService
✅ ProductService
✅ CategoryService
✅ SupplierService
✅ InventoryService
✅ OrderService
✅ OrderItemService
✅ NotificationService
✅ NotificationTemplateService
✅ AnalyticsService
```

#### **Service Features Required**
- **Business Logic**: Domain-specific operations
- **Validation**: Business rule validation
- **Transaction Management**: Proper transaction handling
- **Event Publishing**: Kafka event publishing
- **Error Handling**: Comprehensive error management
- **Audit Logging**: Activity logging
- **Security**: Authorization checks

### **3. Controller Layer Implementation**

#### **REST Controllers**
Implement REST controllers for all API endpoints:

```java
// Authentication & User Management
✅ AuthController - Login, register, profile management
✅ UserController - User CRUD operations

// Product Management
✅ ProductController - Product CRUD operations
✅ CategoryController - Category management
✅ SupplierController - Supplier management

// Inventory Management
✅ InventoryController - Stock management, transfers, alerts
✅ LocationController - Location management

// Order Management
✅ OrderController - Order CRUD and status management
✅ OrderItemController - Order item operations

// Notification Management
✅ NotificationController - Notification sending and history
✅ NotificationTemplateController - Template management

// Analytics Management
✅ AnalyticsController - Analytics events and reports
✅ DashboardController - Dashboard metrics
```

#### **Controller Features Required**
- **REST Endpoints**: All API endpoints from API_DESIGN.md
- **Request/Response DTOs**: Proper data transfer objects
- **Validation**: Input validation and error handling
- **Authentication**: JWT token validation
- **Authorization**: Role-based access control
- **Pagination**: Page-based result handling
- **Documentation**: OpenAPI/Swagger documentation

### **4. DTO Layer Implementation**

#### **Data Transfer Objects**
Create DTOs for all API operations:

```java
// Request DTOs
✅ CreateUserRequest, UpdateUserRequest
✅ CreateProductRequest, UpdateProductRequest
✅ CreateOrderRequest, UpdateOrderRequest
✅ CreateNotificationRequest
✅ AnalyticsEventRequest

// Response DTOs
✅ UserResponse, UserListResponse
✅ ProductResponse, ProductListResponse
✅ OrderResponse, OrderListResponse
✅ NotificationResponse, NotificationListResponse
✅ AnalyticsResponse, ReportResponse

// Search/Filter DTOs
✅ ProductSearchRequest, OrderSearchRequest
✅ InventoryFilterRequest, NotificationFilterRequest
```

#### **DTO Features Required**
- **Validation**: Bean validation annotations
- **Serialization**: JSON serialization support
- **Documentation**: OpenAPI annotations
- **Security**: Sensitive data masking
- **Versioning**: API versioning support

### **5. Exception Handling**

#### **Global Exception Handler**
Implement comprehensive exception handling:

```java
✅ GlobalExceptionHandler - Centralized exception handling
✅ Custom Exceptions - Business-specific exceptions
✅ Error Response DTOs - Standardized error responses
✅ Validation Exceptions - Input validation errors
✅ Security Exceptions - Authentication/authorization errors
```

### **6. Security Implementation**

#### **JWT Authentication**
Implement JWT-based authentication:

```java
✅ JwtTokenProvider - Token generation and validation
✅ JwtAuthenticationFilter - Request authentication
✅ SecurityConfig - Spring Security configuration
✅ UserDetailsService - User authentication service
✅ PasswordEncoder - Password hashing
```

#### **Authorization**
Implement role-based access control:

```java
✅ Role-based Authorization - ADMIN, MANAGER, USER roles
✅ Method-level Security - @PreAuthorize annotations
✅ Resource-level Security - Entity ownership checks
✅ API Gateway Security - Rate limiting, CORS
```

### **7. Event-Driven Communication**

#### **Kafka Integration**
Implement event publishing and consumption:

```java
✅ Event Publishers - Kafka event publishing
✅ Event Consumers - Kafka event consumption
✅ Event DTOs - Event data transfer objects
✅ Event Handlers - Event processing logic
✅ Event Sourcing - Event store integration
```

#### **Event Types**
Implement all event types from architecture:

```java
✅ ProductEvents - ProductCreated, ProductUpdated, ProductDeleted
✅ InventoryEvents - StockLevelChanged, LowStockAlert
✅ OrderEvents - OrderCreated, OrderStatusChanged
✅ UserEvents - UserRegistered, UserLoggedIn
✅ NotificationEvents - NotificationSent, NotificationDelivered
```

### **8. Configuration Management**

#### **Application Configuration**
Implement proper configuration management:

```java
✅ Application Properties - Environment-specific configs
✅ Database Configuration - Connection pooling, JPA settings
✅ Kafka Configuration - Producer/consumer settings
✅ Security Configuration - JWT, CORS, rate limiting
✅ Monitoring Configuration - Actuator, health checks
```

## 📊 **Implementation Standards**

### **Code Quality Requirements**
- **Clean Code**: SOLID principles, clean architecture
- **Documentation**: Comprehensive JavaDoc and comments
- **Testing**: Unit tests for all business logic
- **Error Handling**: Graceful error handling and logging
- **Performance**: Optimized queries and caching
- **Security**: Input validation and security best practices

### **API Standards**
- **RESTful Design**: Proper HTTP methods and status codes
- **Consistent Response Format**: Standardized API responses
- **Pagination**: Page-based result handling
- **Filtering**: Advanced filtering capabilities
- **Sorting**: Multi-field sorting support
- **Versioning**: API versioning strategy

### **Database Standards**
- **Connection Pooling**: Efficient database connections
- **Transaction Management**: Proper transaction handling
- **Query Optimization**: Efficient database queries
- **Indexing**: Performance-optimized indexes
- **Audit Trail**: Complete change tracking

## 🎯 **Deliverables Required**

### **1. Repository Layer**
- Complete repository interfaces for all services
- Advanced query methods with pagination
- Custom business queries
- Performance-optimized methods

### **2. Service Layer**
- Business logic services for all entities
- Transaction management
- Event publishing
- Error handling and logging

### **3. Controller Layer**
- REST controllers for all API endpoints
- Request/response DTOs
- Input validation
- Authentication and authorization

### **4. Security Layer**
- JWT authentication implementation
- Role-based authorization
- API gateway security
- Rate limiting and CORS

### **5. Event Layer**
- Kafka event publishing
- Event consumers and handlers
- Event sourcing integration
- Cross-service communication

### **6. Configuration**
- Environment-specific configurations
- Database and Kafka settings
- Security and monitoring configs
- Health checks and metrics

## 🔧 **Implementation Guidelines**

### **File Structure**
```
backend/{service-name}/src/main/java/com/inventory/{service}/
├── controller/
│   ├── {Entity}Controller.java
│   └── dto/
│       ├── request/
│       └── response/
├── service/
│   ├── {Entity}Service.java
│   └── impl/
├── repository/
│   └── {Entity}Repository.java
├── config/
│   ├── SecurityConfig.java
│   ├── KafkaConfig.java
│   └── DatabaseConfig.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── CustomExceptions.java
├── security/
│   ├── JwtTokenProvider.java
│   └── JwtAuthenticationFilter.java
└── event/
    ├── publisher/
    └── consumer/
```

### **Naming Conventions**
- **Controllers**: `{Entity}Controller`
- **Services**: `{Entity}Service`
- **Repositories**: `{Entity}Repository`
- **DTOs**: `{Entity}Request`, `{Entity}Response`
- **Exceptions**: `{Entity}Exception`

### **Best Practices**
- **Dependency Injection**: Use Spring's DI container
- **Interface Segregation**: Separate interfaces for different concerns
- **Single Responsibility**: Each class has one responsibility
- **Open/Closed Principle**: Open for extension, closed for modification
- **Testability**: Write testable code with proper mocking

## 🚀 **Success Criteria**

### **Functional Requirements**
- ✅ All API endpoints implemented and functional
- ✅ Authentication and authorization working
- ✅ Event-driven communication operational
- ✅ Database operations optimized
- ✅ Error handling comprehensive

### **Non-Functional Requirements**
- ✅ API response time < 200ms
- ✅ 99.9% uptime
- ✅ Comprehensive logging
- ✅ Security best practices
- ✅ Performance optimization

### **Quality Requirements**
- ✅ Clean, maintainable code
- ✅ Comprehensive documentation
- ✅ Unit test coverage > 80%
- ✅ Integration tests passing
- ✅ Code review approved

## 📝 **Implementation Order**

### **Phase 4A: Foundation (Priority 1)**
1. Repository interfaces for missing services
2. Basic service layer implementation
3. Core controller endpoints
4. Basic authentication setup

### **Phase 4B: Business Logic (Priority 2)**
1. Advanced business logic services
2. Complete API endpoints
3. Request/response DTOs
4. Validation and error handling

### **Phase 4C: Security & Events (Priority 3)**
1. JWT authentication implementation
2. Role-based authorization
3. Kafka event publishing
4. Event consumers and handlers

### **Phase 4D: Polish & Testing (Priority 4)**
1. Performance optimization
2. Comprehensive testing
3. Documentation completion
4. Security hardening

## 🎯 **Expected Outcome**

A **complete, production-ready API layer** that provides:
- **RESTful APIs** for all business operations
- **Secure authentication** and authorization
- **Event-driven communication** between services
- **Comprehensive error handling** and logging
- **Performance-optimized** database operations
- **Scalable architecture** ready for production deployment

**Ready to implement a robust, enterprise-grade API layer for the Inventory Management System!** 🚀 
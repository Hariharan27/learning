# Phase 2: Environment Setup - Development Focus

## 🎯 **Phase 2 Strategy: Development-First Approach**

### **Why Development Environment First?**
- **Faster Iteration**: Quick development and testing cycles
- **Risk Mitigation**: Identify and fix issues early
- **Team Productivity**: Developers can work immediately
- **Cost Effective**: No cloud costs during development
- **Production Ready**: Once working, production setup is straightforward

---

## 📋 **Phase 2 Prompt: Development Environment Setup**

### **Prompt to Execute:**

```
You are a Senior DevOps Engineer setting up the development environment for a microservices-based Inventory Management System.

**Architecture Reference:**
Please refer to the following architecture documents for detailed specifications:
- Main Architecture: docs/ARCHITECTURE.md
- API Design: docs/API_DESIGN.md  
- Database Schema: docs/DATABASE_SCHEMA.md
- Architecture Diagrams: docs/ARCHITECTURE_DIAGRAM.md

**Project Context:**
- 6 Java Spring Boot microservices (as defined in architecture)
- React TypeScript frontend
- PostgreSQL databases (one per service, schemas defined in DATABASE_SCHEMA.md)
- Apache Kafka for event-driven communication (topics defined in architecture)
- Docker containerization
- Local development environment only (production setup later)

**Development Environment Requirements:**

1. **Project Structure Setup:**
   - Create organized folder structure for all microservices
   - Separate frontend and backend directories
   - Shared configuration and documentation folders
   - Docker Compose for local orchestration

2. **Backend Microservices Setup:**
   - 6 Spring Boot applications (User Service, Product Service, Inventory Service, Order Service, Notification Service, Analytics Service)
   - Use Spring Initializr for each service with appropriate dependencies:
     * Spring Web (REST APIs)
     * Spring Data JPA (Database access)
     * Spring Security (Authentication)
     * Spring Boot Actuator (Health checks)
     * Eureka Client (Service discovery)
     * Spring Cloud Gateway (API Gateway)
     * Spring for Apache Kafka (Event-driven communication)
     * PostgreSQL Driver (Database connection)
   - Maven/Gradle build configuration
   - Application properties for development (ports, database connections, Kafka settings)
   - Health check endpoints (Spring Boot Actuator)
   - Basic logging configuration
   - Service discovery registration (Eureka client)

3. **Database Setup:**
   - 6 PostgreSQL databases (user_service_db, product_service_db, inventory_service_db, order_service_db, notification_service_db, analytics_service_db)
   - Docker containers for each database
   - Database initialization scripts (using schemas from DATABASE_SCHEMA.md)
   - Connection pooling configuration
   - Basic seed data for testing (categories, suppliers, locations)

4. **Message Queue Setup:**
   - Apache Kafka with Zookeeper
   - Topic creation for all event types (product-events, inventory-events, order-events, user-events)
   - Consumer group configuration
   - Development-specific settings

5. **Frontend Setup:**
   - React TypeScript application
   - Development server configuration
   - API proxy setup for backend communication
   - Environment variables for development
   - Hot reload configuration

6. **Docker Configuration:**
   - Dockerfile for each microservice
   - Docker Compose for local orchestration
   - Volume mounts for development
   - Network configuration
   - Environment variable management

7. **Development Tools:**
   - API Gateway setup (Spring Cloud Gateway)
   - Service Discovery (Eureka)
   - Basic monitoring (Spring Boot Actuator)
   - Logging aggregation setup

**Deliverables Required:**
1. Complete project folder structure
2. Docker Compose configuration
3. Individual service configurations
4. Database initialization scripts
5. Development environment documentation
6. Quick start guide for developers

**Constraints:**
- Everything must run locally on developer machines
- Use Docker for all services (including databases)
- Minimal external dependencies
- Fast startup time for development
- Easy debugging and hot reload capabilities

Create a complete development environment that allows developers to:
- Start all services with a single command
- Access all services on localhost
- Debug and modify code with hot reload
- View logs and monitor services
- Reset and reinitialize databases easily
```

---

## 🚀 **Expected Outcomes from This Prompt:**

### **1. Project Structure**
```
inventory-management-system/
├── backend/
│   ├── user-service/
│   ├── product-service/
│   ├── inventory-service/
│   ├── order-service/
│   ├── notification-service/
│   ├── analytics-service/
│   └── api-gateway/
├── frontend/
│   └── inventory-ui/
├── docker/
│   ├── docker-compose.yml
│   └── dockerfiles/
├── databases/
│   ├── init-scripts/
│   └── seed-data/
├── docs/
└── scripts/
```

### **2. Docker Compose Setup**
- All 6 microservices
- 6 PostgreSQL databases
- Apache Kafka + Zookeeper
- API Gateway
- Service Discovery
- Monitoring tools

### **3. Development Workflow**
- Single command to start everything
- Hot reload for both frontend and backend
- Easy database reset and seeding
- Integrated logging and monitoring

---

## 📊 **Success Metrics for Phase 2:**

### **Development Environment Goals:**
- ✅ **Startup Time**: < 2 minutes for all services
- ✅ **Hot Reload**: < 5 seconds for code changes
- ✅ **Database Reset**: < 30 seconds
- ✅ **Memory Usage**: < 4GB total for all services
- ✅ **Developer Onboarding**: < 10 minutes setup time

### **Quality Indicators:**
- All services start without errors
- Health checks pass for all services
- Frontend can communicate with backend
- Event-driven communication works
- Database connections are stable

---

## 🔄 **Phase 2 Workflow:**

### **Step 1: Execute Environment Setup Prompt**
- Generate complete development environment
- Create all necessary configurations
- Set up Docker orchestration

### **Step 2: Validate Setup**
- Test all services startup
- Verify inter-service communication
- Check database connectivity
- Validate frontend-backend integration

### **Step 3: Documentation**
- Create developer onboarding guide
- Document environment variables
- Provide troubleshooting guide
- Add development workflow instructions

### **Step 4: Team Handoff**
- Share setup instructions with team
- Conduct environment walkthrough
- Address any setup issues
- Prepare for Phase 3: Backend Development

---

## 🎯 **Benefits of This Approach:**

### **Immediate Benefits:**
- **Fast Development**: Developers can start coding immediately
- **Local Testing**: Full system testing without cloud costs
- **Debugging**: Easy debugging with local tools
- **Team Collaboration**: Consistent environment across team

### **Future Benefits:**
- **Production Ready**: Same Docker configurations can be adapted
- **CI/CD Ready**: Local setup mirrors production structure
- **Scalability**: Easy to add more services
- **Maintenance**: Simple to update and maintain

---

## 📝 **Next Steps After Phase 2:**

1. **Phase 3: Backend Development** - Implement core microservices
2. **Phase 4: Frontend Development** - Build React UI
3. **Phase 5: Integration Testing** - Test all services together
4. **Phase 6: Production Setup** - Configure cloud deployment

**Ready to execute Phase 2 Environment Setup prompt?** 
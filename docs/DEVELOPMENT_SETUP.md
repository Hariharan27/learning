# Development Environment Setup - Inventory Management System

## 🚀 Quick Start

### Prerequisites
- **Docker & Docker Compose**: Latest version
- **Java 17**: OpenJDK or Oracle JDK
- **Maven 3.9+**: For building Spring Boot applications
- **Node.js 18+**: For React frontend development
- **Git**: For version control

### 1. Clone and Setup
```bash
# Clone the repository
git clone <repository-url>
cd inventory-management-system

# Start all services
docker-compose -f docker/docker-compose.yml up -d
```

### 2. Verify Setup
```bash
# Check all services are running
docker-compose -f docker/docker-compose.yml ps

# Check service health
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Product Service
curl http://localhost:8083/actuator/health  # Inventory Service
curl http://localhost:8084/actuator/health  # Order Service
curl http://localhost:8085/actuator/health  # Notification Service
curl http://localhost:8086/actuator/health  # Analytics Service
```

### 3. Access Services
- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **Grafana**: http://localhost:3001 (admin/admin)
- **Prometheus**: http://localhost:9090

---

## 📁 Project Structure

```
inventory-management-system/
├── backend/                          # Spring Boot microservices
│   ├── user-service/                 # User management
│   ├── product-service/              # Product catalog
│   ├── inventory-service/            # Stock management
│   ├── order-service/                # Purchase orders
│   ├── notification-service/         # Alerts & notifications
│   ├── analytics-service/            # Reporting & analytics
│   └── api-gateway/                  # API Gateway
├── frontend/                         # React TypeScript UI
│   └── inventory-ui/
├── docker/                           # Docker configurations
│   ├── docker-compose.yml           # Main orchestration
│   └── dockerfiles/                  # Service Dockerfiles
├── databases/                        # Database scripts
│   ├── init-scripts/                 # Database initialization
│   └── seed-data/                    # Sample data
├── docs/                             # Documentation
└── scripts/                          # Utility scripts
```

---

## 🔧 Development Workflow

### Starting Development Environment
```bash
# Start all services
docker-compose -f docker/docker-compose.yml up -d

# Start specific services only
docker-compose -f docker/docker-compose.yml up -d user-service-db kafka eureka-server
```

### Building Individual Services
```bash
# Build user service
cd backend/user-service
mvn clean package

# Build with Docker
docker build -f ../../docker/dockerfiles/user-service.Dockerfile -t user-service .
```

### Hot Reload Development
```bash
# Run service locally with hot reload
cd backend/user-service
mvn spring-boot:run

# Frontend development
cd frontend/inventory-ui
npm start
```

### Database Management
```bash
# Reset database
docker-compose -f docker/docker-compose.yml down -v
docker-compose -f docker/docker-compose.yml up -d

# Access database
docker exec -it user-service-db psql -U inventory_user -d user_service_db
```

---

## 🌐 Service Endpoints

### API Gateway (Port 8080)
- **Base URL**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health

### Microservices
| Service | Port | Health Check | Description |
|---------|------|--------------|-------------|
| User Service | 8081 | `/actuator/health` | Authentication & user management |
| Product Service | 8082 | `/actuator/health` | Product catalog & categories |
| Inventory Service | 8083 | `/actuator/health` | Stock levels & tracking |
| Order Service | 8084 | `/actuator/health` | Purchase orders & suppliers |
| Notification Service | 8085 | `/actuator/health` | Alerts & notifications |
| Analytics Service | 8086 | `/actuator/health` | Reports & dashboards |

### Infrastructure Services
| Service | Port | URL | Description |
|---------|------|-----|-------------|
| Eureka Server | 8761 | http://localhost:8761 | Service discovery |
| Kafka | 9092 | localhost:9092 | Message queue |
| Zookeeper | 2181 | localhost:2181 | Kafka coordination |
| Prometheus | 9090 | http://localhost:9090 | Metrics collection |
| Grafana | 3001 | http://localhost:3001 | Metrics visualization |

---

## 🗄️ Database Configuration

### Database Connections
| Service | Database | Port | Username | Password |
|---------|----------|------|----------|----------|
| User Service | user_service_db | 5432 | inventory_user | inventory_pass |
| Product Service | product_service_db | 5433 | inventory_user | inventory_pass |
| Inventory Service | inventory_service_db | 5434 | inventory_user | inventory_pass |
| Order Service | order_service_db | 5435 | inventory_user | inventory_pass |
| Notification Service | notification_service_db | 5436 | inventory_user | inventory_pass |
| Analytics Service | analytics_service_db | 5437 | inventory_user | inventory_pass |

### Database Management
```bash
# Connect to specific database
docker exec -it user-service-db psql -U inventory_user -d user_service_db

# View database logs
docker logs user-service-db

# Backup database
docker exec user-service-db pg_dump -U inventory_user user_service_db > backup.sql
```

---

## 🔍 Monitoring & Debugging

### Health Checks
```bash
# Check all service health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
curl http://localhost:8085/actuator/health
curl http://localhost:8086/actuator/health
```

### Logs
```bash
# View service logs
docker logs user-service
docker logs product-service
docker logs inventory-service

# Follow logs in real-time
docker logs -f user-service
```

### Metrics
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3001 (admin/admin)
- **Service Metrics**: http://localhost:8081/actuator/metrics

---

## 🚨 Troubleshooting

### Common Issues

#### 1. Port Conflicts
```bash
# Check what's using a port
lsof -i :8081

# Kill process using port
kill -9 <PID>
```

#### 2. Database Connection Issues
```bash
# Check database status
docker ps | grep postgres

# Restart database
docker-compose -f docker/docker-compose.yml restart user-service-db
```

#### 3. Service Discovery Issues
```bash
# Check Eureka status
curl http://localhost:8761/eureka/apps

# Restart Eureka
docker-compose -f docker/docker-compose.yml restart eureka-server
```

#### 4. Kafka Issues
```bash
# Check Kafka topics
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092

# Restart Kafka
docker-compose -f docker/docker-compose.yml restart kafka zookeeper
```

### Reset Environment
```bash
# Complete reset
docker-compose -f docker/docker-compose.yml down -v
docker system prune -f
docker-compose -f docker/docker-compose.yml up -d
```

---

## 📚 Development Guidelines

### Code Standards
- **Java**: Follow Spring Boot best practices
- **React**: Use TypeScript and functional components
- **Database**: Use JPA/Hibernate with proper annotations
- **API**: Follow REST conventions from API_DESIGN.md

### Testing
```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify

# Run specific service tests
cd backend/user-service && mvn test
```

### Git Workflow
```bash
# Create feature branch
git checkout -b feature/user-authentication

# Commit changes
git add .
git commit -m "Add user authentication endpoints"

# Push to remote
git push origin feature/user-authentication
```

---

## 🔐 Environment Variables

### Development Environment
```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/user_service_db
SPRING_DATASOURCE_USERNAME=inventory_user
SPRING_DATASOURCE_PASSWORD=inventory_pass

# Eureka
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://localhost:8761/eureka/

# JWT
JWT_SECRET=inventory-management-system-jwt-secret-key-2024
JWT_EXPIRATION=86400000
```

---

## 📞 Support

### Getting Help
1. Check this documentation first
2. Review service logs for errors
3. Check health endpoints
4. Consult architecture documentation
5. Contact development team

### Useful Commands
```bash
# Quick status check
docker-compose -f docker/docker-compose.yml ps

# View all logs
docker-compose -f docker/docker-compose.yml logs

# Restart specific service
docker-compose -f docker/docker-compose.yml restart user-service

# Clean up
docker-compose -f docker/docker-compose.yml down
docker system prune -f
```

---

**Happy Coding! 🎉** 
# Architecture Diagrams - Inventory Management System

## 1. High-Level System Architecture

```mermaid
graph TB
    subgraph "Frontend Layer"
        UI[React Frontend]
    end
    
    subgraph "API Gateway Layer"
        AG[Spring Cloud Gateway]
    end
    
    subgraph "Microservices Layer"
        PS[Product Service]
        IS[Inventory Service]
        OS[Order Service]
        NS[Notification Service]
        US[User Service]
        AS[Analytics Service]
    end
    
    subgraph "Message Queue"
        K[Apache Kafka]
    end
    
    subgraph "Database Layer"
        DB1[(Product DB)]
        DB2[(Inventory DB)]
        DB3[(Order DB)]
        DB4[(User DB)]
        DB5[(Analytics DB)]
    end
    
    subgraph "Infrastructure"
        SD[Eureka Service Discovery]
        MON[Monitoring & Logging]
    end
    
    UI --> AG
    AG --> PS
    AG --> IS
    AG --> OS
    AG --> NS
    AG --> US
    AG --> AS
    
    PS --> DB1
    IS --> DB2
    OS --> DB3
    US --> DB4
    AS --> DB5
    
    PS --> K
    IS --> K
    OS --> K
    NS --> K
    US --> K
    
    K --> NS
    K --> AS
    
    PS --> SD
    IS --> SD
    OS --> SD
    NS --> SD
    US --> SD
    AS --> SD
    
    PS --> MON
    IS --> MON
    OS --> MON
    NS --> MON
    US --> MON
    AS --> MON
```

## 2. Service Communication Flow

```mermaid
sequenceDiagram
    participant Client as React Frontend
    participant Gateway as API Gateway
    participant Product as Product Service
    participant Inventory as Inventory Service
    participant Order as Order Service
    participant Notification as Notification Service
    participant Kafka as Message Queue
    
    Client->>Gateway: Create Product
    Gateway->>Product: POST /api/products
    Product->>Product: Save to Database
    Product->>Kafka: Publish ProductCreated Event
    Product->>Gateway: Return Product Data
    Gateway->>Client: Product Created Response
    
    Kafka->>Notification: Consume ProductCreated
    Notification->>Notification: Send Welcome Notification
    
    Client->>Gateway: Add Stock
    Gateway->>Inventory: POST /api/inventory/stock-in
    Inventory->>Inventory: Update Stock Level
    Inventory->>Kafka: Publish StockLevelChanged Event
    Inventory->>Gateway: Return Updated Stock
    Gateway->>Client: Stock Updated Response
    
    Kafka->>Notification: Consume StockLevelChanged
    Notification->>Notification: Check for Low Stock Alert
    
    Client->>Gateway: Create Purchase Order
    Gateway->>Order: POST /api/orders
    Order->>Order: Create Order
    Order->>Kafka: Publish OrderCreated Event
    Order->>Gateway: Return Order Data
    Gateway->>Client: Order Created Response
    
    Kafka->>Inventory: Consume OrderCreated
    Inventory->>Inventory: Reserve Stock
    Inventory->>Kafka: Publish StockReserved Event
```

## 3. Database Schema Overview

```mermaid
erDiagram
    PRODUCT {
        bigint id PK
        varchar name
        text description
        decimal price
        varchar sku
        bigint category_id FK
        json specifications
        timestamp created_at
        timestamp updated_at
    }
    
    CATEGORY {
        bigint id PK
        varchar name
        text description
        bigint parent_id FK
        timestamp created_at
    }
    
    INVENTORY {
        bigint id PK
        bigint product_id FK
        bigint location_id FK
        int quantity
        int reserved_quantity
        int reorder_level
        timestamp last_updated
    }
    
    LOCATION {
        bigint id PK
        varchar name
        varchar address
        varchar type
        boolean active
    }
    
    PURCHASE_ORDER {
        bigint id PK
        varchar order_number
        bigint supplier_id FK
        varchar status
        decimal total_amount
        timestamp order_date
        timestamp expected_delivery
    }
    
    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        int quantity
        decimal unit_price
    }
    
    SUPPLIER {
        bigint id PK
        varchar name
        varchar email
        varchar phone
        text address
        boolean active
    }
    
    USER {
        bigint id PK
        varchar username
        varchar email
        varchar password_hash
        varchar role
        boolean active
        timestamp created_at
    }
    
    PRODUCT ||--o{ INVENTORY : "has stock in"
    CATEGORY ||--o{ PRODUCT : "contains"
    LOCATION ||--o{ INVENTORY : "stores"
    PURCHASE_ORDER ||--o{ ORDER_ITEM : "contains"
    SUPPLIER ||--o{ PURCHASE_ORDER : "supplies"
    PRODUCT ||--o{ ORDER_ITEM : "ordered in"
```

## 4. Event Flow Architecture

```mermaid
graph LR
    subgraph "Event Producers"
        P1[Product Service]
        P2[Inventory Service]
        P3[Order Service]
        P4[User Service]
    end
    
    subgraph "Kafka Topics"
        T1[product-events]
        T2[inventory-events]
        T3[order-events]
        T4[user-events]
    end
    
    subgraph "Event Consumers"
        C1[Notification Service]
        C2[Analytics Service]
        C3[Inventory Service]
        C4[Order Service]
    end
    
    P1 --> T1
    P2 --> T2
    P3 --> T3
    P4 --> T4
    
    T1 --> C1
    T1 --> C2
    T2 --> C1
    T2 --> C2
    T2 --> C3
    T3 --> C1
    T3 --> C2
    T3 --> C4
    T4 --> C1
    T4 --> C2
```

## 5. Security Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        Browser[Web Browser]
        Mobile[Mobile App]
    end
    
    subgraph "Security Layer"
        WAF[Web Application Firewall]
        LB[Load Balancer]
    end
    
    subgraph "API Gateway"
        Gateway[Spring Cloud Gateway]
        Auth[Authentication Filter]
        RateLimit[Rate Limiting]
        CORS[CORS Filter]
    end
    
    subgraph "Microservices"
        Service1[Product Service]
        Service2[Inventory Service]
        Service3[Order Service]
    end
    
    subgraph "Security Services"
        JWT[JWT Token Service]
        RBAC[Role-Based Access Control]
        Audit[Audit Logging]
    end
    
    Browser --> WAF
    Mobile --> WAF
    WAF --> LB
    LB --> Gateway
    
    Gateway --> Auth
    Auth --> JWT
    Auth --> RBAC
    
    Gateway --> RateLimit
    Gateway --> CORS
    
    Gateway --> Service1
    Gateway --> Service2
    Gateway --> Service3
    
    Service1 --> Audit
    Service2 --> Audit
    Service3 --> Audit
```

## 6. Deployment Architecture

```mermaid
graph TB
    subgraph "Load Balancer"
        LB[NGINX Load Balancer]
    end
    
    subgraph "API Gateway Cluster"
        AG1[Gateway Instance 1]
        AG2[Gateway Instance 2]
        AG3[Gateway Instance 3]
    end
    
    subgraph "Microservices Cluster"
        subgraph "Product Service"
            PS1[Product Instance 1]
            PS2[Product Instance 2]
        end
        
        subgraph "Inventory Service"
            IS1[Inventory Instance 1]
            IS2[Inventory Instance 2]
        end
        
        subgraph "Order Service"
            OS1[Order Instance 1]
            OS2[Order Instance 2]
        end
    end
    
    subgraph "Message Queue Cluster"
        K1[Kafka Broker 1]
        K2[Kafka Broker 2]
        K3[Kafka Broker 3]
    end
    
    subgraph "Database Cluster"
        DB1[(Primary DB)]
        DB2[(Replica DB)]
        DB3[(Replica DB)]
    end
    
    subgraph "Monitoring"
        Prom[Prometheus]
        Graf[Grafana]
        Jaeger[Jaeger]
        ELK[ELK Stack]
    end
    
    LB --> AG1
    LB --> AG2
    LB --> AG3
    
    AG1 --> PS1
    AG1 --> PS2
    AG2 --> IS1
    AG2 --> IS2
    AG3 --> OS1
    AG3 --> OS2
    
    PS1 --> K1
    PS2 --> K2
    IS1 --> K2
    IS2 --> K3
    OS1 --> K1
    OS2 --> K3
    
    PS1 --> DB1
    PS2 --> DB2
    IS1 --> DB1
    IS2 --> DB2
    OS1 --> DB1
    OS2 --> DB2
    
    PS1 --> Prom
    IS1 --> Prom
    OS1 --> Prom
    
    Prom --> Graf
    Prom --> Jaeger
    Prom --> ELK
```

## 7. Data Flow for Inventory Operations

```mermaid
flowchart TD
    A[User Adds Stock] --> B[API Gateway]
    B --> C[Inventory Service]
    C --> D[Validate Input]
    D --> E[Update Database]
    E --> F[Publish StockLevelChanged Event]
    F --> G[Kafka Topic]
    G --> H[Notification Service]
    G --> I[Analytics Service]
    
    H --> J[Check Low Stock Threshold]
    J --> K{Stock Below Threshold?}
    K -->|Yes| L[Send Alert Email]
    K -->|No| M[Log Event]
    
    I --> N[Update Dashboard Metrics]
    I --> O[Generate Reports]
    
    L --> P[User Receives Alert]
    M --> Q[Event Logged]
    N --> R[Dashboard Updated]
    O --> S[Report Generated]
```

## 8. Error Handling and Circuit Breaker Pattern

```mermaid
graph LR
    subgraph "Service A"
        A1[Request Handler]
        A2[Circuit Breaker]
        A3[Fallback Handler]
    end
    
    subgraph "Service B"
        B1[Service B Instance 1]
        B2[Service B Instance 2]
        B3[Service B Instance 3]
    end
    
    A1 --> A2
    A2 --> B1
    A2 --> B2
    A2 --> B3
    
    B1 -.->|Failure| A2
    B2 -.->|Failure| A2
    B3 -.->|Failure| A2
    
    A2 -->|Circuit Open| A3
    A3 --> A1
```

These diagrams provide a comprehensive visual representation of the Inventory Management System's microservices architecture, showing the relationships between services, data flow, security measures, and deployment strategy. 
# Architecture Documentation - Payment Orchestration System

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                            │
│  (Web Browser, Mobile App, Postman, cURL, External Systems)    │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP/REST
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      CONTROLLER LAYER                           │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │           PaymentController (REST API)                   │  │
│  │  • POST   /api/payments                                  │  │
│  │  • GET    /api/payments/{id}                             │  │
│  │  • GET    /api/payments/merchant/{merchantId}            │  │
│  │  • GET    /api/payments/{id}/status                      │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         GlobalExceptionHandler                           │  │
│  │  • Validation errors (400)                               │  │
│  │  • Runtime errors (500)                                  │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                       SERVICE LAYER                             │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              PaymentService                              │  │
│  │  • Create payment                                        │  │
│  │  • Fetch payment                                         │  │
│  │  • Get payment status                                    │  │
│  │  • Coordinate with other services                        │  │
│  └────────────┬─────────────────────────────────────────────┘  │
│               │                                                 │
│  ┌────────────▼─────────────────────────────────────────────┐  │
│  │         OrchestrationEngine                              │  │
│  │  • Process payment                                       │  │
│  │  • Retry logic (max 3 attempts)                          │  │
│  │  • Exponential backoff                                   │  │
│  │  • Provider failover                                     │  │
│  │  • Status management                                     │  │
│  └────────────┬─────────────────────────────────────────────┘  │
│               │                                                 │
│  ┌────────────▼─────────────────────────────────────────────┐  │
│  │            RoutingEngine                                 │  │
│  │  • Route by payment method                               │  │
│  │    - CARD → Provider A                                   │  │
│  │    - UPI  → Provider B                                   │  │
│  │  • Get fallback provider                                 │  │
│  └────────────┬─────────────────────────────────────────────┘  │
│               │                                                 │
│  ┌────────────▼─────────────────────────────────────────────┐  │
│  │         IdempotencyService                               │  │
│  │  • Generate idempotency key                              │  │
│  │  • Check for duplicates                                  │  │
│  │  • Store payment mapping                                 │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      PROVIDER LAYER                             │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │           ProviderFactory                                │  │
│  │  • Get provider by name                                  │  │
│  │  • Manage provider instances                             │  │
│  └────────────┬─────────────────────────────────────────────┘  │
│               │                                                 │
│  ┌────────────▼─────────────────────────────────────────────┐  │
│  │      PaymentProvider (Interface)                         │  │
│  │  • processPayment(Payment)                               │  │
│  │  • getProviderName()                                     │  │
│  └────────────┬─────────────────────────────────────────────┘  │
│               │                                                 │
│       ┌───────┴────────┐                                        │
│       ▼                ▼                                        │
│  ┌─────────┐      ┌─────────┐                                  │
│  │Provider │      │Provider │                                  │
│  │    A    │      │    B    │                                  │
│  │         │      │         │                                  │
│  │ 80%     │      │ 85%     │                                  │
│  │ Success │      │ Success │                                  │
│  └─────────┘      └─────────┘                                  │
└─────────────────────────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                            │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         PaymentRepository (JPA)                          │  │
│  │  • save(Payment)                                         │  │
│  │  • findById(String)                                      │  │
│  │  • findByMerchantId(String)                              │  │
│  │  • findByStatus(PaymentStatus)                           │  │
│  └────────────┬─────────────────────────────────────────────┘  │
│               │                                                 │
│  ┌────────────▼─────────────────────────────────────────────┐  │
│  │              H2 Database (In-Memory)                     │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │              PAYMENTS Table                        │  │  │
│  │  │  • id (UUID, PK)                                   │  │  │
│  │  │  • merchant_id                                     │  │  │
│  │  │  • amount                                          │  │  │
│  │  │  • currency                                        │  │  │
│  │  │  • status                                          │  │  │
│  │  │  • payment_method                                  │  │  │
│  │  │  • provider                                        │  │  │
│  │  │  • provider_transaction_id                         │  │  │
│  │  │  • failure_reason                                  │  │  │
│  │  │  • retry_count                                     │  │  │
│  │  │  • created_at                                      │  │  │
│  │  │  • updated_at                                      │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                   IDEMPOTENCY STORE                             │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         In-Memory Map (ConcurrentHashMap)                │  │
│  │  Key: merchantId:amount:currency                         │  │
│  │  Value: paymentId                                        │  │
│  │                                                          │  │
│  │  Production: Redis/Distributed Cache                     │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Component Interaction Flow

### 1. Create Payment Flow

```
Client
  │
  │ POST /api/payments
  ▼
PaymentController
  │
  │ createPayment(request)
  ▼
PaymentService
  │
  ├─► IdempotencyService.generateKey()
  │   └─► Check if payment exists
  │       ├─► If exists: Return existing payment
  │       └─► If not: Continue
  │
  ├─► RoutingEngine.routePayment()
  │   └─► Select provider based on payment method
  │
  ├─► Create Payment entity
  │
  ├─► PaymentRepository.save()
  │   └─► Save to database (status: PENDING)
  │
  ├─► IdempotencyService.storePaymentId()
  │   └─► Store idempotency mapping
  │
  └─► OrchestrationEngine.processPayment()
      │
      │ Update status to PROCESSING
      ▼
      ProviderFactory.getProvider()
      │
      ▼
      Provider.processPayment()
      │
      ├─► Success
      │   ├─► Update status to SUCCESS
      │   ├─► Store transaction ID
      │   └─► Return response
      │
      └─► Failure
          ├─► Retry (attempt 1)
          │   └─► Exponential backoff
          ├─► Retry (attempt 2)
          │   └─► Switch to fallback provider
          ├─► Retry (attempt 3)
          │   └─► Final attempt
          └─► All failed
              ├─► Update status to FAILED
              ├─► Store failure reason
              └─► Return response
```

---

## Data Flow Diagram

```
┌──────────┐
│  Client  │
└────┬─────┘
     │
     │ 1. Payment Request
     ▼
┌─────────────────┐
│   Controller    │
└────┬────────────┘
     │
     │ 2. Validate & Route
     ▼
┌─────────────────┐      ┌──────────────────┐
│     Service     │─────►│  Idempotency     │
└────┬────────────┘      │     Check        │
     │                   └──────────────────┘
     │ 3. Process
     ▼
┌─────────────────┐      ┌──────────────────┐
│  Orchestration  │─────►│  Routing Engine  │
│     Engine      │      │  (Select Provider)│
└────┬────────────┘      └──────────────────┘
     │
     │ 4. Execute
     ▼
┌─────────────────┐
│    Provider     │
│    (A or B)     │
└────┬────────────┘
     │
     │ 5. Store Result
     ▼
┌─────────────────┐
│    Database     │
└─────────────────┘
```

---

## Retry & Failover Mechanism

```
Payment Request
      │
      ▼
┌─────────────────┐
│  Attempt 1      │
│  Provider A     │
└────┬────────────┘
     │
     ├─► Success ──────────────────────► Return SUCCESS
     │
     └─► Failure
         │
         │ Wait 1 second
         ▼
    ┌─────────────────┐
    │  Attempt 2      │
    │  Provider A     │
    └────┬────────────┘
         │
         ├─► Success ──────────────────► Return SUCCESS
         │
         └─► Failure
             │
             │ Switch to Provider B
             │ Wait 2 seconds
             ▼
        ┌─────────────────┐
        │  Attempt 3      │
        │  Provider B     │
        └────┬────────────┘
             │
             ├─► Success ──────────────► Return SUCCESS
             │
             └─► Failure ──────────────► Return FAILED
```

---

## State Diagram - Payment Status

```
    ┌─────────┐
    │ PENDING │
    └────┬────┘
         │
         │ Start processing
         ▼
    ┌────────────┐
    │ PROCESSING │
    └────┬───────┘
         │
         ├──────────────┬──────────────┐
         │              │              │
         ▼              ▼              ▼
    ┌─────────┐   ┌─────────┐   ┌───────────┐
    │ SUCCESS │   │ FAILED  │   │ CANCELLED │
    └─────────┘   └─────────┘   └───────────┘
```

---

## Routing Logic

```
Payment Request
      │
      ▼
┌──────────────────┐
│ Payment Method?  │
└────┬─────────────┘
     │
     ├─► CARD ──────────────► Provider A
     │
     └─► UPI ───────────────► Provider B
```

---

## Idempotency Flow

```
Request 1
      │
      ▼
┌──────────────────────┐
│ Generate Key         │
│ merchant:amount:curr │
└────┬─────────────────┘
     │
     ▼
┌──────────────────────┐
│ Check if exists?     │
└────┬─────────────────┘
     │
     ├─► No ──────────────► Process Payment
     │                      │
     │                      ▼
     │                  Store mapping
     │                      │
     │                      ▼
     │                  Return Payment
     │
     └─► Yes ─────────────► Return Existing Payment
                            (No processing)
```

---

## Database Schema

```sql
CREATE TABLE PAYMENTS (
    id                      VARCHAR(255) PRIMARY KEY,
    merchant_id             VARCHAR(255) NOT NULL,
    amount                  DECIMAL(19,2) NOT NULL,
    currency                VARCHAR(3) NOT NULL,
    status                  VARCHAR(20) NOT NULL,
    payment_method          VARCHAR(20) NOT NULL,
    provider                VARCHAR(50) NOT NULL,
    provider_transaction_id VARCHAR(255),
    card_number             VARCHAR(20),
    upi_id                  VARCHAR(100),
    failure_reason          VARCHAR(500),
    retry_count             INTEGER,
    created_at              TIMESTAMP NOT NULL,
    updated_at              TIMESTAMP NOT NULL
);

-- Indexes for performance
CREATE INDEX idx_merchant_id ON PAYMENTS(merchant_id);
CREATE INDEX idx_status ON PAYMENTS(status);
CREATE INDEX idx_created_at ON PAYMENTS(created_at);
```

---

## Technology Stack Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Application Layer                    │
│  ┌───────────────────────────────────────────────────┐  │
│  │           Spring Boot 3.2.0                       │  │
│  │  • Auto-configuration                             │  │
│  │  • Embedded Tomcat                                │  │
│  │  • Dependency Injection                           │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                          │
┌─────────────────────────┼─────────────────────────────┐
│                         │                             │
│  ┌──────────────────────▼──────────────────────────┐  │
│  │         Spring Web MVC                          │  │
│  │  • REST Controllers                             │  │
│  │  • Request Mapping                              │  │
│  │  • Exception Handling                           │  │
│  └─────────────────────────────────────────────────┘  │
│                                                        │
│  ┌─────────────────────────────────────────────────┐  │
│  │         Spring Data JPA                         │  │
│  │  • Repository Pattern                           │  │
│  │  • Entity Management                            │  │
│  │  • Query Methods                                │  │
│  └─────────────────────────────────────────────────┘  │
│                                                        │
│  ┌─────────────────────────────────────────────────┐  │
│  │         Jakarta Validation                      │  │
│  │  • Input Validation                             │  │
│  │  • Constraint Annotations                       │  │
│  └─────────────────────────────────────────────────┘  │
│                                                        │
│  ┌─────────────────────────────────────────────────┐  │
│  │         Lombok                                  │  │
│  │  • Boilerplate Reduction                        │  │
│  │  • Annotations (@Data, @Builder, etc.)          │  │
│  └─────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
                          │
┌─────────────────────────▼─────────────────────────────┐
│                  Persistence Layer                     │
│  ┌─────────────────────────────────────────────────┐  │
│  │         Hibernate (JPA Implementation)          │  │
│  │  • ORM                                          │  │
│  │  • Transaction Management                       │  │
│  └─────────────────────────────────────────────────┘  │
│                                                        │
│  ┌─────────────────────────────────────────────────┐  │
│  │         H2 Database                             │  │
│  │  • In-Memory Database                           │  │
│  │  • Development/Testing                          │  │
│  └─────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
```

---

## Deployment Architecture (Production)

```
┌─────────────────────────────────────────────────────────┐
│                    Load Balancer                        │
│                   (AWS ALB / Nginx)                     │
└────────────┬────────────────────────────┬───────────────┘
             │                            │
    ┌────────▼────────┐          ┌───────▼────────┐
    │   Instance 1    │          │   Instance 2   │
    │  Spring Boot    │          │  Spring Boot   │
    │  Application    │          │  Application   │
    └────────┬────────┘          └───────┬────────┘
             │                            │
             └────────────┬───────────────┘
                          │
         ┌────────────────┼────────────────┐
         │                │                │
    ┌────▼─────┐    ┌────▼─────┐    ┌────▼─────┐
    │PostgreSQL│    │  Redis   │    │  Logs    │
    │ Database │    │  Cache   │    │(CloudWatch)│
    └──────────┘    └──────────┘    └──────────┘
```

---

## Security Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Security Layers                      │
│                                                         │
│  ┌───────────────────────────────────────────────────┐ │
│  │  1. API Gateway / Load Balancer                   │ │
│  │     • SSL/TLS Termination                         │ │
│  │     • Rate Limiting                               │ │
│  │     • DDoS Protection                             │ │
│  └───────────────────────────────────────────────────┘ │
│                                                         │
│  ┌───────────────────────────────────────────────────┐ │
│  │  2. Authentication & Authorization                │ │
│  │     • OAuth2 / JWT                                │ │
│  │     • API Keys                                    │ │
│  │     • Role-Based Access Control                   │ │
│  └───────────────────────────────────────────────────┘ │
│                                                         │
│  ┌───────────────────────────────────────────────────┐ │
│  │  3. Input Validation                              │ │
│  │     • Jakarta Validation                          │ │
│  │     • SQL Injection Prevention (JPA)              │ │
│  │     • XSS Prevention                              │ │
│  └───────────────────────────────────────────────────┘ │
│                                                         │
│  ┌───────────────────────────────────────────────────┐ │
│  │  4. Data Encryption                               │ │
│  │     • Data at Rest (Database Encryption)          │ │
│  │     • Data in Transit (HTTPS)                     │ │
│  │     • Sensitive Field Encryption                  │ │
│  └───────────────────────────────────────────────────┘ │
│                                                         │
│  ┌───────────────────────────────────────────────────┐ │
│  │  5. Audit Logging                                 │ │
│  │     • All API Calls                               │ │
│  │     • Payment Transactions                        │ │
│  │     • Security Events                             │ │
│  └───────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

---

## Monitoring Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  Application Metrics                    │
│  ┌───────────────────────────────────────────────────┐  │
│  │  Spring Boot Actuator                             │  │
│  │  • Health Checks                                  │  │
│  │  • Metrics Endpoint                               │  │
│  │  • Info Endpoint                                  │  │
│  └────────────────────┬──────────────────────────────┘  │
└───────────────────────┼─────────────────────────────────┘
                        │
         ┌──────────────┼──────────────┐
         │              │              │
    ┌────▼─────┐   ┌───▼────┐   ┌────▼─────┐
    │Prometheus│   │Grafana │   │  Logs    │
    │ Metrics  │   │Dashboard│   │(ELK Stack)│
    └──────────┘   └────────┘   └──────────┘
```

---

## Key Design Patterns Used

1. **Layered Architecture**
   - Separation of concerns
   - Controller → Service → Repository

2. **Strategy Pattern**
   - PaymentProvider interface
   - Multiple provider implementations

3. **Factory Pattern**
   - ProviderFactory for provider selection

4. **Repository Pattern**
   - PaymentRepository for data access

5. **DTO Pattern**
   - CreatePaymentRequest
   - PaymentResponse

6. **Singleton Pattern**
   - Spring-managed beans

---

## Scalability Considerations

1. **Horizontal Scaling**
   - Stateless application design
   - Multiple instances behind load balancer

2. **Database Optimization**
   - Indexes on frequently queried fields
   - Connection pooling

3. **Caching**
   - Redis for idempotency
   - Provider configuration caching

4. **Async Processing**
   - Webhook notifications
   - Background jobs

---

This architecture provides a solid foundation for a production-ready payment orchestration system with room for growth and enhancement.

# Payment Orchestration System - Detailed Documentation

## Table of Contents
1. [System Overview](#system-overview)
2. [Architecture Details](#architecture-details)
3. [Component Documentation](#component-documentation)
4. [API Documentation](#api-documentation)
5. [Test Cases](#test-cases)
6. [Deployment Guide](#deployment-guide)

## System Overview

This payment orchestration system is a simplified implementation inspired by platforms like Yuno. It provides a comprehensive backend solution for processing payments through multiple providers with intelligent routing, retry mechanisms, and failover capabilities.

### Key Features
- **Multi-provider Support**: Integrate with multiple payment providers (Provider A & B)
- **Smart Routing**: Route payments based on payment method and business rules
- **Retry Logic**: Automatic retry with exponential backoff
- **Failover**: Automatic provider switching on failure
- **Idempotency**: Prevent duplicate payment processing
- **Status Tracking**: Real-time payment status monitoring

## Architecture Details

### Layered Architecture

```
┌─────────────────────────────────────────┐
│         Client Applications             │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│      Controller Layer (REST API)        │
│  - PaymentController                    │
│  - Exception Handling                   │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│         Service Layer                   │
│  - PaymentService                       │
│  - OrchestrationEngine                  │
│  - RoutingEngine                        │
│  - IdempotencyService                   │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│      Provider Connectors                │
│  - PaymentProvider (Interface)          │
│  - ProviderA                            │
│  - ProviderB                            │
│  - ProviderFactory                      │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│      Persistence Layer                  │
│  - PaymentRepository                    │
│  - H2 Database                          │
│  - Idempotency Store                    │
└─────────────────────────────────────────┘
```

## Component Documentation

### 1. Controller Layer

#### PaymentController
Handles HTTP requests and responses for payment operations.

**Endpoints:**
- `POST /api/payments` - Create new payment
- `GET /api/payments/{id}` - Get payment by ID
- `GET /api/payments/merchant/{merchantId}` - Get all payments for merchant
- `GET /api/payments/{id}/status` - Get payment status

### 2. Service Layer

#### PaymentService
Main service orchestrating payment operations.

**Responsibilities:**
- Payment creation and validation
- Idempotency checking
- Coordination with routing and orchestration engines
- Payment retrieval and status tracking

#### OrchestrationEngine
Handles payment processing with retry and failover logic.

**Key Features:**
- Configurable retry attempts (default: 3)
- Exponential backoff delay
- Automatic provider failover
- Payment status management

**Configuration:**
```yaml
payment:
  retry:
    max-attempts: 3
    backoff-delay: 1000  # milliseconds
```

#### RoutingEngine
Routes payments to appropriate providers based on business rules.

**Routing Rules:**
- CARD payments → Provider A
- UPI payments → Provider B

**Failover Logic:**
- Provider A ↔ Provider B (bidirectional)

#### IdempotencyService
Prevents duplicate payment processing.

**Implementation:**
- In-memory store (development)
- Redis recommended for production
- Key format: `{merchantId}:{amount}:{currency}`

### 3. Provider Layer

#### PaymentProvider Interface
```java
public interface PaymentProvider {
    String processPayment(Payment payment);
    String getProviderName();
}
```

#### ProviderA & ProviderB
Simulated payment provider implementations.

**Characteristics:**
- Provider A: 80% success rate
- Provider B: 85% success rate
- Simulated network delay: 100ms

### 4. Data Models

#### Payment Entity
```java
@Entity
public class Payment {
    private String id;              // UUID
    private String merchantId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private String provider;
    private String providerTransactionId;
    private String failureReason;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### Payment Status Flow
```
PENDING → PROCESSING → SUCCESS
                    ↓
                  FAILED
```

## API Documentation

### 1. Create Payment

**Endpoint:** `POST /api/payments`

**Request Body:**
```json
{
  "merchantId": "merchant123",
  "amount": 100.00,
  "currency": "USD",
  "paymentMethod": "CARD",
  "cardNumber": "4111111111111111"
}
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "merchantId": "merchant123",
  "amount": 100.00,
  "currency": "USD",
  "status": "SUCCESS",
  "paymentMethod": "CARD",
  "provider": "PROVIDER_A",
  "providerTransactionId": "PA-12345-67890",
  "retryCount": 0,
  "createdAt": "2026-05-28T10:30:00",
  "updatedAt": "2026-05-28T10:30:01"
}
```

**Validation Rules:**
- merchantId: Required, not blank
- amount: Required, must be positive
- currency: Required, not blank
- paymentMethod: Required (CARD or UPI)
- cardNumber: Required for CARD payments
- upiId: Required for UPI payments

### 2. Get Payment

**Endpoint:** `GET /api/payments/{paymentId}`

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "merchantId": "merchant123",
  "amount": 100.00,
  "currency": "USD",
  "status": "SUCCESS",
  "paymentMethod": "CARD",
  "provider": "PROVIDER_A",
  "providerTransactionId": "PA-12345-67890",
  "retryCount": 0,
  "createdAt": "2026-05-28T10:30:00",
  "updatedAt": "2026-05-28T10:30:01"
}
```

### 3. Get Payment Status

**Endpoint:** `GET /api/payments/{paymentId}/status`

**Response (200 OK):**
```
SUCCESS
```

## Test Cases

### Positive Test Scenarios

#### 1. Successful CARD Payment
**Given:** Valid CARD payment request  
**When:** Payment is created  
**Then:** Payment is routed to Provider A and processed successfully

#### 2. Successful UPI Payment
**Given:** Valid UPI payment request  
**When:** Payment is created  
**Then:** Payment is routed to Provider B and processed successfully

#### 3. Idempotency Check
**Given:** Duplicate payment request  
**When:** Same payment is submitted twice  
**Then:** Second request returns existing payment without processing

#### 4. Successful Retry
**Given:** Provider A fails initially  
**When:** Retry is triggered  
**Then:** Payment succeeds on retry with Provider B

### Negative Test Scenarios

#### 1. Invalid Payment Request
**Given:** Missing required fields  
**When:** Payment creation is attempted  
**Then:** 400 Bad Request with validation errors

#### 2. Payment Not Found
**Given:** Invalid payment ID  
**When:** Payment retrieval is attempted  
**Then:** 404 Not Found error

#### 3. All Retries Failed
**Given:** All providers fail  
**When:** Max retry attempts reached  
**Then:** Payment status is FAILED with failure reason

#### 4. Negative Amount
**Given:** Payment with negative amount  
**When:** Payment creation is attempted  
**Then:** 400 Bad Request with validation error

### Test Coverage

- **Unit Tests**: Service layer, routing engine, idempotency service
- **Integration Tests**: Controller layer with MockMvc
- **Provider Tests**: Provider A & B implementations

## Deployment Guide

### Local Development

1. **Prerequisites**
   ```bash
   Java 17+
   Maven 3.6+
   ```

2. **Build**
   ```bash
   mvn clean install
   ```

3. **Run**
   ```bash
   mvn spring-boot:run
   ```

4. **Access**
   - API: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console

### Production Deployment

#### 1. Database Configuration
Replace H2 with production database (PostgreSQL/MySQL):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/paymentdb
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate
```

#### 2. Redis Configuration
Configure Redis for idempotency:

```yaml
spring:
  redis:
    host: ${REDIS_HOST}
    port: ${REDIS_PORT}
    password: ${REDIS_PASSWORD}
```

#### 3. Environment Variables
```bash
DB_USERNAME=payment_user
DB_PASSWORD=secure_password
REDIS_HOST=redis.example.com
REDIS_PORT=6379
REDIS_PASSWORD=redis_password
```

#### 4. Build Docker Image
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/payment-orchestration-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

#### 5. Deploy to Kubernetes
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: payment-orchestration
spec:
  replicas: 3
  selector:
    matchLabels:
      app: payment-orchestration
  template:
    metadata:
      labels:
        app: payment-orchestration
    spec:
      containers:
      - name: payment-orchestration
        image: payment-orchestration:1.0.0
        ports:
        - containerPort: 8080
```

## Monitoring & Logging

### Logging Configuration
```yaml
logging:
  level:
    com.payment: INFO
    org.springframework: WARN
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### Key Metrics to Monitor
- Payment success rate
- Average processing time
- Provider failure rates
- Retry counts
- Idempotency hit rate

## Security Considerations

1. **API Authentication**: Implement OAuth2/JWT
2. **Data Encryption**: Encrypt sensitive payment data
3. **PCI Compliance**: Follow PCI-DSS standards
4. **Rate Limiting**: Prevent abuse
5. **Audit Logging**: Track all payment operations

## Performance Optimization

1. **Database Indexing**: Index on merchantId, status, createdAt
2. **Connection Pooling**: Configure HikariCP
3. **Caching**: Cache provider configurations
4. **Async Processing**: Use async for non-critical operations
5. **Load Balancing**: Distribute traffic across instances

## Troubleshooting

### Common Issues

1. **Payment Stuck in PROCESSING**
   - Check provider connectivity
   - Review retry configuration
   - Check database transactions

2. **High Failure Rate**
   - Monitor provider health
   - Review routing logic
   - Check network connectivity

3. **Idempotency Issues**
   - Verify Redis connectivity
   - Check key generation logic
   - Review TTL settings

## Support & Maintenance

- Review logs regularly
- Monitor payment metrics
- Update provider configurations
- Perform regular security audits
- Keep dependencies updated

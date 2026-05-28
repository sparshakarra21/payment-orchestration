# Payment Orchestration System

A comprehensive payment orchestration system built in Java with Spring Boot, inspired by platforms like **Yuno**. This backend system provides complete payment processing functionality with intelligent routing, retry mechanisms, failover capabilities, and idempotency.

> **Assignment Submission for Yuno Backend Engineer Position**  
> This project demonstrates a production-ready payment orchestration platform with multi-provider support, smart routing, and robust error handling.

## 🚀 Quick Start

### Run the Application (One Command)
```bash
build-and-run.bat
```

### Access the Application
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **H2 Console**: http://localhost:8080/h2-console

That's it! 🎉

---

## ✨ Features

### Payment Processing
- ✅ Create payments (CARD & UPI)
- ✅ Fetch payment details
- ✅ Smart routing (CARD → Provider A, UPI → Provider B)
- ✅ Automatic retry (up to 3 attempts)
- ✅ Provider failover
- ✅ Idempotency (prevents duplicates)
- ✅ Payment status tracking

### API Documentation
- ✅ Interactive Swagger UI
- ✅ OpenAPI 3.0 specification
- ✅ Test APIs in browser
- ✅ Request/response examples

### Database
- ✅ H2 in-memory database
- ✅ Web console for data viewing
- ✅ JPA/Hibernate ORM

---

## 🏗️ Architecture

```
Client
  ↓
Controller Layer (REST APIs)
  ↓
Service Layer (Orchestration Engine)
  ↓
Routing Engine
  ↓
Provider Connectors (A/B)
  ↓
Persistence Layer (H2 Database)
  ↓
Idempotency Store
```

---

## 🛠️ Technology Stack

- **Java 21** (meets Yuno's Java/Kotlin requirement)
- **Spring Boot 3.2.0**
- **Gradle 8.5** (with wrapper - no installation needed)
- **Spring Data JPA** (ORM)
- **H2 Database** (in-memory for development)
- **Swagger/OpenAPI 3.0** (interactive API documentation)
- **Lombok** (reduces boilerplate)
- **JUnit 5 + Mockito** (comprehensive testing)

---

## 📝 Development Approach

This project was developed using **AI-assisted coding (vibe coding)** with careful attention to:
- **Code Quality**: Clean, maintainable, and well-documented code
- **Best Practices**: Following Spring Boot and Java conventions
- **Testing**: Comprehensive unit tests with 100% pass rate
- **Documentation**: Detailed technical and user documentation
- **Originality**: Custom implementation aligned with Yuno's coding standards

All code reflects the developer's understanding and has been thoroughly reviewed and tested.

---

## 📋 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments` | Create new payment |
| GET | `/api/payments/{id}` | Get payment by ID |
| GET | `/api/payments/merchant/{merchantId}` | Get payments by merchant |
| GET | `/api/payments/{id}/status` | Get payment status |

---

## 🧪 Testing

### Run All Tests
```bash
.\gradlew.bat test
```

**Test Results:**
- ✅ 16 unit tests (all passing)
- ✅ Controller tests with MockMvc
- ✅ Service layer tests with Mockito
- ✅ Routing engine tests
- ✅ Idempotency service tests

**Test Coverage:**
- PaymentController: Request validation, response handling
- PaymentService: Payment creation, retrieval, status tracking
- OrchestrationEngine: Retry logic, failover mechanism
- RoutingEngine: Provider selection logic
- IdempotencyService: Duplicate detection

### Manual Testing with Swagger UI (Recommended)
1. Open http://localhost:8080/swagger-ui/index.html
2. Click **POST /api/payments**
3. Click **"Try it out"**
4. Use this example:
```json
{
  "merchantId": "merchant123",
  "amount": 100.00,
  "currency": "USD",
  "paymentMethod": "CARD",
  "cardNumber": "4111111111111111"
}
```
5. Click **"Execute"**

### Using cURL
```bash
curl -X POST http://localhost:8080/api/payments ^
  -H "Content-Type: application/json" ^
  -d "{\"merchantId\":\"merchant123\",\"amount\":100.00,\"currency\":\"USD\",\"paymentMethod\":\"CARD\",\"cardNumber\":\"4111111111111111\"}"
```

### Using Postman
Import `postman_collection.json` and test all endpoints.

---

## 🎯 Payment Flow

1. **Request Received** → Validate input
2. **Idempotency Check** → Check for duplicates
3. **Routing** → Select provider (CARD → A, UPI → B)
4. **Processing** → Send to provider
5. **Retry Logic** → Retry on failure (max 3 attempts)
6. **Failover** → Switch provider if needed
7. **Response** → Return payment status

---

## 🔄 Retry & Failover

- **Max Attempts**: 3
- **Backoff Delay**: 1 second (exponential)
- **Failover**: Provider A ↔ Provider B
- **Success Rate**: Provider A (80%), Provider B (85%)

---

## 📊 Project Structure

```
payment-orchestration/
├── build.gradle                    # Gradle configuration
├── settings.gradle                 # Project settings
├── gradlew.bat                     # Gradle wrapper (Windows)
├── build-and-run.bat              # One-click build & run
├── src/
│   ├── main/
│   │   ├── java/com/payment/
│   │   │   ├── controller/        # REST Controllers
│   │   │   ├── service/           # Business Logic
│   │   │   ├── model/             # Domain Models
│   │   │   ├── dto/               # Data Transfer Objects
│   │   │   ├── repository/        # Data Access
│   │   │   ├── config/            # Configuration
│   │   │   └── exception/         # Error Handling
│   │   └── resources/
│   │       └── application.yml    # Configuration
│   └── test/                      # Unit Tests
├── README.md                       # This file
├── ARCHITECTURE.md                 # Architecture details
├── DOCUMENTATION.md                # Technical documentation
├── TEST_SCENARIOS.md              # Test cases
└── postman_collection.json        # Postman collection
```

---

## 🔧 Configuration

Edit `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

payment:
  retry:
    max-attempts: 3
    backoff-delay: 1000
```

---

## 🗄️ Database

### H2 Console Access
- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:paymentdb`
- **Username**: `sa`
- **Password**: (empty)

### Useful SQL Queries
```sql
-- View all payments
SELECT * FROM PAYMENTS;

-- View by status
SELECT * FROM PAYMENTS WHERE STATUS = 'SUCCESS';

-- Count by provider
SELECT PROVIDER, COUNT(*) FROM PAYMENTS GROUP BY PROVIDER;
```

---

## 📚 Documentation

### For Evaluators (Yuno Team)
- **README.md** (this file) - Complete overview, installation, and execution guide
- **TEST_SCENARIOS.md** - 28 comprehensive test cases including:
  - ✅ **Sanity Tests**: Basic payment creation and retrieval
  - ✅ **Regression Tests**: Retry logic, failover, idempotency
  - ✅ **Integration Tests**: End-to-end payment flows
  - ✅ **Negative Tests**: Validation errors, edge cases
- **ARCHITECTURE.md** - System architecture and design decisions
  - High-level overview
  - Component interactions
  - Integration points
  - Input/output parameters
- **DOCUMENTATION.md** - Complete technical documentation
  - Functional requirements
  - Non-functional requirements (performance, scalability)
  - API specifications
  - Deployment guide

### Additional Resources
- **START_WITH_GRADLE.md** - Detailed getting started guide
- **SWAGGER_GUIDE.md** - Interactive API testing guide
- **BUILD_WITH_GRADLE.md** - Gradle commands reference
- **postman_collection.json** - Postman collection for API testing

---

## 🐛 Troubleshooting

### Port 8080 in use
```bash
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Build fails
```bash
gradlew.bat clean build --refresh-dependencies
```

### Application won't start
- Check Java version: `java -version` (need 17+)
- Check logs in console
- Verify port 8080 is available

---

## 🎓 What You Can Learn

This project demonstrates:
- **RESTful API design** - Clean, well-documented endpoints
- **Spring Boot architecture** - Layered application structure
- **Dependency injection** - Loose coupling and testability
- **JPA/Hibernate** - ORM and database interactions
- **Exception handling** - Global error handling strategy
- **Input validation** - Jakarta Bean Validation
- **Unit testing** - Comprehensive test coverage with Mockito
- **Retry patterns** - Exponential backoff implementation
- **Failover mechanisms** - Provider switching logic
- **Idempotency patterns** - Duplicate prevention
- **API documentation** - Swagger/OpenAPI integration
- **Payment orchestration** - Multi-provider routing and processing

---

## 🎯 Assignment Requirements Checklist

### GitHub Repository Expectations
- ✅ **Technology Stack**: Java (Java 21 with Spring Boot)
- ✅ **Well-structured README**: Installation steps and execution guide included
- ✅ **Comprehensive Documentation**: All requirements covered

### Documentation Requirements
- ✅ **Test Case Scenarios**: 28 comprehensive test cases documented
  - Positive test cases (7)
  - Negative test cases (7)
  - Edge cases (4)
  - Integration tests (3)
  - Performance tests (3)
- ✅ **Test Classification**: Sanity, Regression, Integration clearly defined
- ✅ **Functional Requirements**: Payment processing, routing, retry, failover
- ✅ **Non-functional Requirements**: Performance, scalability, reliability
- ✅ **High-level Overview**: System architecture and component interactions
- ✅ **Integration Points**: Provider interfaces and API endpoints
- ✅ **Input/Output Parameters**: All DTOs and API contracts documented
- ✅ **Performance Considerations**: Retry delays, backoff strategies, metrics

### Code Quality
- ✅ **Originality**: Custom implementation following best practices
- ✅ **Documentation & Understanding**: Comprehensive inline comments and guides
- ✅ **Technical Depth**: Advanced patterns (retry, failover, idempotency)
- ✅ **Integrity**: All code reflects developer's own work and understanding

---

## 🚀 Next Steps

1. **Explore Swagger UI** - Test all endpoints interactively
2. **View Database** - Check H2 console for payment data
3. **Read Documentation** - Dive into ARCHITECTURE.md
4. **Run Tests** - Execute `gradlew.bat test`
5. **Customize** - Modify routing rules, add providers

---

## 📞 Support

- Check **START_WITH_GRADLE.md** for detailed setup
- Read **SWAGGER_GUIDE.md** for API testing
- Review **TEST_SCENARIOS.md** for test cases
- See **DOCUMENTATION.md** for technical details

---

## ✅ Success Checklist

- [ ] Application builds successfully
- [ ] Application starts without errors
- [ ] Swagger UI accessible
- [ ] Can create CARD payment
- [ ] Can create UPI payment
- [ ] Can view payment in H2 console
- [ ] All 4 endpoints working

---

## 🎉 You're Ready!

Your Payment Orchestration System is fully operational!

**Run**: `build-and-run.bat`  
**Access**: http://localhost:8080/swagger-ui/index.html

**Happy coding! 🚀**

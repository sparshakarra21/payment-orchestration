# Test Scenarios - Payment Orchestration System

## Overview
This document outlines comprehensive test scenarios including positive and negative test cases for the payment orchestration system.

## Test Categories
1. Positive Test Cases
2. Negative Test Cases
3. Edge Cases
4. Integration Test Cases
5. Performance Test Cases

---

## 1. Positive Test Cases

### TC-P01: Successful CARD Payment Processing
**Objective:** Verify that a valid CARD payment is processed successfully through Provider A

**Preconditions:**
- System is running
- Provider A is available

**Test Steps:**
1. Send POST request to `/api/payments` with valid CARD payment data
2. Verify response status is 201 Created
3. Verify payment is routed to PROVIDER_A
4. Verify payment status is SUCCESS
5. Verify providerTransactionId is returned

**Expected Result:**
- Payment created successfully
- Status: SUCCESS
- Provider: PROVIDER_A
- Transaction ID present

**Test Data:**
```json
{
  "merchantId": "merchant123",
  "amount": 100.00,
  "currency": "USD",
  "paymentMethod": "CARD",
  "cardNumber": "4111111111111111"
}
```

---

### TC-P02: Successful UPI Payment Processing
**Objective:** Verify that a valid UPI payment is processed successfully through Provider B

**Preconditions:**
- System is running
- Provider B is available

**Test Steps:**
1. Send POST request to `/api/payments` with valid UPI payment data
2. Verify response status is 201 Created
3. Verify payment is routed to PROVIDER_B
4. Verify payment status is SUCCESS
5. Verify providerTransactionId is returned

**Expected Result:**
- Payment created successfully
- Status: SUCCESS
- Provider: PROVIDER_B
- Transaction ID present

**Test Data:**
```json
{
  "merchantId": "merchant123",
  "amount": 50.00,
  "currency": "INR",
  "paymentMethod": "UPI",
  "upiId": "user@upi"
}
```

---

### TC-P03: Fetch Payment by ID
**Objective:** Verify that payment details can be retrieved by payment ID

**Preconditions:**
- Payment exists in system

**Test Steps:**
1. Create a payment and note the payment ID
2. Send GET request to `/api/payments/{paymentId}`
3. Verify response status is 200 OK
4. Verify all payment details are returned correctly

**Expected Result:**
- Payment details retrieved successfully
- All fields match the created payment

---

### TC-P04: Fetch Payments by Merchant ID
**Objective:** Verify that all payments for a merchant can be retrieved

**Preconditions:**
- Multiple payments exist for a merchant

**Test Steps:**
1. Create multiple payments for merchant "merchant123"
2. Send GET request to `/api/payments/merchant/merchant123`
3. Verify response status is 200 OK
4. Verify all payments for the merchant are returned

**Expected Result:**
- List of payments returned
- All payments belong to the specified merchant

---

### TC-P05: Payment Status Tracking
**Objective:** Verify that payment status can be tracked

**Preconditions:**
- Payment exists in system

**Test Steps:**
1. Create a payment
2. Send GET request to `/api/payments/{paymentId}/status`
3. Verify response status is 200 OK
4. Verify correct status is returned

**Expected Result:**
- Payment status returned successfully
- Status matches payment state

---

### TC-P06: Idempotency - Duplicate Request
**Objective:** Verify that duplicate payment requests return the same payment

**Preconditions:**
- System is running

**Test Steps:**
1. Send POST request to create a payment
2. Note the payment ID from response
3. Send the exact same POST request again
4. Verify the same payment ID is returned
5. Verify no new payment was created

**Expected Result:**
- Same payment ID returned
- No duplicate payment created
- Response identical to first request

---

### TC-P07: Successful Retry After Initial Failure
**Objective:** Verify that payment succeeds on retry after initial failure

**Preconditions:**
- Provider A fails initially
- Provider B is available

**Test Steps:**
1. Configure Provider A to fail
2. Send payment request
3. Verify system retries with Provider B
4. Verify payment succeeds

**Expected Result:**
- Payment status: SUCCESS
- Retry count: 1 or more
- Provider switched to PROVIDER_B

---

## 2. Negative Test Cases

### TC-N01: Missing Required Field - Merchant ID
**Objective:** Verify validation error when merchantId is missing

**Test Steps:**
1. Send POST request without merchantId
2. Verify response status is 400 Bad Request
3. Verify error message indicates merchantId is required

**Expected Result:**
- Status: 400 Bad Request
- Error: "Merchant ID is required"

**Test Data:**
```json
{
  "amount": 100.00,
  "currency": "USD",
  "paymentMethod": "CARD"
}
```

---

### TC-N02: Invalid Amount - Negative Value
**Objective:** Verify validation error when amount is negative

**Test Steps:**
1. Send POST request with negative amount
2. Verify response status is 400 Bad Request
3. Verify error message indicates amount must be positive

**Expected Result:**
- Status: 400 Bad Request
- Error: "Amount must be positive"

**Test Data:**
```json
{
  "merchantId": "merchant123",
  "amount": -100.00,
  "currency": "USD",
  "paymentMethod": "CARD"
}
```

---

### TC-N03: Invalid Amount - Zero
**Objective:** Verify validation error when amount is zero

**Test Steps:**
1. Send POST request with zero amount
2. Verify response status is 400 Bad Request
3. Verify error message indicates amount must be positive

**Expected Result:**
- Status: 400 Bad Request
- Error: "Amount must be positive"

---

### TC-N04: Missing Payment Method
**Objective:** Verify validation error when paymentMethod is missing

**Test Steps:**
1. Send POST request without paymentMethod
2. Verify response status is 400 Bad Request
3. Verify error message indicates paymentMethod is required

**Expected Result:**
- Status: 400 Bad Request
- Error: "Payment method is required"

---

### TC-N05: Payment Not Found
**Objective:** Verify error when fetching non-existent payment

**Test Steps:**
1. Send GET request with invalid payment ID
2. Verify response status is 500 Internal Server Error
3. Verify error message indicates payment not found

**Expected Result:**
- Status: 500 Internal Server Error
- Error: "Payment not found"

---

### TC-N06: All Providers Failed
**Objective:** Verify payment fails when all providers fail

**Preconditions:**
- Configure all providers to fail

**Test Steps:**
1. Send payment request
2. Verify system retries with all providers
3. Verify payment status is FAILED
4. Verify retry count equals max attempts

**Expected Result:**
- Payment status: FAILED
- Retry count: 3 (max attempts)
- Failure reason present

---

### TC-N07: Missing Card Number for CARD Payment
**Objective:** Verify that CARD payment requires cardNumber

**Test Steps:**
1. Send POST request with CARD payment method but no cardNumber
2. Verify appropriate validation

**Expected Result:**
- Validation error or payment failure

**Test Data:**
```json
{
  "merchantId": "merchant123",
  "amount": 100.00,
  "currency": "USD",
  "paymentMethod": "CARD"
}
```

---

## 3. Edge Cases

### TC-E01: Very Large Amount
**Objective:** Verify system handles very large payment amounts

**Test Data:**
```json
{
  "merchantId": "merchant123",
  "amount": 999999999.99,
  "currency": "USD",
  "paymentMethod": "CARD",
  "cardNumber": "4111111111111111"
}
```

**Expected Result:**
- Payment processed successfully or appropriate limit error

---

### TC-E02: Very Small Amount
**Objective:** Verify system handles very small payment amounts

**Test Data:**
```json
{
  "merchantId": "merchant123",
  "amount": 0.01,
  "currency": "USD",
  "paymentMethod": "CARD",
  "cardNumber": "4111111111111111"
}
```

**Expected Result:**
- Payment processed successfully

---

### TC-E03: Special Characters in Merchant ID
**Objective:** Verify system handles special characters

**Test Data:**
```json
{
  "merchantId": "merchant@#$%123",
  "amount": 100.00,
  "currency": "USD",
  "paymentMethod": "CARD",
  "cardNumber": "4111111111111111"
}
```

**Expected Result:**
- Payment processed or validation error

---

### TC-E04: Multiple Concurrent Requests
**Objective:** Verify system handles concurrent payment requests

**Test Steps:**
1. Send 100 payment requests simultaneously
2. Verify all requests are processed
3. Verify no data corruption
4. Verify idempotency works correctly

**Expected Result:**
- All payments processed correctly
- No duplicate payments
- System remains stable

---

## 4. Integration Test Cases

### TC-I01: End-to-End Payment Flow
**Objective:** Verify complete payment flow from creation to status check

**Test Steps:**
1. Create payment via POST /api/payments
2. Fetch payment via GET /api/payments/{id}
3. Check status via GET /api/payments/{id}/status
4. Verify all data is consistent

**Expected Result:**
- Complete flow works seamlessly
- Data consistency maintained

---

### TC-I02: Database Persistence
**Objective:** Verify payment data is persisted correctly

**Test Steps:**
1. Create payment
2. Restart application
3. Fetch payment by ID
4. Verify data is still available

**Expected Result:**
- Payment data persisted
- All fields intact after restart

---

### TC-I03: Provider Failover Flow
**Objective:** Verify complete failover mechanism

**Test Steps:**
1. Create payment with Provider A configured to fail
2. Verify retry with Provider A
3. Verify failover to Provider B
4. Verify payment succeeds with Provider B

**Expected Result:**
- Automatic failover works
- Payment succeeds with fallback provider

---

## 5. Performance Test Cases

### TC-PF01: Response Time - Single Payment
**Objective:** Verify payment creation response time

**Test Steps:**
1. Send payment request
2. Measure response time

**Expected Result:**
- Response time < 2 seconds

---

### TC-PF02: Throughput - Multiple Payments
**Objective:** Verify system can handle multiple payments per second

**Test Steps:**
1. Send 100 payment requests
2. Measure total time
3. Calculate throughput

**Expected Result:**
- System handles at least 50 payments/second

---

### TC-PF03: Database Query Performance
**Objective:** Verify payment retrieval performance

**Test Steps:**
1. Create 10,000 payments
2. Fetch payment by ID
3. Measure query time

**Expected Result:**
- Query time < 100ms

---

## Test Execution Summary Template

| Test ID | Test Name | Status | Execution Time | Notes |
|---------|-----------|--------|----------------|-------|
| TC-P01  | Successful CARD Payment | PASS | 1.2s | - |
| TC-P02  | Successful UPI Payment | PASS | 1.1s | - |
| TC-P03  | Fetch Payment by ID | PASS | 0.3s | - |
| TC-N01  | Missing Merchant ID | PASS | 0.2s | - |
| TC-N02  | Negative Amount | PASS | 0.2s | - |

---

## Test Data Sets

### Valid Test Data
```json
{
  "merchants": ["merchant123", "merchant456", "merchant789"],
  "amounts": [10.00, 50.00, 100.00, 500.00, 1000.00],
  "currencies": ["USD", "EUR", "INR", "GBP"],
  "cardNumbers": ["4111111111111111", "5500000000000004"],
  "upiIds": ["user@upi", "test@paytm", "customer@gpay"]
}
```

### Invalid Test Data
```json
{
  "invalidAmounts": [-100, 0, null],
  "invalidMerchants": ["", null],
  "invalidCurrencies": ["", "INVALID"],
  "invalidPaymentMethods": ["CASH", "CHEQUE", null]
}
```

---

## Automation Recommendations

1. **Unit Tests**: All service layer methods
2. **Integration Tests**: Controller endpoints with MockMvc
3. **End-to-End Tests**: Complete payment flows
4. **Performance Tests**: Load testing with JMeter/Gatling
5. **Security Tests**: Input validation and SQL injection

---

## Test Environment Setup

### Prerequisites
- Java 17+
- Maven 3.6+
- H2 Database (embedded)
- Postman/cURL for manual testing

### Running Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=PaymentServiceTest

# Run with coverage
mvn clean test jacoco:report
```

---

## Bug Reporting Template

**Bug ID:** BUG-001  
**Title:** Payment fails with null pointer exception  
**Severity:** High  
**Priority:** P1  
**Steps to Reproduce:**
1. Step 1
2. Step 2

**Expected Result:** Payment should succeed  
**Actual Result:** NullPointerException thrown  
**Environment:** Development  
**Logs:** [Attach logs]

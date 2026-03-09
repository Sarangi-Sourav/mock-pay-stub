# 💳 Payment Gateway Integration Service

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Razorpay](https://img.shields.io/badge/Razorpay-Integrated-blue.svg)](https://razorpay.com/)


A robust, modular, and scalable Payment Gateway Integration Service built with **Spring Boot**. This service is designed to handle multiple payment gateways (Razorpay, Stripe, PayPal) through a unified API, providing a seamless checkout experience.

---

## 🚀 Features

-   **Unified API Interface**: Single set of endpoints to interact with multiple payment providers.
-   **Modular Architecture**: Strategy pattern implementation allows easy addition of new gateways (Stripe, PayPal) without modifying core logic.
-   **Secure Transactions**: Implements HMAC signature verification for all payment callbacks and webhooks.
-   **Database Persistence**: Tracks all transaction states (Created, Success, Failed, Refunded) in MySQL.
-   **Frontend Integration**: Includes a responsive, modern checkout UI for testing and demonstration.
-   **Refund Handling**: Built-in support for processing refunds programmatically.

---

## 🛠️ Tech Stack

-   **Backend**: Java 21, Spring Boot 3.x
-   **Database**: MySQL 8.0 (JPA/Hibernate)
-   **Payment Gateways**: Razorpay (Implemented), Stripe (Planned), PayPal (Planned)
-   **Build Tool**: Maven
-   **Utilities**: Lombok, Validation API, SLF4J

---

## 📂 Project Structure

```
com.sv.payment
├── config          # Configuration classes (Razorpay, CORS, etc.)
├── controller      # REST Controllers for API endpoints
├── dto             # Data Transfer Objects (Requests/Responses)
├── entity          # JPA Entities (PaymentTransaction)
├── exception       # Custom Exception Handling
├── gateway         # Gateway Adapter Implementations (Strategy Pattern)
├── models          # Domain Models (Enums, POJOs)
├── repository      # Spring Data JPA Repositories
└── services        # Business Logic & Gateway Factory
```

---

## ⚙️ Configuration

### Prerequisites
1.  **Java 21** installed.
2.  **MySQL** server running locally or remotely.
3.  **Razorpay Account** (Test mode) for API keys.

### Environment Variables
Configure the following in your IDE or `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/payment_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

payment:
  razorpay:
    key-id: ${RAZORPAY_KEY_ID}
    key-secret: ${RAZORPAY_KEY_SECRET}
    webhook-secret: ${RAZORPAY_WEBHOOK_SECRET}
```

---

## 🔌 API Endpoints

### 1. Initiate Payment
Creates an order on the selected gateway.

-   **URL**: `/api/v1/payments/initiate`
-   **Method**: `POST`
-   **Body**:
    ```json
    {
      "amount": 50000,
      "currency": "INR",
      "email": "user@example.com",
      "gateway": "RAZORPAY",
      "description": "Order #1234"
    }
    ```

### 2. Confirm Payment
Verifies the payment signature after frontend success.

-   **URL**: `/api/v1/payments/confirm`
-   **Method**: `POST`
-   **Body**:
    ```json
    {
      "gateway": "RAZORPAY",
      "gatewayOrderId": "order_N7...",
      "gatewayPaymentId": "pay_N7...",
      "signature": "e3b0c44..."
    }
    ```

### 3. Refund Payment
Initiates a refund for a successful transaction.

-   **URL**: `/api/v1/payments/refund`
-   **Method**: `POST`
-   **Body**:
    ```json
    {
      "gateway": "RAZORPAY",
      "gatewayPaymentId": "pay_N7...",
      "amount": 50000,
      "reason": "Customer request"
    }
    ```

---

## 🖥️ Frontend Demo

A beautiful, dark-themed checkout UI is included for testing.

1.  Start the application.
2.  Navigate to: `http://localhost:63342/payment/static/payment_ui.html`
3.  Fill in the details and click **Pay**.

*(Note: Ensure you are using Razorpay Test Keys to avoid actual charges)*

---

## 🏗️ Architecture Highlights

### Strategy Pattern
The `PaymentGatewayProvider` interface defines the contract. `RazorpayGatewayAdapter` implements this contract. The `PaymentGatewayFactory` selects the correct implementation at runtime based on the `GatewayType` enum.

### Transaction Management
All payment attempts are logged in the `payment_transactions` table. The status is updated atomically upon verification, ensuring data consistency.

---

## 🔮 Future Roadmap

-   [ ] **Stripe Integration**: Add `StripeGatewayAdapter`.
-   [ ] **PayPal Integration**: Add `PayPalGatewayAdapter`.
-   [ ] **Webhook Handling**: Robust webhook listeners for async status updates.
-   [ ] **Docker Support**: Containerize the application for easy deployment.

---

## 🤝 Contributing

Contributions are welcome! Please fork the repository and submit a Pull Request.

1.  Fork the Project
2.  Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3.  Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4.  Push to the Branch (`git push origin feature/AmazingFeature`)
5.  Open a Pull Request

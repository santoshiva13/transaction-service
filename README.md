# Transaction Service Application

A robust, Spring Boot-based financial transaction microservice designed to safely process ledger adjustments between accounts. This application ensures transactional integrity by isolating account balance modifications inside decoupled database processing steps.

## 🚀 Features

- **Transaction Lifecycle Management**: Accepts incoming transactions via REST, validates data, and stages them with a stateful tracking architecture (`PENDING`, tracking retry limits).
- **Decoupled Financial Settlement**: Separates transaction submission logic from account-balance deduction logic using distinct transactional boundary limits (`Propagation.REQUIRES_NEW`).
- **Strict Execution Validation**: Implements a double-check paradigm where balances are checked during transaction staging and re-verified immediately before modifying the ledger to prevent overdraft races.
- **In-Memory Efficiency**: Configured to interface smoothly with an embedded database framework (e.g., H2 Database).
- **Robust Scheduling Capability**: Pre-configured with `@EnableScheduling` to enable asynchronous batch execution or auto-retry loops.


## 🛠️ Tech Stack

- **Java 17+**
- **Spring Boot**
  - Spring Web (REST Endpoints)
  - Spring Data JPA (Data Persistence)
- **Lombok** (Boilerplate reduction)
- **Jakarta Validation** (Input contract enforcement)
- **JUnit 5 / Mockito** (Unit & Architecture Slicing tests)

## 📂 Project Architecture Overview

The system adheres to a decoupled architecture separating validation/intent from actual balance settlement:

1. **Transaction Staging Layer (`TransactionService`)**: Handles incoming external traffic, confirms basic account data and balance capability, maps the payload, and establishes a state tracking persistence file.
2. **Execution Settlement Layer (`AccountService`)**: Operates isolated inside its own isolated database transaction context. It locks down the source/destination accounts, double-checks balance availability, shifts funds safely, and flushes states back to the data ledger.

## 🔌 API Documentation

### 1. Submit a Transaction
Creates an initialized transaction and checks initial balance viability.

* **URL:** `/api/transactions`
* **Method:** `POST`
* **Headers:** `Content-Type: application/json`
* **Request Body:**
{
  "sourceAccount": "ACC123",
  "destinationAccount": "ACC456",
  "amount": 150.00

}
**Success Response**
Code: 200 OK
Body:
{
  "id": 1,
  "sourceAccount": "ACC123",
  "destinationAccount": "ACC456",
  "amount": 150.00,
  "status": "PENDING",
  "createdAt": "2026-05-25T19:45:00",
  "retryCount": 0
}

### 2. Fetch Transaction Status
Retrieves a specific transaction record using its system ID.
URL: /api/transactions/{id}
Method: GET
**Success Response**
Code: 200 OK
Body: Same as the transaction payload object structure mapped above.

⚙️ How to Setup and Run Locally
Prerequisites
JDK 17 or higher installed.
Maven 3.6+ installed.

Execution Steps
1) Clone the repository to your local system environment:
git clone [https://github.com/santoshiva13/transaction-service.git](https://github.com/santoshiva13/transaction-service.git)
cd transaction-service
2) Build the application using Maven:
   mvn clean install
3) Run the Spring Boot application profile:
   mvn spring-boot:run
4) Upon booting successfully, you will observe the startup logs followed by the initialization prints:
   JSR!
   OSR!

🧪 Running Unit Tests
The test infrastructure relies on JUnit 5 testing layers and Mockito behaviors to execute assertions without corrupting external state components.
To fire up the complete suite of controller and unit service mocks.
execute:
mvn test
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS

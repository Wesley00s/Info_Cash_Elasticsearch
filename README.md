# Info Cash - High Performance Search Architecture 🚀

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green)
![Elasticsearch](https://img.shields.io/badge/Elasticsearch-8.x-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-Event_Driven-orange)

A Proof of Concept (PoC) demonstrating how to solve performance bottlenecks in large datasets (10 Million+ records) using **CQRS**, **Event-Driven Architecture**, and **Clean Architecture**.

This project compares a traditional relational database search (PostgreSQL) against an inverted-index search engine (Elasticsearch), synchronized via RabbitMQ.

---

## ⚡ The Challenge

Searching through **10 million records** using standard SQL `ILIKE` queries with multiple joins resulted in unacceptable latency:
* **PostgreSQL Search:** ~22.17 seconds (unusable for real-time UX).
* **Goal:** Reduce latency to sub-second response times.

## 🛠️ The Solution (Architecture)

We implemented a **CQRS (Command Query Responsibility Segregation)** pattern:

1.  **Write Side (Command):** PostgreSQL handles data integrity, relationships, and ACID transactions.
2.  **Synchronization:** Events are published to **RabbitMQ** whenever an article is created.
3.  **Read Side (Query):** A consumer reads from the queue and indexes data into **Elasticsearch** (denormalized for read performance).

### Key Technical Implementations
* **Clean Architecture:** Strict separation of concerns (Domain, Application, Infrastructure, Presentation layers).
* **JDBC Batch Seeder:** A custom "Turbo Mode" seeder capable of inserting **20,000+ records per second**, allowing us to generate 10M records in under 8 minutes.
* **Event-Driven Sync:** Decoupled writing and indexing using RabbitMQ to ensure high availability and eventual consistency.
* **Tie-Breaker Sorting:** Custom sorting logic to ensure deterministic results across both databases for accurate comparison.

---

## ⚠️ Project Scope & Disclaimer

**This repository is strictly for educational and architectural study purposes.**

You will notice that full CRUD operations (Update, Delete, GetById) for auxiliary entities (Authors, Categories, Assets) are **omitted**.
* **Why?** The focus of this project is purely on **optimizing read performance** and demonstrating the **sync architecture**.
* **Replicability:** The architecture, docker configuration, and logic presented here are **100% production-ready** and replicable for real-world scenarios, despite the minimalist service layer.

---

## 🚀 How to Run

### Prerequisites
* Docker & Docker Compose
* Java 21 (optional, if running outside Docker)

### Steps

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/Wesley00s/Info_Cash_Elasticsearch.git
    cd Info_Cash_Elasticsearch
    ```

2.  **Environment Setup:**
    Create the `.env` file based on the example provided. This is crucial for database and container configurations.
    ```bash
    cp .env.example .env
    ```

3.  **Seeder Configuration (Important):**
    By default, the application is configured to generate 10 million records on startup. You can toggle this behavior in `src/main/resources/application.yml`:
    ```yaml
    app:
      seeder:
        enabled: true # Set to 'false' to disable data generation if data is already populated
    ```

4.  **Start the infrastructure:**
    This command will spin up Postgres, Elasticsearch, RabbitMQ, and the Application.
    ```bash
    docker-compose up -d --build
    ```

5.  **Monitor Data Generation:**
    If the seeder is enabled, the application will automatically start seeding 10 million records. You can follow the progress:
    ```bash
    docker logs -f info_cash_app | grep "Progress"
    ```

### Testing the Performance

Once the seeding is complete, use the included Postman collection or `curl` to compare:

**1. The "Heavy" Search (PostgreSQL):**
```bash
curl -X GET 'http://localhost:8080/api/v1/articles/postgres/search?categoryName=Stocks&assetTicker=VALE3&keyword=dividendos'
# Expect: ~22 seconds
```

**2. The "Fast" Search (Elasticsearch):**
```bash
curl -X GET 'http://localhost:8080/api/v1/articles/elastic/search?categoryName=Stocks&assetTicker=VALE3&keyword=dividendos'
# Expect: ~200 milliseconds (94x Faster)
```

---

## 📊 Results

| Metric          | PostgreSQL (Relational) | Elasticsearch (Inverted Index) | Improvement    |
|:----------------|:------------------------|:-------------------------------|:---------------|
| **Search Time** | 22.17s                  | 0.236s                         | **94x Faster** |
| **Complexity**  | High (Joins)            | Low (Flat Document)            | Simplified     |

---

## 🏗️ Project Structure

```text
src/main/java/com/info_cash_elasticsearch
├── application      # Use Cases (Business Logic)
├── domain           # Entities, Ports (Interfaces), Models
├── infra            # Adapters (Postgres, Elastic, RabbitMQ)
└── presentation     # REST Controllers
```
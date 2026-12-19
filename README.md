# 🛒 Amazon-like E-Commerce Production Microservices Platform

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.3-blue.svg)](https://spring.io/projects/spring-cloud)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0.0-6db33f.svg)](https://spring.io/projects/spring-ai)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.7%20(KRaft)-black.svg)](https://kafka.apache.org/)
[![Redis](https://img.shields.io/badge/Redis-7.0%20Alpine-red.svg)](https://redis.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![React](https://img.shields.io/badge/React-18.3%20(Vite)-61dafb.svg)](https://react.dev/)

An enterprise-grade, event-driven, production-ready E-commerce microservice platform inspired by Amazon. Designed using **Clean Architecture**, **Database-per-Service**, **Asynchronous Event-Driven Choreography with Apache Kafka**, **Distributed Caching with Redis**, and a modern **React (Vite) Single Page Application**.

---

## 📑 Table of Contents
1. [Architecture Overview](#-architecture-overview)
2. [Folder Structure](#-folder-structure)
3. [Core Microservices](#-core-microservices)
4. [Service Discovery (Netflix Eureka)](#-service-discovery-netflix-eureka)
5. [Spring AI Beauty & Skincare Advisor](#-spring-ai-beauty--skincare-advisor)
6. [Event-Driven Architecture (Apache Kafka)](#-event-driven-architecture-apache-kafka)
7. [Distributed Caching & Performance (Redis)](#-distributed-caching--performance-redis)
8. [Resilience & Circuit Breaker](#-resilience--circuit-breaker-resilience4j)
9. [Security & Authentication (JWT)](#-security--authentication-jwt)
10. [Database Design (Database per Service)](#-database-design-database-per-service)
11. [API Gateway & Routing](#-api-gateway--routing)
12. [Complete API Reference Matrix](#-complete-api-reference-matrix)
13. [Frontend Client (React + Vite)](#-frontend-client-react--vite)
14. [Local Development & Deployment Guide (How to Run)](#-local-development--deployment-guide-how-to-run)
15. [Monitoring & Observability](#-monitoring--observability)

---

## 🏗️ Architecture Overview

The system adheres to modern cloud-native microservice principles:

```mermaid
graph TD
    Client["React (Vite) Frontend<br/>(Port: 5173)"]
    Gateway["API Gateway (Spring Cloud Gateway)<br/>(Port: 8080)<br/><i>Discovers via lb://</i>"]
    Eureka["Netflix Eureka Server<br/>(Service Registry: Port 8761)"]

    subgraph Microservices ["Backend Microservices Layer (Register with Eureka)"]
        UserSvc["User Service<br/>(Port: 8081)"]
        ProductSvc["Product Service<br/>(Port: 8082)"]
        CartSvc["Cart Service<br/>(Port: 8083)"]
        OrderSvc["Order Service<br/>(Port: 8084)<br/><b>[Circuit Breaker]</b>"]
        NotifSvc["Notification Service<br/>(Port: 8085)"]
        PaySvc["Payment Service<br/>(Port: 8086)"]
        AiSvc["AI Service (Spring AI)<br/>(Port: 8087)<br/><b>[Beauty & Skincare Advisor]</b>"]
    end

    subgraph Messaging ["Event Streaming & Distributed Cache"]
        Kafka{{"Apache Kafka Broker<br/>(Port: 9092, KRaft Mode)<br/>Topic: order-placed-topic"}}
        Redis[("Redis Cluster / In-Memory Cache<br/>(Port: 6379)")]
    end

    subgraph Databases ["Database-per-Service (MySQL 8.0: Port 3307)"]
        DB_User[(MySQL: user_db)]
        DB_Prod[(MySQL: product_db)]
        DB_Cart[(MySQL: cart_db)]
        DB_Order[(MySQL: order_db)]
        DB_Notif[(MySQL: notification_db)]
        DB_Pay[(MySQL: payment_db)]
    end

    %% Client to Gateway
    Client -->|REST Calls / JWT Bearer| Gateway

    %% Discovery Heartbeats to Eureka
    UserSvc -.->|Register & Heartbeat| Eureka
    ProductSvc -.->|Register & Heartbeat| Eureka
    CartSvc -.->|Register & Heartbeat| Eureka
    OrderSvc -.->|Register & Heartbeat| Eureka
    NotifSvc -.->|Register & Heartbeat| Eureka
    PaySvc -.->|Register & Heartbeat| Eureka
    AiSvc -.->|Register & Heartbeat| Eureka
    Gateway -.->|Fetch Service Registry| Eureka

    %% Gateway to Services via lb://
    Gateway -->|Distributed Rate Limiter| Redis
    Gateway -->|lb://user-service| UserSvc
    Gateway -->|lb://product-service| ProductSvc
    Gateway -->|lb://cart-service| CartSvc
    Gateway -->|lb://order-service| OrderSvc
    Gateway -->|lb://notification-service| NotifSvc
    Gateway -->|lb://payment-service| PaySvc
    Gateway -->|lb://ai-service| AiSvc

    %% Order Service to Payment Service (Circuit Breaker Protected)
    OrderSvc -->|REST Call with Resilience4j Circuit Breaker| PaySvc

    %% Service to Dedicated Database
    UserSvc --> DB_User
    ProductSvc --> DB_Prod
    CartSvc --> DB_Cart
    OrderSvc --> DB_Order
    NotifSvc --> DB_Notif
    PaySvc --> DB_Pay

    %% Caching
    ProductSvc <-->|Cache: products, categories| Redis
    CartSvc <-->|Cache: user carts| Redis

    %% Kafka Event-Driven Choreography
    OrderSvc -.->|1. Publish OrderPlacedEvent| Kafka
    Kafka -.->|2a. Consumer: product-service-group<br/>Auto Stock Deduction & Cache Eviction| ProductSvc
    Kafka -.->|2b. Consumer: cart-service-group<br/>Auto Clear User Cart| CartSvc
    Kafka -.->|2c. Consumer: notification-service-group<br/>In-App Alert & Email Dispatch| NotifSvc
```

---

## 📁 Folder Structure (100% Loosely Coupled & Independent - No Parent POM)

In accordance with pure microservice architecture principles, **each service is completely independent and self-contained**. There is **NO parent POM**, **NO `<parent>` tag**, and **NO root `pom.xml`**. Every microservice uses the official Spring Boot BOM (`spring-boot-dependencies:3.3.4`) in `<dependencyManagement>`, managing its own dependencies, build lifecycle, and plugins completely independently:

```text
Learning-Microservice/
├── docker-compose.yml                    # Infrastructure (MySQL: 3307, Redis: 6379, Kafka: 9092, Kafka UI: 8089)
├── init-scripts/                         # Multi-schema database initialization scripts
│   └── 01-init-databases.sql
├── eureka-server/                        # 🌐 Service Registry & Discovery (Port 8761)
├── api-gateway/                          # 🚪 Spring Cloud Gateway with Dynamic Eureka Discovery (Port 8080)
├── user-service/                         # 👤 Auth & User Management with JWT (Port 8081)
├── product-service/                      # 📦 Catalog, Search, Redis Cache & Data Seeding (Port 8082)
├── cart-service/                         # 🛒 Shopping Cart with Redis (Port 8083)
├── order-service/                        # 📋 Orders, Kafka Publisher & Circuit Breaker (Port 8084)
├── notification-service/                 # 🔔 Kafka Consumer & In-App / Simulated Alerts (Port 8085)
├── payment-service/                      # 💳 Payment Gateway & Outage Simulator (Port 8086)
├── ai-service/                           # 🤖 Spring AI Skincare & Makeup Advisor (Port 8087)
└── frontend/                             # ⚛️ React 18 + Vite Amazon Single Page Application
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── components/                   # Navbar, ProductCard, CartDrawer, AiChatModal, etc.
        └── services/                     # Axios API clients for Gateway (port 8080)
```

---

## 🧩 Core Microservices

| Service | Port | Database | Primary Responsibility |
|---|---|---|---|
| **[Eureka Server](file:///d:/Practise-Project/Learning-Microservice/eureka-server)** | `8761` | - | Netflix Eureka Service Registry. Centralized dynamic service discovery and instance health monitoring. Dashboard: `http://localhost:8761` |
| **[API Gateway](file:///d:/Practise-Project/Learning-Microservice/api-gateway)** | `8080` | - | Single entry point, dynamic Eureka `lb://` routing, centralized CORS, and Redis token-bucket rate limiting. |
| **[User Service](file:///d:/Practise-Project/Learning-Microservice/user-service)** | `8081` | `user_db` | User registration, authentication, BCrypt password hashing, and stateless JWT token issuance/validation. |
| **[Product Service](file:///d:/Practise-Project/Learning-Microservice/product-service)** | `8082` | `product_db` | Product catalog, multi-criteria keyword search, category filtering, Redis caching, and Kafka inventory deduction. |
| **[Cart Service](file:///d:/Practise-Project/Learning-Microservice/cart-service)** | `8083` | `cart_db` | User shopping cart state, quantity controls, Redis cart caching, and Kafka-triggered cart clearing. |
| **[Order Service](file:///d:/Practise-Project/Learning-Microservice/order-service)** | `8084` | `order_db` | Order placement, unique order numbering, order history tracking, and Kafka event publishing. |
| **[Notification Service](file:///d:/Practise-Project/Learning-Microservice/notification-service)** | `8085` | `notification_db` | Kafka event consumption, in-app order notifications, unread counts, and multi-channel simulated dispatches (Email/SMS). |
| **[Payment Service](file:///d:/Practise-Project/Learning-Microservice/payment-service)** | `8086` | `payment_db` | Payment processing, transaction IDs, and interactive outage simulation endpoint for Circuit Breaker testing. |
| **[AI Service (Spring AI)](file:///d:/Practise-Project/Learning-Microservice/ai-service)** | `8087` | - | Spring AI 2.0.0 integration, skin type classification, AM/PM dermatological skincare routines, makeup advice, and catalog product matching with instant add-to-cart. |
| **[Frontend Client](file:///d:/Practise-Project/Learning-Microservice/frontend)** | `5173` | - | Responsive Amazon-like UI built with React 18, Vite, floating Spring AI Beauty Advisor chatbox, Context-driven auth, and Axios interceptors. |

---

## 🌐 Service Discovery (Netflix Eureka)

In this architecture, microservices dynamically locate each other without hardcoding hostnames or ports:

1. **Centralized Registration (`http://localhost:8761`)**:
   - Each microservice includes `spring-cloud-starter-netflix-eureka-client` and registers its metadata and heartbeat.
   - Access the Eureka Dashboard at **`http://localhost:8761`** to view all active microservice instances.
2. **Client-Side Load Balancing (`lb://`)**:
   - API Gateway uses `lb://user-service`, `lb://product-service`, etc. When requests arrive, the Gateway resolves healthy instance addresses from Eureka and balances incoming load evenly.
3. **Resilience & Fault Tolerance**:
   - If an instance crashes or is scaled out to 2+ instances, Eureka detects the status within seconds and updates the routing table automatically.

---

## ✨ Spring AI Beauty & Skincare Advisor

The platform features an intelligent, conversational **Beauty & Skincare Advisor** microservice powered by **Spring AI 2.0.0** (`spring-ai-starter-model-openai`):

```mermaid
flowchart TD
    UserClient["Customer / Browser Chat Widget<br/>(React Floating AI Advisor)"]
    Gateway["API Gateway (:8080)<br/>/api/ai/**"]
    AiSvc["AI Service (:8087)<br/>com.ecommerce.ai"]
    OpenAI["Spring AI ChatModel<br/>(OpenAI GPT-4o-mini)"]
    ExpertRules["Clinical Skincare & Makeup<br/>Expert Knowledge Engine"]
    ProdCatalog["Beauty Catalog Products<br/>(product-service: CeraVe, COSRX, Fenty, etc.)"]
    Cart["Cart Service (:8083)<br/>Add to Cart Trigger"]

    UserClient -->|1. Chat Consultation Request| Gateway
    Gateway -->|2. Route /api/ai/chat| AiSvc
    AiSvc -->|3a. If OpenAI API Key Active| OpenAI
    AiSvc -->|3b. Resilient Expert Fallback| ExpertRules
    AiSvc -->|4. Match Recommended Products| ProdCatalog
    AiSvc -->>|5. Structured Routine & Product Bundle| UserClient
    UserClient -.->|6. One-Click Add Recommended Item to Cart| Cart
```

### Key Capabilities:
1. **Skin Type Classification & Diagnosis**:
   - Accurately classifies skin into **Oily**, **Dry**, **Combination**, **Sensitive**, **Acne-Prone**, and **Normal** based on customer input or selected quick chips.
2. **Clinical Skincare Routines (AM & PM)**:
   - **Morning (AM) Routine**: Cleansing, antioxidant/hydrating serums (Vitamin C, Niacinamide, Hyaluronic Acid), non-comedogenic moisturizers, and broad-spectrum SPF 50+.
   - **Evening (PM) Routine**: Double-cleansing, barrier repair (Ceramides, Centella Asiatica, Snail Mucin), active treatments (Salicylic Acid, Retinoids), and overnight hydration.
3. **Cosmetic & Makeup Recommendations**:
   - Guidance on non-comedogenic foundations, oil-free primers, setting powders, and mineral cosmetics that prevent breakouts and match specific skin undertones.
4. **Direct Catalog Integration with Instant Add-to-Cart**:
   - Returns verified catalog items with direct pricing, image thumbnails, clinical rationale ("Why it works"), and step badges.
   - Customers can add recommended skincare or makeup items directly into their shopping cart with a single click inside the chat widget!
5. **Dual Operation (Online LLM + Offline Expert Rules)**:
   - Configurable via `SPRING_AI_OPENAI_API_KEY`:
     - When a valid key is set, it executes live OpenAI GPT-4o-mini prompts.
     - When running offline or with the default demo key, it seamlessly falls back to the internal clinical knowledge engine without any downtime or errors.

---

## 📬 Event-Driven Architecture (Apache Kafka)

In traditional monolithic or naive microservices, placing an order requires sequential synchronous HTTP REST calls from Order Service to Product Service (to decrease stock) and Cart Service (to clear the cart). This anti-pattern leads to:
1. **Tight Coupling**: An outage in Product Service causes checkout to fail.
2. **High Latency**: Sequential HTTP calls delay customer checkout.
3. **Data Inconsistency**: Network failures mid-request leave orders half-completed.

### The Solution: Event-Driven Choreography
When an order is created, `Order Service` persists the order with status `CONFIRMED` and immediately emits an `OrderPlacedEvent` to the Kafka broker.

```mermaid
sequenceDiagram
    autonumber
    actor User as Customer (Browser)
    participant GW as API Gateway (8080)
    participant OS as Order Service (8084)
    participant K as Kafka (order-placed-topic)
    participant PS as Product Service (8082)
    participant CS as Cart Service (8083)
    participant NS as Notification Service (8085)

    User->>GW: POST /api/orders (Checkout)
    GW->>OS: Forward Order Request
    OS->>OS: Save Order to MySQL (order_db)
    OS->>K: Publish OrderPlacedEvent
    OS-->>User: 201 Created (Instant Response < 100ms)

    par Asynchronous Fan-Out Processing
        K->>PS: Consume Event (product-service-group)
        PS->>PS: Deduct Stock Quantity in MySQL
        PS->>PS: Invalidate Product Redis Cache

        K->>CS: Consume Event (cart-service-group)
        CS->>CS: Clear User Cart in MySQL & Redis

        K->>NS: Consume Event (notification-service-group)
        NS->>NS: Persist In-App Notification
        NS->>NS: Dispatch Simulated Email / SMS
    end
```

### Event Payload Schema (`order-placed-topic`)
```json
{
  "orderId": 102,
  "orderNumber": "ORD-20261123-8B3F9A",
  "userId": 1,
  "totalAmount": 1347.00,
  "shippingAddress": "123 Main Street, Suite 4B",
  "paymentMethod": "CASH_ON_DELIVERY",
  "items": [
    {
      "productId": 1,
      "productName": "Apple MacBook Air M2",
      "price": 999.00,
      "quantity": 1
    },
    {
      "productId": 2,
      "productName": "Sony WH-1000XM5",
      "price": 348.00,
      "quantity": 1
    }
  ],
  "timestamp": "2026-11-23T14:30:00"
}
```

---

## ⚡ Distributed Caching & Performance (Redis)

### 1. Cache-Aside Pattern
- **Product Details (`@Cacheable(value = "products", key = "#id")`)**:
  - Eliminates redundant SQL `SELECT` operations on frequent item views.
  - TTL configured to 10 minutes.
- **Categories (`@Cacheable(value = "categories", key = "'all'")`)**:
  - Cached for 30 minutes since categories rarely change.
- **Shopping Cart (`@Cacheable(value = "carts", key = "#userId")`)**:
  - Instant access to cart contents for high-speed cart badge updates on page transitions.

### 2. Cache Invalidation Strategy (`@CacheEvict`)
To prevent **stale data**, any mutation operation clears the relevant Redis keys:
- Adding/Editing/Deleting a product: clears `products` cache.
- Kafka `OrderPlacedConsumer` stock deduction: clears product cache immediately so users see up-to-date inventory.
- Updating cart items or clearing cart: evicts `carts::<userId>`.

### 3. Distributed Rate Limiter
The API Gateway integrates `spring-boot-starter-data-redis-reactive` with a `KeyResolver` based on client IP addresses. Excessive requests are throttled with `429 Too Many Requests`, safeguarding downstream services against DDoS and scraping bots.

---

## 🛡️ Circuit Breaker Pattern (Resilience4j)

In real-world E-commerce systems, Payment Gateways (Stripe, PayPal, banks, or Payment Service) experience occasional outages, high latency, or maintenance windows. 

Without a **Circuit Breaker**, when Payment Service fails:
- Every customer checkout request hangs until connection timeout (e.g. 30 seconds).
- Thread pools in `Order Service` become completely exhausted.
- `Order Service` crashes, triggering a catastrophic **Cascading Failure** across the platform.

### The Solution: Resilience4j Circuit Breaker States

```mermaid
stateDiagram-v2
    [*] --> CLOSED : Normal Operation

    CLOSED --> OPEN : Failure rate >= 50% (over last 5 calls)
    note right of CLOSED
      Calls pass through to Payment Service normally.
    end note

    OPEN --> HALF_OPEN : Wait 10 seconds (waitDurationInOpenState)
    note right of OPEN
      Calls FAIL-FAST immediately!
      Directly executes processPaymentFallback.
      No network requests sent to Payment Service.
    end note

    HALF_OPEN --> CLOSED : 2 test calls succeed
    HALF_OPEN --> OPEN : 1 test call fails
    note right of HALF_OPEN
      Allows 2 trial requests to test if
      Payment Service has recovered.
    end note
```

### Fallback Mechanism & Graceful Degradation
When the Circuit Breaker trips to `OPEN` (or Payment Service is down):
1. **Zero Thread Blocking**: `Order Service` does not hang waiting for network timeouts.
2. **Order Preservation**: Rather than throwing a `500 Server Error` and frustrating the customer, `Order Service` saves the order with status `PENDING_PAYMENT` (`paymentStatus = PENDING_CIRCUIT_OPEN`).
3. **Friendly Customer Notification**: The user is immediately informed:
   > *"Payment service is temporarily busy. Your order #ORD-XXXX has been accepted and held. You may pay upon delivery or retry shortly."*
4. **Kafka Event Still Fires**: Inventory stock is reserved and user cart is cleared so the customer does not lose their selected items.

### Interactive Outage Simulation Testing
You can test the Circuit Breaker live without modifying code:
```bash
# 1. Simulate Payment Gateway Outage
curl -X POST "http://localhost:8080/api/payments/simulate-outage?enabled=true"

# 2. Place 3 orders from Frontend or API
# Notice how the Circuit Breaker trips from CLOSED to OPEN!
# Subsequent orders immediately return the fallback response without latency!

# 3. Check live Circuit Breaker status via Actuator
curl http://localhost:8084/actuator/health

# 4. Restore Payment Service
curl -X POST "http://localhost:8080/api/payments/simulate-outage?enabled=false"
```

---

## 🔐 Security & Authentication (JWT)

1. **Stateless Authentication**:
   - `User Service` signs JWT tokens using HMAC-SHA256 with user claims (`userId`, `username`, `email`, `role`).
   - Tokens expire after 24 hours.
2. **Token Injection Interceptor**:
   - The React frontend stores the token in `localStorage` upon login/register.
   - An Axios request interceptor automatically attaches `Authorization: Bearer <token>` to all API requests.
3. **Filter Chain**:
   - `JwtAuthenticationFilter` intercepts incoming requests, verifies signatures via `JwtUtil`, and populates Spring's `SecurityContextHolder`.

---

## 🗄️ Database Design (Database per Service)

Each microservice manages its own schema to enforce **loose coupling** and prevent cross-domain database locking:

```text
MySQL (localhost:3306)
├── user_db              # users (id, username, email, password, full_name, role)
├── product_db           # products, categories (price, stock_quantity, active)
├── cart_db              # carts, cart_items (user_id, product_id, quantity, price)
├── order_db             # orders, order_items (order_number, total_amount, status)
├── notification_db      # notifications (user_id, title, message, is_read, channel)
└── payment_db           # payments (transaction_id, order_number, amount, status)
```

All 6 schemas are automatically initialized upon startup using [`init-scripts/01-init-databases.sql`](file:///d:/Practise-Project/Learning-Microservice/init-scripts/01-init-databases.sql).

---

## 🌐 API Gateway & Routing

All external client traffic routes through **Port 8080**:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service-auth
          uri: http://localhost:8081
          predicates:
            - Path=/api/auth/**

        - id: user-service-users
          uri: http://localhost:8081
          predicates:
            - Path=/api/users/**

        - id: product-service-products
          uri: http://localhost:8082
          predicates:
            - Path=/api/products/**

        - id: product-service-categories
          uri: http://localhost:8082
          predicates:
            - Path=/api/categories/**

        - id: cart-service
          uri: http://localhost:8083
          predicates:
            - Path=/api/cart/**

        - id: order-service
          uri: http://localhost:8084
          predicates:
            - Path=/api/orders/**

        - id: notification-service
          uri: http://localhost:8085
          predicates:
            - Path=/api/notifications/**

        - id: payment-service
          uri: http://localhost:8086
          predicates:
            - Path=/api/payments/**

        # Spring AI Beauty & Skincare Advisor Route
        - id: ai-service
          uri: http://localhost:8087
          predicates:
            - Path=/api/ai/**
```

---

## 📋 Complete API Reference Matrix

### 👤 User Service (`/api/auth`, `/api/users`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new user (`username`, `email`, `password`, `fullName`). |
| `POST` | `/api/auth/login` | Authenticate and obtain JWT Bearer Token. |
| `GET` | `/api/auth/validate?token={jwt}` | Validate a JWT token and extract claims. |
| `GET` | `/api/users/me` | Fetch authenticated user's profile. |
| `GET` | `/api/users/{id}` | Fetch user by ID. |

### 📦 Product Service (`/api/products`, `/api/categories`)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/products` | Search & filter products (`keyword`, `categoryId`, `page`, `size`, `sortBy`, `sortDir`). |
| `GET` | `/api/products/{id}` | Get product details (Cached in Redis). |
| `POST` | `/api/products` | Create a new product. |
| `PUT` | `/api/products/{id}` | Update product & invalidate cache. |
| `DELETE` | `/api/products/{id}` | Soft-delete product. |
| `GET` | `/api/categories` | List all categories (Cached in Redis). |
| `POST` | `/api/categories` | Create a new category. |

### 🛒 Cart Service (`/api/cart`)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/cart/{userId}` | Retrieve user's shopping cart & subtotal. |
| `POST` | `/api/cart/items` | Add product to cart (or increment quantity). |
| `PUT` | `/api/cart/{userId}/items/{itemId}` | Update item quantity. |
| `DELETE` | `/api/cart/{userId}/items/{itemId}` | Remove single item from cart. |
| `DELETE` | `/api/cart/{userId}` | Clear entire cart. |

### 📋 Order Service (`/api/orders`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/orders` | Place order & publish `OrderPlacedEvent` to Kafka. |
| `GET` | `/api/orders/{id}` | Get order details by ID. |
| `GET` | `/api/orders/user/{userId}` | Get user's order history. |
| `PUT` | `/api/orders/{id}/status` | Update order status (`CONFIRMED`, `SHIPPED`, `DELIVERED`). |

### 🔔 Notification Service (`/api/notifications`)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/notifications/user/{userId}` | List all notifications for a user. |
| `GET` | `/api/notifications/user/{userId}/unread-count` | Count unread notifications (for badge counter). |
| `PUT` | `/api/notifications/{id}/read` | Mark single notification as read. |
| `PUT` | `/api/notifications/user/{userId}/read-all` | Mark all user notifications as read. |

### 💳 Payment Service (`/api/payments`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/payments/process` | Charge and process payment (`orderNumber`, `amount`, `paymentMethod`). |
| `POST` | `/api/payments/simulate-outage?enabled=true` | Toggle simulated gateway outage for testing Circuit Breaker failover. |
| `GET` | `/api/payments/simulate-outage` | Check current outage simulation state. |

### 🤖 AI Service (`/api/ai`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/ai/chat` | AI consultation chat with skin type, routines, makeup advice, and recommended products (`ChatRequest`). |
| `GET` | `/api/ai/recommendations?skinType={TYPE}` | Retrieve curated AM/PM routines and product matches for a skin type. |
| `GET` | `/api/ai/skin-types` | Get comprehensive guides and characteristics for all supported skin types. |
| `GET` | `/api/ai/health` | Health check probe for AI microservice. |

---

## 💻 Frontend Client (React + Vite)

The frontend client replicates the Amazon user experience:
- **Navbar**: Brand logo, search input with category dropdown, user sign-in modal, returns & orders, notification bell with unread badge counter, and cart badge.
- **Product Catalog**: Responsive grid featuring star ratings, stock badges, formatted prices, and "Add to Cart" triggers.
- **Cart Drawer**: Side drawer to adjust item quantities, view running totals, and proceed to checkout.
- **Checkout Modal**: Shipping address form, payment method selector (Cash on Delivery, Mobile Banking, Card), and live order confirmation summary.
- **Notifications Modal**: In-app list showing order alerts with timestamps, order numbers, and "Mark as read" functionality.

---

## 🚀 Local Development & Deployment Guide (How to Run)

### Prerequisites
- **Java JDK 17** or later (`java -version`)
- **Maven 3.8+** (`mvn -v`)
- **Node.js 18+** & npm (`node -v`)
- **Docker Desktop** (for MySQL, Redis & Apache Kafka)

---

### Step 1: Start Infrastructure via Docker Compose
Starts MySQL 8 (multi-schema), Redis 7 (caching), Apache Kafka 3.7 (KRaft mode), and Kafka UI:
```bash
docker compose up -d
```
Verify all 4 containers are running healthy:
```bash
docker compose ps
```
> **Database Credentials & Port:**
> - Host Port: `3307` (mapped to container `3306`)
> - Username: `root`, Password: `password`
> - Multi-databases (`user_db`, `product_db`, `cart_db`, `order_db`, `notification_db`, `payment_db`) are created automatically by `init-scripts/01-init-databases.sql`.

---

### Step 2: Build Microservices Independently

Because each microservice is completely standalone and decoupled (no root or parent POM dependency), you can build any microservice individually:
```bash
# Example: Build a specific service independently
cd user-service
mvn clean package -DskipTests

# Or build all services individually
mvn -f eureka-server/pom.xml clean package -DskipTests
mvn -f api-gateway/pom.xml clean package -DskipTests
mvn -f user-service/pom.xml clean package -DskipTests
mvn -f product-service/pom.xml clean package -DskipTests
mvn -f cart-service/pom.xml clean package -DskipTests
mvn -f order-service/pom.xml clean package -DskipTests
mvn -f notification-service/pom.xml clean package -DskipTests
mvn -f payment-service/pom.xml clean package -DskipTests
mvn -f ai-service/pom.xml clean package -DskipTests
```

---

### Step 3: Launch Microservices (In Order)

> **Important:** Always launch **Eureka Server** first so all other microservices and API Gateway can register and discover each other dynamically!

Open separate terminal windows for each service (or run them via your IDE):

```bash
# -------------------------------------------------------------
# Terminal 1: Eureka Service Registry (MUST RUN FIRST) - Port 8761
# Dashboard: http://localhost:8761
# -------------------------------------------------------------
cd eureka-server
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 2: API Gateway (Discovers via Eureka) - Port 8080
# -------------------------------------------------------------
cd api-gateway
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 3: User Service (Auth & JWT) - Port 8081
# -------------------------------------------------------------
cd user-service
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 4: Product Service (Catalog & Redis Cache) - Port 8082
# -------------------------------------------------------------
cd product-service
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 5: Cart Service (Redis Caching & Kafka) - Port 8083
# -------------------------------------------------------------
cd cart-service
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 6: Order Service (Kafka Producer & Circuit Breaker) - Port 8084
# -------------------------------------------------------------
cd order-service
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 7: Notification Service (Kafka Consumer) - Port 8085
# -------------------------------------------------------------
cd notification-service
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 8: Payment Service (Outage Simulator) - Port 8086
# -------------------------------------------------------------
cd payment-service
mvn spring-boot:run

# -------------------------------------------------------------
# Terminal 9: AI Service (Spring AI Beauty Advisor) - Port 8087
# (Optional: set $env:SPRING_AI_OPENAI_API_KEY="sk-..." or runs with clinical expert engine)
# -------------------------------------------------------------
cd ai-service
mvn spring-boot:run
```

---

### Step 4: Launch React Frontend (Vite)

In a new terminal window:
```bash
cd frontend
npm install
npm run dev
```
Open **`http://localhost:5173`** in your browser.

---

## 📊 Monitoring & Observability

- **Eureka Service Registry Dashboard**: [http://localhost:8761](http://localhost:8761)
  - Real-time list of all registered microservices, instances, status (`UP`), and IP addresses.
- **Kafka UI Dashboard**: [http://localhost:8089](http://localhost:8089)
  - Inspect brokers, topics (`order-placed-topic`), partitions, consumer groups (`product-service-group`, `cart-service-group`, `notification-service-group`), and view message payloads in real time.
- **Spring Boot Actuator Health**:
  - Eureka Server: `http://localhost:8761/actuator/health`
  - API Gateway: `http://localhost:8080/actuator/health`
  - Gateway Route Inspection: `http://localhost:8080/actuator/gateway/routes`
  - Order Service Circuit Breaker: `http://localhost:8084/actuator/health`
- **Redis CLI Inspection**:
  ```bash
  docker exec -it ecommerce-redis redis-cli
  KEYS *
  ```

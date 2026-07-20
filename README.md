# CommerceX

A production-grade, multi-vendor e-commerce marketplace backend built with **Java 21**, **Spring Boot 4**, **MySQL**, and **Redis**. Designed with industry-standard security patterns, distributed caching, and a modular package-by-feature architecture.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                        CLIENT (Postman / Frontend)                 │
└───────────────────────────────┬─────────────────────────────────────┘
                                │ HTTPS
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     SPRING BOOT APPLICATION                        │
│                                                                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐              │
│  │   Auth       │  │   Catalog    │  │   Order      │              │
│  │   Module     │  │   Module     │  │   Module     │              │
│  │              │  │              │  │              │              │
│  │ • Register   │  │ • Products   │  │ • Checkout   │              │
│  │ • Login      │  │ • Listings   │  │ • Inventory  │              │
│  │ • JWT Issue  │  │ • Browse     │  │ • Snapshots  │              │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘              │
│         │                 │                 │                       │
│  ┌──────┴─────────────────┴─────────────────┴───────┐              │
│  │              Security Filter Chain                │              │
│  │  JWT Authentication Filter → SecurityContext      │              │
│  │  Role Hierarchy (SELLER implies CUSTOMER)         │              │
│  │  Method-Level @PreAuthorize (BFLA Protection)     │              │
│  └──────────────────────┬───────────────────────────┘              │
│                         │                                           │
│  ┌──────────────────────┴───────────────────────────┐              │
│  │              Spring Cache Abstraction             │              │
│  │  @Cacheable / @CacheEvict → Redis Cache-Aside    │              │
│  └──────────────────────┬───────────────────────────┘              │
└─────────────────────────┼───────────────────────────────────────────┘
                          │
          ┌───────────────┴───────────────┐
          ▼                               ▼
┌──────────────────┐           ┌──────────────────┐
│   MySQL (Disk)   │           │   Redis (RAM)    │
│   Source of Truth│           │   Cache Layer    │
│   Port: 3306     │           │   Port: 6379     │
└──────────────────┘           └──────────────────┘
```

---

## Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | Java 21 | LTS release with virtual threads support |
| **Framework** | Spring Boot 4.1 | REST API, Dependency Injection, Auto-Configuration |
| **ORM** | Hibernate / Spring Data JPA | Object-Relational Mapping with lazy loading |
| **Database** | MySQL 8+ | ACID-compliant relational storage |
| **Cache** | Redis 7+ | In-memory distributed cache (Cache-Aside pattern) |
| **Auth** | Spring Security + JWT (HMAC-SHA256) | Stateless token-based authentication |
| **Build** | Maven 3.9+ | Dependency management and build lifecycle |
| **Code Gen** | Lombok | Boilerplate reduction (getters, builders, constructors) |

---

## Key Features

### Multi-Vendor Catalog
- Separation of global product metadata (UPC/barcode) from seller-specific listings (SKU, price, inventory)
- Multiple sellers can list the same product at different prices
- Composite unique constraints (`seller_id + sku`) for per-seller SKU uniqueness

### Stateless JWT Authentication
- BCrypt password hashing with configurable salt rounds
- HS256-signed JWT tokens with configurable expiration
- `OncePerRequestFilter` for header-based token extraction and validation

### OWASP API Security
- **BOLA Protection:** Endpoints derive the authenticated user from the JWT `Principal` context instead of trusting client-supplied IDs
- **BFLA Protection:** Method-level `@PreAuthorize` annotations enforce role-based function access
- **Role Hierarchy:** `ROLE_SELLER` implicitly includes `ROLE_CUSTOMER` permissions

### Distributed Caching (Redis)
- Cache-Aside pattern with automatic TTL expiration (10-minute safety net)
- Active cache eviction on write operations using `@CacheEvict`
- Custom Jackson `PageDeserializer` for Spring Data `Page` serialization/deserialization
- JSON-based Redis value serialization with class type metadata for safe polymorphic deserialization

### Transactional Order Processing
- Atomic inventory decrement with `@Transactional` boundaries
- Order-item snapshot fields (price, title, brand copied at checkout) to guard against future catalog mutations
- Bidirectional JPA entity mapping with memory-sync helper methods

---

## Package Structure

```
com.commercex.commercex
├── CommercexApplication.java          # Entry point + database seeder
│
├── catalog/                           # Product & Listing domain
│   ├── controller/
│   │   ├── CatalogController.java     # Seller listing endpoints
│   │   └── ProductController.java     # Public browse endpoints
│   ├── dto/
│   │   ├── ListProductRequest.java
│   │   ├── ProductDetailResponse.java
│   │   ├── ProductListResponse.java
│   │   └── SellerProductResponse.java
│   ├── model/
│   │   ├── Product.java               # Global product entity
│   │   ├── SellerProduct.java         # Seller-specific listing
│   │   └── ListingStatus.java         # ACTIVE / UNLISTED enum
│   ├── repository/
│   │   ├── ProductRepository.java
│   │   └── SellerProductRepository.java
│   └── service/
│       └── CatalogService.java        # Business logic + caching
│
├── order/                             # Order domain
│   ├── controller/
│   │   └── OrderController.java
│   ├── dto/
│   │   ├── OrderRequest.java
│   │   └── OrderResponse.java
│   ├── model/
│   │   ├── Order.java                 # Parent order entity
│   │   └── OrderItem.java            # Line items with snapshots
│   ├── repository/
│   │   └── OrderRepository.java
│   └── service/
│       └── OrderService.java
│
├── user/                              # User & Auth domain
│   ├── controller/
│   │   └── AuthController.java        # Register / Login
│   ├── dto/
│   │   ├── AuthResponse.java
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   ├── model/
│   │   ├── User.java
│   │   ├── Seller.java
│   │   ├── Role.java                  # ROLE_SELLER / ROLE_CUSTOMER
│   │   └── SellerStatus.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── SellerRepository.java
│   └── service/
│       └── AuthService.java
│
└── security/                          # Cross-cutting security & config
    ├── SecurityConfig.java            # Filter chain + role hierarchy
    ├── JwtService.java                # Token generation & validation
    ├── JwtAuthenticationFilter.java   # Request interceptor
    ├── CustomUserDetailService.java   # DB-backed UserDetailsService
    ├── RedisConfig.java               # Cache manager + serialization
    ├── PageDeserializer.java          # Custom Jackson Page parser
    └── PageJacksonModule.java         # Jackson module registration
```

---

## API Endpoints

### Authentication (Public)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Register a new user account |
| `POST` | `/api/v1/auth/login` | Authenticate and receive JWT token |

### Product Browse (Public)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/products` | Paginated product listing (cached) |
| `GET` | `/api/v1/products/{id}` | Product details with seller offers (cached) |

### Seller Operations (Requires `ROLE_SELLER`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/sellers/products` | List a new product (BOLA-protected) |

### Order Operations (Authenticated)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/orders` | Place an order with inventory validation |

---

## Database Schema

```
┌──────────────┐       ┌──────────────────┐       ┌──────────────────┐
│    users     │       │     sellers      │       │    products      │
├──────────────┤       ├──────────────────┤       ├──────────────────┤
│ id (PK)      │◄──┐   │ id (PK)          │       │ id (PK)          │
│ email (UQ)   │   └───│ user_id (FK, UQ) │       │ title            │
│ password_hash│       │ business_name    │       │ brand            │
│ first_name   │       │ status (ENUM)    │       │ upc (UQ)         │
│ last_name    │       │ created_at       │       │ created_at       │
│ role (ENUM)  │       └────────┬─────────┘       └────────┬─────────┘
│ created_at   │                │                           │
└──────────────┘                │                           │
                                ▼                           ▼
                    ┌───────────────────────┐
                    │   seller_products     │
                    ├───────────────────────┤
                    │ id (PK)               │
                    │ seller_id (FK)        │──── UQ(seller_id, sku)
                    │ product_id (FK)       │
                    │ sku                   │
                    │ price (DECIMAL 12,2)  │
                    │ quantity              │
                    │ status (ENUM)         │
                    │ created_at            │
                    └───────────┬───────────┘
                                │
                                ▼
                    ┌───────────────────────┐       ┌───────────────────────┐
                    │      orders           │       │    order_items        │
                    ├───────────────────────┤       ├───────────────────────┤
                    │ id (PK)               │◄──────│ order_id (FK)         │
                    │ user_id (FK)          │       │ id (PK)               │
                    │ total_amount          │       │ seller_product_id(FK) │
                    │ created_at            │       │ quantity              │
                    └───────────────────────┘       │ purchase_price        │ ◄── Snapshot
                                                    │ product_title         │ ◄── Snapshot
                                                    │ product_brand         │ ◄── Snapshot
                                                    └───────────────────────┘
```

---

## Getting Started

### Prerequisites
- Java 21 (JDK)
- Maven 3.9+
- MySQL 8+
- Redis 7+

### Setup

```bash
# 1. Clone the repository
git clone https://github.com/YOUR_USERNAME/CommerceX.git
cd CommerceX/commercex

# 2. Create the MySQL database
mysql -u root -p -e "CREATE DATABASE commercex;"

# 3. Configure database credentials
# Edit src/main/resources/application.properties:
#   spring.datasource.username=root
#   spring.datasource.password=YOUR_PASSWORD

# 4. Start Redis
brew services start redis    # macOS
# or: redis-server           # Linux

# 5. Build and run
mvn clean compile
mvn spring-boot:run
```

The application starts on `http://localhost:8080`. Demo users are seeded automatically on first boot.

### Demo Credentials

| Email | Password | Role |
| :--- | :--- | :--- |
| `seller1@commercex.com` | `Gopal@2005` | ROLE_SELLER |
| `seller2@commercex.com` | `Gopal@2005` | ROLE_SELLER |
| `customer1@commercex.com` | `Gopal@2005` | ROLE_CUSTOMER |

---

## License

This project is built for educational and portfolio purposes.

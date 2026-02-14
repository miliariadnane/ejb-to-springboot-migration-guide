# 🔄 EJB to Spring Boot Migration Guide 🔄

<p align="center">
   <img src="https://img.shields.io/badge/Dev-miliariadnane-blue?style"/>
   <img src="https://img.shields.io/badge/Java-8%20→%2017-orange?style"/>
   <img src="https://img.shields.io/badge/EJB%203-→%20Spring%20Boot%203.5-green?style"/>
   <img src="https://img.shields.io/badge/javax-→%20jakarta-red?style"/>
   <img src="https://img.shields.io/github/stars/miliariadnane/ejb-to-springboot-migration-guide"/>
   <img src="https://img.shields.io/github/forks/miliariadnane/ejb-to-springboot-migration-guide"/>
   <img src="https://img.shields.io/static/v1?label=%F0%9F%8C%9F&message=If%20Useful&style=style=flat&color=BC4E99"/>
</p>

> A comprehensive case study demonstrating the complete migration process from legacy EJB3/J2EE architecture to modern Spring Boot 3.5.7 (Java 17), using a real-world e-commerce application example.

💡 This repository is a practical guide for Java developers migrating from Java EE/EJB to Spring Boot, covering architectural patterns, technology stack changes, and hands-on code examples with Docker deployment.

## Project Overview

This repository contains:
- **Legacy Application**: Full-featured e-commerce app built with Java 8, EJB3, WildFly 26, and Oracle XE 21c
- **Modern Application**: Same functionality rebuilt with Java 17, Spring Boot 3.5.7, Lombok, and Oracle XE 21c
- **Migration Guide**: Step-by-step documentation explaining the migration process
- **Architecture Diagrams**: Visual representations of both architectures and the migration flow

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Technology Stack](#technology-stack)
- [Migration Changes](#migration-changes)
- [Getting Started](#getting-started)
- [Running the Applications](#running-the-applications)

## Features

Both applications implement a complete e-commerce system with the following modules:

- **Customer Management**
- **Product Catalog**
- **Order Processing**
- **Payment Processing**
- **Notifications**

### Operations Implemented

- Create and manage customer accounts
- Browse and search products by category
- Add products to shopping cart
- Place orders with shipping information
- Process payments
- Send order confirmations via JMS
- View order history
- Manage product inventory

## Project Structure

```
ejb-to-springboot-migration-guide/
├── legacy-ecommerce/                  # Java 8 + EJB3 + WildFly
│   ├── src/main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── dao/                   # Data Access Objects
│   │   │   ├── dto/                 
│   │   │   ├── ejb/                   # EJB Session Beans (Stateless, Stateful, MDB)
│   │   │   ├── entity/                # JPA Entities
│   │   │   └── servlet/               # REST-like Servlets
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   ├── persistence.xml    # JPA configuration
│   │       │   └── ejb-jar.xml        # EJB descriptors
│   │       ├── applicationContext.xml # Spring beans config
│   │       └── schema.sql             # Database schema
│   ├── API-TESTING.md                 # API testing guide
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── pom.xml
│
├── modern-ecommerce/                  # Java 17 + Spring Boot 3.5
│   ├── src/main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── config/               # Java Configuration (DB, JMS)
│   │   │   ├── controller/          
│   │   │   ├── dto/                  
│   │   │   ├── entity/              
│   │   │   ├── exception/           # Global Exception Handler
│   │   │   ├── listener/            # JMS Listeners
│   │   │   ├── repository/        
│   │   │   ├── service/             
│   │   │   └── EcommerceApplication.java
│   │   └── resources/
│   │       ├── application.yml        
│   │       ├── application-dev.yml    # Dev profile
│   │       ├── application-prod.yml   # Prod profile
│   │       ├── application-docker.yml # Docker profile
│   │       └── schema.sql             # Database schema
│   ├── TESTING.md                     # API testing guide
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── pom.xml
│
├── diagrams/
│   └── drawio/                        # Architecture diagrams (.drawio)
│       ├── legacy-architecture.drawio
│       ├── modern-architecture.drawio
│       └── migration-flow.drawio
│
└── README.md
```

## Technology Stack

### Legacy Application

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 8 |
| Framework | Spring Framework | 4.3.30 |
| Business Logic | EJB | 3.2 |
| Persistence | JPA/Hibernate | 5.2.18 |
| Application Server | WildFly | 26.1.3 |
| Database | Oracle XE | 21c (gvenzl/oracle-xe:21-slim) |
| JDBC Driver | ojdbc8 | 12.2.0.1 |
| Build Tool | Maven | 3.8.x |
| Deployment | WAR | - |
| Container | Docker | Latest |

![Legacy Architecture](diagrams/images/legacy-architecture.png)

### Modern Application

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 17 |
| Framework | Spring Boot | 3.5.7 |
| Persistence | Spring Data JPA | 3.x (via Spring Boot) |
| ORM | Hibernate | 6.x (via Spring Boot) |
| Server | Embedded Tomcat | 10.x (via Spring Boot) |
| Database | Oracle XE | 21c (gvenzl/oracle-xe:21-slim) |
| JDBC Driver | ojdbc11 | 23.3.0.23.09 |
| Connection Pool | HikariCP | (via Spring Boot) |
| Messaging | Apache Artemis | (via spring-boot-starter-artemis) |
| Code Quality | Lombok | (via Spring Boot) |
| Monitoring | Spring Actuator | (via Spring Boot) |
| Testing | JUnit 5, Testcontainers | (via Spring Boot) |
| Build Tool | Maven | 3.9.x |
| Deployment | JAR | - |
| Container | Docker | Latest |

![Modern Architecture](diagrams/images/modern-architecture.png)

## Migration Changes

![Migration Roadmap](diagrams/images/migration-flow.png)

| Area | Legacy (EJB) | Modern (Spring Boot) |
|------|-------------|---------------------|
| Namespace | `javax.*` | `jakarta.*` |
| Java Version | Java 8 | Java 17 (records, switch expressions, `var`, `toList()`) |
| Dependency Injection | `@EJB` / `@Inject` | Constructor injection + `@RequiredArgsConstructor` |
| Persistence | DAO + `EntityManager` | Spring Data JPA repositories |
| REST API | `@WebServlet` + `HttpServlet` | `@RestController` + `@RequestMapping` |
| Transactions | `@TransactionAttribute` (CMT) | `@Transactional` |
| Messaging | `@MessageDriven` + `MessageListener` | `@JmsListener` |
| Configuration | XML (`persistence.xml`, `ejb-jar.xml`) | YAML + `@Configuration` classes |
| Session State | `@Stateful` EJB | `@SessionScope` Spring bean |
| JSON Handling | Manual `ObjectMapper` read/write | Automatic via `@RequestBody` / `@ResponseBody` |
| Exception Handling | `try/catch` in each servlet | Centralized `@ControllerAdvice` |
| Boilerplate | Manual getters/setters/constructors | Lombok (`@Getter`, `@Setter`, `@RequiredArgsConstructor`) |
| Deployment | WAR on WildFly | Executable JAR with embedded Tomcat |

## Getting Started

### Prerequisites

- **For Legacy App**:
  - Java 8 JDK
  - Maven 3.6+
  - Docker and Docker Compose
  - WildFly 20 (via Docker)

- **For Modern App**:
  - Java 17 JDK
  - Maven 3.9+
  - Docker and Docker Compose

### Clone the Repository

```bash
git clone https://github.com/miliariadnane/ejb-to-springboot-migration-guide.git
cd ejb-to-springboot-migration-guide
```

## Running the Applications

### Legacy EJB Application

**Step 1: Start with Docker Compose (Recommended)**

```bash
cd legacy-ecommerce

# Build and start services (Oracle DB + WildFly)
docker-compose up -d --build

# Wait for services to be ready (2-3 minutes for WildFly deployment)
docker logs legacy-wildfly -f
```

**Step 2: Verify Application is Running**

```bash
curl http://localhost:8080/api/customers
# [] (empty array)
```

**Application URLs:**
- **API Base:** `http://localhost:8080`
- **WildFly Console:** `http://localhost:9990` (admin/admin123)
- **Oracle DB:** `localhost:1521` (system/Oracle123)

**Step 3: Test the APIs**

testing guide with examples: [`legacy-ecommerce/API-TESTING.md`](legacy-ecommerce/API-TESTING.md)

---

### Modern Spring Boot Application

**Step 1: Start with Docker Compose (Recommended)**

```bash
cd modern-ecommerce

docker-compose up -d --build

# Wait for services to be ready (60-90 seconds)
docker logs modern-ecommerce-app -f
```

**Step 2: Verify Application is Running**

```bash
curl http://localhost:8081/actuator/health
# Should return: {"status":"UP"}
```

**Application URLs:**
- **API Base:** `http://localhost:8081`
- **Health Check:** `http://localhost:8081/actuator/health`
- **Metrics:** `http://localhost:8081/actuator/metrics`
- **Oracle DB:** `localhost:1522` (ecommerce/ecommerce123)

**Step 3: Test the APIs**

testing guide with examples: [`modern-ecommerce/TESTING.md`](modern-ecommerce/TESTING.md)

**Configure Database Connection:**

Set environment variables or edit `application.yml`:
```bash
export DB_HOST=localhost
export DB_PORT=1521
export DB_NAME=XEPDB1
export DB_USER=ecommerce
export DB_PASSWORD=ecommerce123
```

---

## Support

Show your support by:

- ⭐ Starring this repository. And we will be happy together :)
- 🤲 Making a duaa for me and my parents
- 🐛️ Reporting bugs or submitting pull requests to fix them
- 📢️ Suggesting new features through issues or pull requests


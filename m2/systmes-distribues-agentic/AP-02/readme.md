# AP-02 — Agentic Microservices Billing App

Practical Activity N°2 (*Systèmes Distribués & Architectures Agentiques* — Prof. Mohamed Youssfi).
A Spring Boot microservices setup for managing customers, products, and invoices, wired up with Eureka discovery, Spring Cloud Config, dynamic Gateway routing, Resilience4j circuit breakers, MCP servers, a local Ollama conversational agent (REST + Telegram/Discord bots), and an Angular 22 frontend.

---

## Stack & Services

| Service | Port | What it does |
| :--- | :---: | :--- |
| `discovery-service` | `8761` | Netflix Eureka service registry |
| `config-service` | `9999` | Centralized config server backed by `config-repo` |
| `gateway-service` | `8888` | Spring Cloud Gateway (dynamic service discovery routing + CORS) |
| `customer-service` | `8081` | Customer CRUD (Spring Data REST + H2) & MCP tools |
| `inventory-service` | `8082` | Product catalog CRUD (Spring Data REST + H2) & MCP tools |
| `billing-service` | `8083` | Invoice aggregation via OpenFeign + Resilience4j fallback & MCP tools |
| `ai-agent-service` | `8085` | Spring AI agent (`qwen3:14b` via Ollama) connected to all 3 MCP servers + Telegram/Discord bots |
| `angular-front` | `4200` | Angular 22 standalone frontend using Signals |

---

## Quick Start

1. **Infra & Core Services** (start in order):

   ```bash
   ./mvnw -pl discovery-service spring-boot:run
   ./mvnw -pl config-service spring-boot:run
   ./mvnw -pl customer-service spring-boot:run
   ./mvnw -pl inventory-service spring-boot:run
   ./mvnw -pl billing-service spring-boot:run
   ./mvnw -pl gateway-service spring-boot:run
   ```

2. **AI Agent & Bots** (make sure Ollama is running with `qwen3:14b`):

   ```bash
   export TELEGRAM_BOT_TOKEN="your-telegram-token"
   export DISCORD_BOT_TOKEN="your-discord-token" # optional
   ./mvnw -pl ai-agent-service spring-boot:run
   ```

3. **Angular UI**:

   ```bash
   cd angular-front && npm install && npm start
   ```

---

## Screenshots & Demos

### 1. Gateway Routing & Core Microservices (`customer-service` & `inventory-service`)

Dynamic routing through port `8888` returning seeded customers and products with exposed IDs.

![Gateway Customers and Products](./screenshots/01-gateway-customers-products.png)

### 2. Eureka Service Registry

All microservices registered and healthy (`UP`) on `http://localhost:8761`.

![Eureka Dashboard](./screenshots/02-eureka-dashboard.png)

### 3. Spring Cloud Config Server

Centralized properties served from `config-repo` on port `9999`.

![Config Server](./screenshots/03-config-server.png)

### 4. Billing Service, OpenFeign & Resilience4j Fallback

Full invoice hydration (`customer` + `productItems` + `total`) and graceful fallback when `customer-service` is down.

![Full Bill and Resilience4j Fallback](./screenshots/04-full-bill-ok-%26-resilience4j-fallback.png)

### 5. MCP Tools & Conversational AI Agent (Ollama)

Streamable HTTP MCP tools exposed by the microservices and queried by `ai-agent-service`.

![MCP Inspector Tools](./screenshots/05-mcp-inspector-tools.png)

![AI Agent REST Endpoint](./screenshots/06-ai-agent-rest.png)

### 6. Telegram Bot Demo (Multi-Turn Memory + Cross-Service MCP Calls)

![Telegram Bot Demo](./screenshots/telegram-capture.gif)

### 7. Angular 22 Frontend Client

#### Customers View

![Angular Customers](./screenshots/07-angular-customers.png)

#### Customer Bills View

![Angular Bills](./screenshots/08-angular-bills.png)

#### Bill Details View

![Angular Bill Details](./screenshots/09-angular-bill-details.png)
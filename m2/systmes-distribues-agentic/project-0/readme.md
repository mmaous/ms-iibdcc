# Agentic E-Banking Microservices Platform (`ebank-agentic-platform`)

**Project Report (*Compte Rendu*) — Distributed Systems & Agentic AI Architecture**

---

## 1. Executive Summary & Objectives

This project implements an end-to-end **Agentic Microservices Architecture** for an e-banking domain (`eBank`). The system bridges classical cloud-native microservice patterns (**Spring Boot 4.1.2**, **Spring Cloud**, **Eureka**, **OpenFeign**, **Resilience4j**, **API Gateway**) with modern generative AI orchestration using **Spring AI** and the **Model Context Protocol (MCP)**.

The implementation is structured into two core phases:
1. **Part 1 — Distributed Microservices & Fault Tolerance:** Designing loosely coupled banking and customer services with service discovery, synchronous inter-service communication, circuit-breaker resilience, centralized API routing, and OpenAPI/Swagger documentation.
2. **Part 2 — Agentic AI, MCP Integration & Multi-Channel Chatbots:** Exposing core banking business operations as standardized MCP tools over Streamable HTTP, connecting an LLM-powered autonomous agent (`ms-agent`) with stateful conversational memory, and delivering the assistant across **REST/SSE**, **Telegram**, and **Discord** clients.

---

## 2. System Architecture

```mermaid
graph TD
    subgraph Clients [External Clients & Channels]
        REST[REST / SSE Client & Swagger-UI]
        TG[Telegram Bot Client]
        DC[Discord Bot Client]
        INSP[MCP Inspector Client]
    end

    subgraph Infra [Spring Cloud Infrastructure]
        GW[ms-gateway :9999]
        DISC[ms-discovery / Eureka :8761]
    end

    subgraph Services [Business & Agentic Microservices]
        CUST[ms-customer :8081]
        BANK[ms-ebank :8082 / MCP Server]
        AGENT[ms-agent :8085 / MCP Client]
    end

    subgraph Runtime [LLM Runtime & Persistence]
        OLLAMA[Local Ollama - qwen3:14b]
        OPENAI[OpenAI Cloud API]
        H2[(H2 In-Memory Databases)]
    end

    REST -->|HTTP / SSE| GW
    GW --> DISC
    GW --> CUST
    GW --> BANK
    GW --> AGENT

    TG <-->|Long Polling| AGENT
    DC <-->|WebSocket Gateway| AGENT
    INSP <-->|Streamable HTTP /mcp| BANK

    CUST -.->|Registers| DISC
    BANK -.->|Registers| DISC
    AGENT -.->|Registers| DISC
    GW -.->|Registers| DISC

    BANK -->|OpenFeign + Resilience4j| CUST
    BANK --> H2
    CUST --> H2

    AGENT -->|MCP Client /mcp| BANK
    AGENT -->|ChatClient + ChatMemory| OLLAMA
    AGENT -.->|Property Switch| OPENAI
```

### Microservices & Port Allocation

| Service | Artifact ID | Port | Responsibilities |
| :--- | :--- | :--- | :--- |
| **Discovery Service** | `ms-discovery` | `8761` | Spring Cloud Netflix Eureka Server for dynamic service registration and lookup. |
| **Customer Service** | `ms-customer` | `8081` | Manages customer profiles (`id`, `name`, `email`) backed by Spring Data JPA & H2. |
| **eBank Service** | `ms-ebank` | `8082` | Manages bank accounts (`CURRENT_ACCOUNT`, `SAVING_ACCOUNT`), credit/debit ledger transactions, OpenFeign client, and **MCP Server** (`/mcp`). |
| **API Gateway** | `ms-gateway` | `9999` | Spring Cloud Gateway (WebFlux) providing dynamic Eureka route discovery and centralized Global CORS. |
| **AI Agent Service** | `ms-agent` | `8085` | Spring AI autonomous agent (`ChatClient`), **MCP Client**, conversational memory, REST/SSE API, Telegram Bot, and Discord Bot. |

---

## 3. Part 1: Distributed Microservices & Fault Tolerance

### 3.1 Service Implementation
* **`ms-discovery`:** Configured with `@EnableEurekaServer` in standalone mode (`register-with-eureka=false`, `fetch-registry=false`).
* **`ms-customer`:** Exposes CRUD operations under `/api/customers` and seeds initial customer records (`C01`, `C02`).
* **`ms-ebank`:** Implements `Account` and `AccountTransaction` entities with `@Transactional` service methods (`saveNewAccount`, `creditAccount`, `debitAccount`, `getTransactionsByAccount`). Enforces domain invariants via custom runtime exceptions (`AccountNotFoundException`, `BalanceNotSufficientException`, `NegativeAmountException`) handled globally by `@RestControllerAdvice`.

### 3.2 Inter-Service Communication & Resilience
* **OpenFeign (`CustomerRestClient`):** Declarative HTTP client in `ms-ebank` targeting `MS-CUSTOMER` via Eureka service IDs to hydrate transient `Customer` details on account queries.
* **Resilience4j Circuit Breaker:** Protects `@FeignClient` calls with `@CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")`. If `ms-customer` becomes unreachable, `ms-ebank` degrades gracefully by returning a fallback customer object instead of propagating HTTP `500` errors.

### 3.3 API Gateway & API Documentation
* **`ms-gateway`:** Uses `spring.cloud.gateway.server.webflux.discovery.locator.enabled=true` with `lower-case-service-id=true` so downstream services are accessible through a single entrypoint (`http://localhost:9999/ms-ebank/**`, `http://localhost:9999/ms-customer/**`, `http://localhost:9999/ms-agent/**`).
* **Swagger / OpenAPI:** Integrated `springdoc-openapi-starter-webmvc-ui` on `ms-customer` (`http://localhost:8081/swagger-ui/index.html`) and `ms-ebank` (`http://localhost:8082/swagger-ui/index.html`).
* **Verification Artifacts:** Terminal snapshots captured via `termshot` are archived under `docs/partie-1/`.

---

## 4. Part 2: Agentic AI, MCP & Multi-Channel Integration

### 4.1 Spring AI Agent (`ms-agent`)
* **LLM Agnosticism:** Configured to run locally against **Ollama** (`qwen3:14b` on `http://localhost:11434`) with property-based switching (`spring.ai.model.chat`) to **OpenAI** without modifying Java code.
* **Conversational Memory:** Attaches `MessageChatMemoryAdvisor` backed by `MessageWindowChatMemory` (20-message sliding window) keyed by `conversationId` to support multi-turn contextual follow-ups across channels.

### 4.2 Model Context Protocol (MCP) Server & Client
* **MCP Server (`ms-ebank`):** Configured `spring-ai-starter-mcp-server-webmvc` with `protocol=STREAMABLE` on `/mcp`. Six banking operations are exposed using `@McpTool` and `@McpArg`:
  1. `getAllAccounts`
  2. `getAccountById`
  3. `saveNewAccount`
  4. `creditAccount`
  5. `debitAccount`
  6. `getTransactionsByAccount`
* **Standalone MCP Validation:** Tested directly against `http://localhost:8082/mcp` using `@modelcontextprotocol/inspector` (`tools/list` and `tools/call`) prior to LLM integration.
* **MCP Client (`ms-agent`):** Configured `spring-ai-starter-mcp-client` connected to `http://localhost:8082` and injected `ToolCallbackProvider` into `ChatClient`, enabling the LLM to autonomously plan and execute banking actions.

### 4.3 Multi-Channel Chatbot Delivery
* **REST & SSE Streaming (`AgentRestController`):**
  * `GET /api/agent/chat?query=...&conversationId=...` for synchronous Markdown-formatted responses.
  * `GET /api/agent/chatStream?query=...&conversationId=...` (`text/event-stream`) returning `Flux<String>` for real-time token streaming.
* **Telegram Bot (`TelegramBotHandler`):** Long-polling consumer mapping Telegram `chatId` (`tg-<chatId>`) to `conversationId` with typing indicators.
* **Discord Bot (`DiscordBotListener`):** JDA listener supporting both direct messages and server commands (`!ebank <query>`), mapping channel IDs (`discord-<channelId>`) to `conversationId` and chunking responses to respect Discord's 2,000-character message limit.

---

## 5. Runbook & Quick Start

### Prerequisites
* **Java 21** (Temurin / OpenJDK 21) & Maven Wrapper (`./mvnw`)
* **Ollama** running locally (`ollama pull qwen3:14b`)
* **Node.js** (for `@modelcontextprotocol/inspector`)
* Optional bot tokens: `TELEGRAM_BOT_TOKEN` and `DISCORD_BOT_TOKEN`

### Startup Sequence
Start each microservice in order from its respective directory:

```bash
# 1. Service Registry (Port 8761)
cd ms-discovery && ./mvnw spring-boot:run

# 2. Customer Microservice (Port 8081)
cd ms-customer && ./mvnw spring-boot:run

# 3. eBank Microservice & MCP Server (Port 8082)
cd ms-ebank && ./mvnw spring-boot:run

# 4. API Gateway (Port 9999)
cd ms-gateway && ./mvnw spring-boot:run

# 5. AI Agent & Multi-Channel Bots (Port 8085)
export TELEGRAM_BOT_TOKEN="your-telegram-token"
export DISCORD_BOT_TOKEN="your-discord-token"
cd ms-agent && ./mvnw spring-boot:run
```

### Sample Interaction Prompts
* *"List all bank accounts with their owner names, types, balances, and currencies in a table."*
* *"Credit Salma Berrada's EUR account by 1500 EUR and confirm the new balance."*
* *"Create a new SAVING_ACCOUNT in MAD with an initial balance of 10000 for customer C02."*
* *"Show the transaction history for Yassine Mansouri's current account."*

---

## 6. Conclusion & Perspectives

This architecture demonstrates how **Model Context Protocol (MCP)** decouples AI reasoning from domain microservice implementation: microservices expose clean, self-describing tool contracts while the Spring AI agent orchestrates multi-step workflows across REST, Telegram, and Discord.

**Future Enhancements:**
* **Reactive Frontend:** Build the Angular 21 client consuming `/chatStream` with Signals, HTTP loading interceptors, and `ngx-markdown`.
* **Security:** Secure the API Gateway and MCP endpoints using Spring Security + OAuth2 / Keycloak JWT propagation.
* **Persistence:** Replace H2 in-memory databases and in-memory chat windows with PostgreSQL and JDBC/Redis `ChatMemoryRepository`.
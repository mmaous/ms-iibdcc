graph TD
    subgraph Clients
        Web[Angular 21 Web App]
        Ext[Telegram / Discord Bots]
    end

    subgraph Spring_Cloud_Infra [Spring Cloud Infrastructure]
        GW[Spring Cloud Gateway :9999]
        Disc[Eureka Discovery Service :8761]
    end

    subgraph Microservices
        Cust[Customer Service]
        Bank[eBank Service :8082]
        Agent[eBank AI Agent :8085]
    end

    subgraph AI_And_Data [LLMs & Persistence]
        LLM[OpenAI GPT-4 / Local Ollama]
        H2[(H2 In-Memory DBs)]
    end

    Web -->|HTTP / SSE Stream| GW
    Ext --> Agent
    GW --> Disc
    GW --> Cust
    GW --> Bank
    GW --> Agent

    Cust -.->|Registers| Disc
    Bank -.->|Registers| Disc
    Agent -.->|Registers| Disc

    Bank --> H2
    Agent -->|MCP Client Streamable HTTP| Bank
    Agent -->|MCP Client| Cust
    Agent -->|ChatClient + ChatMemory| LLM

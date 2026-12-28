# Activité Pratique N°4 - KAFKA

## Services & Topics

| Service | Port | Topics / Store | Role |
|---|---|---|---|
| `producer-service` | `8081` | `-> T2` | `GET /publish?name=P1&topic=T2` publishes `PageEvent` via `StreamBridge` |
| `consumer-service` | headless | `T2 ->` | Logs consumed `PageEvent` records |
| `supplier-service` | headless | `-> T3` | Emits random `PageEvent` (`P1`/`P2`) every 200 ms |
| `analytics-service` | `8084` | `T3 -> count-store -> T4` | 5s tumbling window (Kafka Streams) + `GET /analytics` SSE |
| `web-ui-service` | `8085` | SSE `<- :8084/analytics` | Serves `static/index.html` (SmoothieJS live chart) |

## Test Evidence

### 1. Podman Containers (`bdcc-zookeeper` & `bdcc-kafka-broker`)
![Podman ps showing Zookeeper and Kafka broker running](screenshots/01-podman-ps.png)

### 2. Part 2 CLI Round-Trip on Topic `T1`
![Non-interactive producer and consumer test on T1](screenshots/02-t1-cli-test.png)

### 3. Multi-Module Structure & Maven Compile (Boot 4.1.3 / Cloud 2025.1.5)
![Five service modules and root Maven BUILD SUCCESS](screenshots/03-structure-and-build.png)

### 4. `producer-service` REST Publish & Topic `T2` Verification
![REST publish P1/P2 responses and matching T2 JSON messages](screenshots/04-producer-rest-t2.png)

### 5. `consumer-service` Logs (`PageEvent` on `T2`)
![consumer-service logging P1 and P2 PageEvent banners](screenshots/05-consumer-service-logs.png)

### 6. `supplier-service` Stream on Topic `T3`
![Console consumer displaying PageEvent JSON on T3](screenshots/06-supplier-t3.png)

### 7. `analytics-service` Kafka Streams Windowed Output on Topic `T4`
![T4 console consumer with String key and Long count values](screenshots/07-analytics-t4-streams.png)

### 8. `analytics-service` SSE Endpoint & CORS Header
![curl SSE response on :8084/analytics with Access-Control-Allow-Origin](screenshots/08-analytics-sse-cors.png)

### 9. Kafka Topics (`T1`–`T4` & `count-store` Internal Topics)
![Kafka topics list including T1-T4 and count-store changelog/repartition](screenshots/09-kafka-topics.png)

### 10. `web-ui-service` Live SmoothieJS Chart (`:8085/index.html`)
![Web UI displaying live P1 and P2 SmoothieJS analytics chart](screenshots/10-web-ui-analytics.png)

# Ticket Reservation Pipeline

A distributed ticket-booking system for managing events, reserving seats, and searching event data. The repository combines Spring Boot microservices with a Cassandra-to-Elasticsearch change-data-capture pipeline.

**Stack:** Java 21, Spring Boot 4.2, Spring Cloud 2026, Cassandra 5, Kafka, Debezium, Logstash, Elasticsearch 9, Kibana 9, Docker Compose

## System at a glance

```mermaid
flowchart LR
    Client[Client / curl]

    subgraph Entry["Service discovery and routing"]
        Gateway[Spring Cloud Gateway<br/>:8088]
        Eureka[Eureka Registry<br/>:8761]
    end

    subgraph Applications["Application services"]
        Event[Event Service<br/>:8080]
        Booking[Booking Service<br/>:8082]
        Search[Search Service<br/>:8081]
    end

    subgraph Source["System of record"]
        Cassandra[(Cassandra<br/>cql_pratice.events)]
    end

    subgraph Sync["Search synchronization"]
        Debezium[Debezium Cassandra]
        Kafka[(Kafka)]
        Logstash[Logstash]
        Elastic[(Elasticsearch<br/>events index)]
    end

    Kibana[Kibana<br/>:5601]

    Client --> Gateway
    Gateway -. service discovery .-> Eureka
    Gateway -->|/events, /eventServiceFeignClient| Event
    Gateway -->|/booking| Booking
    Gateway -->|/v1/search, /internal/v1/events| Search
    Booking -->|Feign| Event

    Event -->|CRUD| Cassandra
    Cassandra -->|CDC commit log| Debezium
    Debezium -->|change events| Kafka
    Kafka --> Logstash
    Logstash -->|insert, update, delete| Elastic
    Search -->|search / index| Elastic
    Kibana --> Elastic
```

## Components

| Component | Responsibility | Port |
|---|---|---:|
| API Gateway | Routes external HTTP requests to registered services | 8088 |
| Eureka | Holds service instances for discovery and load-balanced routing | 8761 |
| Event Service | Creates, reads, updates, and deletes events; validates seat availability | 8080 |
| Booking Service | Booking-facing API backed by a Feign client to the Event Service | 8082 |
| Search Service | Full-text and filtered event search; internal Elasticsearch indexing API | 8081 |
| Cassandra | Source-of-record event data | 9042 |
| Debezium | Streams Cassandra CDC changes into Kafka | 8000 |
| Kafka | Durable transport for event change records | 9092 |
| Logstash | Transforms Debezium messages and synchronizes Elasticsearch | — |
| Elasticsearch | Search and filtering engine | 9200 |
| Kibana | Elasticsearch inspection and query UI | 5601 |

## Request flows

### Event management

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway
    participant E as Event Service
    participant CS as Cassandra
    participant D as Debezium
    participant K as Kafka
    participant L as Logstash
    participant ES as Elasticsearch

    C->>G: POST /events
    G->>E: route request
    E->>CS: insert event
    CS-->>D: CDC change
    D->>K: publish change
    K->>L: consume change
    L->>ES: upsert event document
    E-->>C: created event
```

Writes are completed in Cassandra first. Search synchronization is asynchronous: Elasticsearch may briefly lag behind Cassandra.

### Search

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway
    participant S as Search Service
    participant ES as Elasticsearch

    C->>G: GET /v1/search?q=music&location=bengaluru
    G->>S: load-balanced route
    S->>ES: boolean and full-text query
    ES-->>S: matching event IDs
    S-->>C: paginated IDs and total count
```

The public search response contains event IDs, metadata, and page counts. Use the Event Service to retrieve complete event and seat details.

### Seat reservation

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway
    participant B as Booking Service
    participant E as Event Service
    participant CS as Cassandra

    C->>G: GET /booking?eventId=...&requestedSeats=A1
    G->>B: route request
    B->>E: Feign PUT /eventServiceFeignClient/{id}
    E->>CS: load event seats
    CS-->>E: event and seat map
    E-->>B: reservation response or unavailable error
    B-->>C: reservation response
```

## Data model

### Cassandra event

The source table is `cql_pratice.events`.

| Field | Cassandra type | Description |
|---|---|---|
| `id` | UUID | Primary key |
| `name` | text | Event name |
| `description` | text | Event description |
| `venue` | text | Venue name |
| `location` | text | City or area |
| `eventdate` | text | Date in `yyyy-MM-dd` format |
| `artistid` | text | Artist identifier |
| `seats` | map<text, boolean> | Seat ID to availability |

The CDC pipeline maps `artistid` to `artistId` and `eventdate` to `eventDate`. It converts the Cassandra seat map into an Elasticsearch array containing only available seat IDs.

Example Cassandra-to-search result:

```json
// Cassandra
{"A1": true, "A2": false, "A3": true}

// Elasticsearch
["A1", "A3"]
```

### Elasticsearch event document

| Field | Elasticsearch type |
|---|---|
| `id`, `artistId` | keyword |
| `name`, `description` | text |
| `venue` | text plus keyword subfield |
| `location` | keyword, lowercase-normalized |
| `eventDate` | date |
| `seats` | keyword array |

## Repository layout

```text
.
├── event-service/                 Source-of-record event CRUD and seat checks
├── BookingService/FiguringOut/    Booking API and Feign client
├── search-service/                Elasticsearch search and indexing API
├── Eureka/                        Eureka service registry
├── FiguringOut - gateway/FiguringOut/
│                                  Spring Cloud API gateway
├── debezium/                      Cassandra CDC connector
├── logstash/pipeline/cdc.conf     CDC transformation and Elasticsearch sink
├── docs/event-search-cdc.md       CDC implementation reference
├── docker-compose.yml             Complete runtime stack
├── docker-compose.build.yml       Source-build override
└── .github/workflows/             CI and image publishing
```

## Run with Docker

### Requirements

- Docker Desktop or Docker Engine with Docker Compose
- Approximately 8 GB of available memory
- JDK 21 is not required when using published images

### Start

```bash
git clone https://github.com/acharnikhil72-commits/pipeline.git
cd pipeline
docker compose up -d
docker compose ps
```

The first start downloads and initializes Cassandra, Kafka, Elasticsearch, Logstash, Kibana, and all application images. Wait for the containers to become healthy, then verify the APIs:

```bash
curl http://localhost:8088/events
curl "http://localhost:8088/v1/search"
```

### Service URLs

| Interface | URL |
|---|---|
| Gateway | http://localhost:8088 |
| Eureka | http://localhost:8761 |
| Events direct | http://localhost:8080/events |
| Search direct | http://localhost:8081/v1/search |
| Booking direct | http://localhost:8082/booking |
| Elasticsearch | http://localhost:9200 |
| Kibana | http://localhost:5601 |

### Build from source

```bash
docker compose -f docker-compose.yml -f docker-compose.build.yml up -d --build
```

The override builds the Eureka, gateway, event, booking, search, and Debezium components instead of pulling their published images.

### Stop

```bash
docker compose down
```

Use `docker compose down -v` only when you also want to delete Cassandra, Kafka, Debezium, and Elasticsearch data.

## API quick reference

### Event Service

| Method | Gateway route | Purpose |
|---|---|---|
| `POST` | `/events` | Create an event |
| `GET` | `/events` | List events |
| `GET` | `/events/{id}` | Get an event |
| `PUT` | `/events/{id}` | Replace event fields |
| `DELETE` | `/events/{id}` | Delete an event |
| `PUT` | `/eventServiceFeignClient/{id}?requestedSeats=A1&requestedSeats=A2` | Internal seat check |

Create an event:

```bash
curl -X POST http://localhost:8088/events \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Music Night",
    "description": "Live set",
    "venue": "Phoenix Arena",
    "location": "Bengaluru",
    "eventDate": "2027-01-15",
    "artistId": "a1",
    "seats": {"A1": true, "A2": true, "A3": false}
  }'
```

### Search Service

| Method | Gateway route | Purpose |
|---|---|---|
| `GET` | `/v1/search?q=&location=&date=&page=&size=` | Search event IDs |
| `GET` | `/internal/v1/events?page=&size=` | List indexed event documents |
| `PUT` | `/internal/v1/events/{id}` | Upsert an event document |
| `POST` | `/internal/v1/events/bulk` | Bulk upsert event documents |
| `DELETE` | `/internal/v1/events/{id}` | Delete an indexed event |

Search parameters:

| Parameter | Default | Constraint |
|---|---:|---|
| `q` | none | Full-text match across name, description, and venue |
| `location` | none | Exact match, case-insensitive |
| `date` | none | `yyyy-MM-dd` |
| `page` | 0 | Zero-based |
| `size` | 10 | 1 through 50 |

```bash
curl "http://localhost:8088/v1/search?q=music&location=bengaluru&date=2027-01-15&page=0&size=10"
```

### Booking Service

```bash
curl "http://localhost:8088/booking?eventId=<UUID>&requestedSeats=A1&requestedSeats=A2"
```

Example response:

```json
{
  "eventId": "<UUID>",
  "eventName": "Music Night",
  "venue": "Phoenix Arena",
  "artistId": "a1",
  "reservedSeats": ["A1", "A2"],
  "availableSeats": null
}
```

## Development

Start infrastructure without the application containers:

```bash
docker compose up -d cassandra cassandra-init kafka debezium-cassandra \
  elasticsearch es-init logstash kibana
```

Run a service locally:

```bash
cd event-service && ./mvnw spring-boot:run
cd search-service && ./mvnw spring-boot:run
cd BookingService/FiguringOut && ./mvnw spring-boot:run
```

Run the service test suites:

```bash
(cd event-service && ./mvnw test)
(cd search-service && ./mvnw test)
(cd BookingService/FiguringOut && ./mvnw test)
(cd Eureka && ./mvnw test)
(cd "FiguringOut - gateway/FiguringOut" && ./mvnw test)
```

## End-to-end validation

GitHub Actions builds the complete source stack and runs `.github/scripts/smoke-test.sh`. It verifies create, CDC indexing, search, update, booking, gateway routing, and deletion.

Run it locally after the stack is ready:

```bash
bash .github/scripts/smoke-test.sh
```

Useful CDC checks:

```bash
# Kafka changes
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:29092 \
  --topic cassandra.cql_pratice.events \
  --from-beginning

# Elasticsearch documents
curl "http://localhost:9200/events/_search?pretty"

# Cluster health
curl "http://localhost:9200/_cluster/health?pretty"
```

## Reliability and consistency

- Cassandra is the source of record for event and seat data.
- Debezium streams Cassandra CDC changes to Kafka; Logstash indexes them in Elasticsearch.
- Search is eventually consistent with Cassandra by design.
- Logstash consumes from the beginning on a new consumer group and Debezium retains offsets across restarts.
- Deletes remove the corresponding Elasticsearch document.
- The one-node Docker setup is suitable for local development, not production HA.

## Current limitations

- The Booking Service does not currently persist a reservation transaction; the Event Service validates availability and returns a reservation response.
- No authentication or authorization is enabled. Elasticsearch security is disabled for local use.
- No payment processing or user/account service is included.
- The current Docker stack uses a single Cassandra, Kafka, and Elasticsearch node.
- The event search index is intentionally denormalized and may lag its Cassandra source.
- Internal search indexing endpoints are exposed through the gateway and should be restricted in production.
- Booking cache behavior and concurrent seat locking need transactional or optimistic-concurrency handling before production use.

## Troubleshooting

| Problem | Check |
|---|---|
| Service keeps restarting | `docker compose logs event-service` or the corresponding service |
| No Kafka topic | Confirm `cql_pratice.events` has CDC enabled and inspect `docker compose logs debezium-cassandra` |
| Event is missing from search | Check Kafka, Logstash, and Elasticsearch logs; wait for CDC propagation |
| Elasticsearch is missing an index | Inspect `docker compose ps`; wait for `es-init`, then restart Logstash if needed |
| Gateway cannot reach a service | Verify it is registered in Eureka at http://localhost:8761 |
| Port conflict | Stop the local service or container using ports 8080–8082, 8088, 8761, 9200, or 5601 |
| Cassandra data is stale | `docker compose down -v` recreates the local databases |

```bash
docker compose ps
docker compose logs --tail=100 event-service search-service booking-service
docker compose logs --tail=100 debezium-cassandra logstash
```

## Documentation

- [CDC pipeline details](docs/event-search-cdc.md)
- [Event Service notes](event-service/README.md)
- [Search Service reference](search-service/README.md)

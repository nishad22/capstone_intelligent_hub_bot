# 🧠 The Intelligence Hub

A Spring Boot AI Agent that combines **SQL (PostgreSQL)** and **Vector Search (PGVector)** to answer customer queries using real-time order data and PDF product manuals.

---

## Architecture

```
User Query (POST /api/chat)
        │
        ▼
  AgentService  ←──── System Prompt
        │
        ▼
  Spring AI (GPT-4o)
   decides which tools to call
        │
   ┌────┴────┐
   ▼         ▼
Tool A      Tool B
findOrder   searchManual
Status()    ()
   │         │
   ▼         ▼
PostgreSQL  PGVector
(Orders,    (PDF Chunks
 Customers,  Embeddings)
 Products)
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 21+ |
| Maven | 3.9+ |
| PostgreSQL | 15+ with pgvector extension |
| OpenAI API Key | Any tier |

---

## Step 1 — Enable pgvector extension

Connect to PostgreSQL and run:

```sql
CREATE DATABASE intelligence_hub;
\c intelligence_hub
CREATE EXTENSION IF NOT EXISTS vector;
```

---

## Step 2 — Set environment variable

```bash
export OPENAI_API_KEY=sk-your-key-here
```

---

## Step 3 — Configure application.yml

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/intelligence_hub
    username: postgres
    password: YOUR_PASSWORD
```

---

## Step 4 — Add PDF manuals

Place your PDF files in:

```
src/main/resources/manuals/
```

They will be automatically ingested into PGVector on startup.

---

## Step 5 — Build & Run

```bash
# Build the JAR
./gradlew clean build -x test

# Run the JAR directly
java -jar build/libs/intelligence-hub-0.0.1-SNAPSHOT.jar
```

Or run directly with the Gradle wrapper:

```bash
./gradlew bootRun
```

On Windows use `gradlew.bat` instead of `./gradlew`.

---

## API Endpoints

### POST /api/chat

```json
// Request
{
  "message": "What is the status of order ORD-1001?",
  "conversationId": "optional-session-id"
}

// Response
{
  "conversationId": "abc-123",
  "reply": "Order ORD-1001 for Alice Johnson (SmartRouter X500) is currently SHIPPED. Estimated delivery: 2024-01-20."
}
```

### POST /api/chat/stream

Same request body — returns `text/event-stream` for real-time token streaming.

### POST /api/admin/ingest-pdfs

Re-triggers PDF ingestion (useful after adding new manuals).

---

## Sample Queries to Test

| User Question | Tool Used |
|---|---|
| "What's the status of order ORD-1001?" | `findOrderStatus` |
| "How do I reset my router?" | `searchProductManual` |
| "My order ORD-1002 arrived broken, how do I fix it?" | **Both tools** |
| "What's the warranty on SecureCam Pro?" | `searchProductManual` |

---

## Project Structure

```
src/main/java/com/capstone/intelligencehub/
├── IntelligenceHubApplication.java
├── config/
│   ├── DataInitializer.java       # Seeds DB + triggers PDF ingestion
│   ├── VectorStoreConfig.java     # PGVector bean
│   └── GlobalExceptionHandler.java
├── controller/
│   ├── ChatController.java        # POST /api/chat  &  /api/chat/stream
│   └── AdminController.java       # POST /api/admin/ingest-pdfs
├── service/
│   ├── AgentService.java          # Core AI orchestration
│   ├── OrderService.java          # SQL lookup logic
│   ├── ProductManualService.java  # Vector search logic
│   └── PdfIngestionService.java   # PDF → chunks → embeddings → PGVector
├── tools/
│   └── AgentTools.java            # @Tool definitions exposed to the LLM
├── entity/
│   ├── Customer.java
│   ├── Product.java
│   └── Order.java
├── repository/
│   ├── CustomerRepository.java
│   ├── ProductRepository.java
│   └── OrderRepository.java
└── dto/
    ├── ChatRequest.java
    └── ChatResponse.java
```

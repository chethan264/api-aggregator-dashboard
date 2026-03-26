# Interview Preparation: Real-Time API Aggregator

Here are common interview questions related to this project, along with sample answers to help you explain your architectural choices confidently.

---

### Q1: Can you explain the architecture of your API Aggregator Dashboard?
**Answer:**
"I built a microservices-inspired architecture using Spring Boot as an API Gateway/Aggregator and React for the frontend. The Spring Boot backend exposes a single endpoint `/api/v1/dashboard` to the frontend. Internally, the `DashboardAggregatorService` uses `CompletableFuture` to concurrently fetch data from three distinct services: Weather, News, and Crypto. To ensure high availability and respect rate limits, I implemented caching for the outgoing requests, and wrapped the external calls in Resilience4j's Circuit Breaker and Rate Limiter to handle downstream failures gracefully."

### Q2: Why did you use `CompletableFuture` / Concurrency for the Aggregator?
**Answer:**
"If I fetched the data sequentially, the total response time would be the sum of the response times of all three external APIs (e.g., 200ms + 300ms + 250ms = 750ms). By using `CompletableFuture.supplyAsync()`, I execute all three requests in parallel, reducing the total response time to just the duration of the slowest API (e.g., ~300ms). This massively improves the performance and user experience."

### Q3: How does your system handle external API failures? What is the Circuit Breaker pattern?
**Answer:**
"I used the Circuit Breaker pattern via **Resilience4j**. If, for instance, the NewsAPI goes down or times out frequently, the circuit breaker 'opens' and stops sending requests to it, preventing the threads from hanging. Instead, it immediately calls my predefined fallback method, which returns default/cached data (e.g., 'News temporarily unavailable'). This ensures the dashboard still loads successfully with the Weather and Crypto data, providing partial functionality rather than a total system crash."

### Q4: Why did you implement Caching, and where does Redis fit in?
**Answer:**
"External APIs usually have strict rate limits (e.g., 100 requests per day on the free tier). To prevent exhausting this limit and to speed up identical requests, I annotated my service methods with Spring's `@Cacheable`. While I used Spring's simple concurrent hash map cache for local development ease, the system is fully prepared to use Redis. By simply hooking up `spring-boot-starter-data-redis` and pointing it to a Redis instance, it becomes a robust, distributed cache suitable for a scaled production environment."

### Q5: How resilient is this backend if it receives a sudden spike in traffic?
**Answer:**
"I implemented Rate Limiting using Resilience4j on the internal services to ensure my backend doesn't spam the external providers and get blacklisted. Additionally, the caching layer absorbs the majority of the identical read traffic. If the traffic exceeds my defined thresholds, the gateway will return 429 Too Many Requests cleanly, protecting the underlying infrastructure from being overwhelmed."

### Q6: If you were to scale this further, what would you add?
**Answer:**
"1. I would migrate the simple in-memory cache to a dedicated **Redis Cluster**.
 2. I would decouple the external fetching logic using an Event-Driven architecture (like **Apache Kafka** or RabbitMQ) where background workers constantly fetch and update Redis, and the `/dashboard` endpoint simply reads from Redis in O(1) time without ever making a live HTTP call.
 3. I would add **Spring Cloud Gateway** for proper load-balancing and routing if I break the core services into truly separate microservices instead of a monolithic aggregator."

### Q7: How did you implement Logging (Response times & Errors) without cluttering your core logic?
**Answer:**
"I used **Aspect-Oriented Programming (AOP)** by creating a `@Aspect` class (`LoggingAspect.java`). Instead of manually writing `logger.info()` inside every single API service method, I defined an `@Around` Pointcut that intercepts any method executed within the `service` package. This aspect automatically logs the exact method name, how many milliseconds it took to execute, and catches any exceptions to log them cleanly. It's a hallmark of **Clean Architecture** because my business logic remains completely free of boilerplate logging code."

### Q8: What is the benefit of adding the "Last Updated" timestamp to your gateway response?
**Answer:**
"From a UI/UX perspective, displaying a timestamp proves to the user that the data is real-time. In terms of System Design, it acts as a critical debugging metric. When evaluating the **Cache Hit vs Cache Miss** ratio, the timestamp allows the frontend to verify if it's receiving freshly fetched data from external APIs (timestamp changes) or if the response was cleanly served from the Redis/In-Memory Cache in O(1) time (timestamp remains identical across rapid refreshes)."

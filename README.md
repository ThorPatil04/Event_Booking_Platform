# Event Booking Platform

A real-time collaborative event/booking platform built with Spring Boot and Angular.
Demonstrates concurrency control, async messaging, real-time updates, and caching —
not just CRUD.

## Stack

- **Backend:** Spring Boot 3, Spring Security (JWT), Spring Data JPA, PostgreSQL, Redis, RabbitMQ, WebSocket (STOMP)
- **Frontend:** Angular 18, NgRx, RxJS, Angular Material
- **Infra:** Docker Compose, GitHub Actions CI

## Architecture

```
Angular client ──REST/JWT──> Spring Boot API ──> PostgreSQL
       │                          │            └─> Redis (cache, rate limit)
       └────WebSocket (STOMP)─────┘            └─> RabbitMQ ──> Email worker
```

## Local development

```bash
# 1. Start infra (Postgres, Redis, RabbitMQ)
docker compose -f docker/docker-compose.yml up -d

# 2. Run backend
cd backend
./mvnw spring-boot:run

# 3. Run frontend
cd frontend
npm install
ng serve
```

Backend runs on `http://localhost:8080`, frontend on `http://localhost:4200`.

## Project status

Day 1 of 30 — see `/docs/roadmap.md` for the full build plan.

## Key engineering decisions

- **Optimistic locking** (`@Version`) on the `Booking` entity to prevent double-booking
  under concurrent requests, with integration tests proving it under race conditions.
- **WebSocket broadcast** of seat availability so all connected clients see live updates.
- **RabbitMQ** decouples booking confirmation from email delivery (async, retryable).
- **Redis** caches hot event-availability reads and backs a rate limiter on the booking endpoint.

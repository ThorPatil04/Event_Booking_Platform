# 30-day build roadmap

One commit per day. Each commit should be a small, working increment.

## Week 1 — Foundation & auth
1. Init repo, monorepo structure, README skeleton
2. Spring Boot setup, Postgres connection, base entities
3. Spring Security + JWT auth (register/login)
4. Role-based authorization, refresh tokens
5. Angular setup, routing, auth module
6. Angular JWT interceptor, NgRx auth state
7. Docker Compose (Postgres, Redis, RabbitMQ)

## Week 2 — Core domain
8. Event CRUD APIs
9. Venue / seat-slot models
10. Angular event listing + search/filter UI
11. Event detail page + styling pass
12. Booking entity + reservation logic
13. Optimistic locking on bookings (`@Version`)
14. Unit tests for booking service, race-condition test

## Week 3 — Real-time, async, payments
15. WebSocket/STOMP config, broadcast availability
16. Angular WebSocket service, live seat map
17. Redis caching for availability reads
18. RabbitMQ producer: booking-confirmed event
19. Email worker consumer (async confirmation)
20. Stripe test-mode payment integration (backend)
21. Angular checkout flow + payment UI

## Week 4 — Admin, polish, deploy
22. Organizer dashboard APIs
23. Angular admin dashboard with charts
24. Rate limiting via Redis on booking endpoint
25. Integration tests with Testcontainers
26. Frontend unit tests (Jasmine/Karma)
27. GitHub Actions CI
28. Error handling polish, global exception handler
29. Deploy backend + frontend, env config
30. Final README pass, architecture diagram, demo link

package com.eventbooking.service;

import com.eventbooking.entity.Event;
import com.eventbooking.entity.User;
import com.eventbooking.repository.EventRepository;
import com.eventbooking.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Proves the core claim of this project: when N concurrent requests race
 * to book more seats than are available, exactly the number of seats
 * available get booked — never more. This is the test that backs up the
 * "optimistic locking prevents overbooking" line in the README.
 *
 * Run with: ./mvnw test -Dtest=BookingServiceConcurrencyTest
 * Requires a running Postgres (see docker/docker-compose.yml) or a
 * Testcontainers profile — wire that up on Day 25 per the roadmap.
 */
@SpringBootTest
class BookingServiceConcurrencyTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void concurrentBookingsNeverExceedAvailableSeats() throws InterruptedException {
        Event event = new Event();
        event.setTitle("Concurrency test event");
        event.setTotalSeats(10);
        event = eventRepository.save(event);
        final String eventId = event.getId();

        int threadCount = 20; // 20 users racing for 10 seats, 1 seat each
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger();

        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            pool.submit(() -> {
                User user = new User();
                user.setEmail("racer" + idx + "@test.com");
                user.setPasswordHash("x");
                userRepository.save(user);

                ready.countDown();
                try {
                    go.await();
                    bookingService.reserveSeats(eventId, user, 1);
                    successCount.incrementAndGet();
                } catch (Exception ignored) {
                    // expected for requests that lose the race
                }
            });
        }

        ready.await();
        go.countDown(); // release all threads at once
        pool.shutdown();
        pool.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS);

        assertEquals(10, successCount.get(), "Exactly 10 of 20 concurrent bookings should succeed");
    }
}

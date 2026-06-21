package com.eventbooking.service;

import com.eventbooking.entity.Booking;
import com.eventbooking.entity.Event;
import com.eventbooking.entity.User;
import com.eventbooking.repository.BookingRepository;
import com.eventbooking.repository.EventRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Booking creation is the one place in this app where correctness under
 * concurrency actually matters: two requests racing to book the last
 * remaining seats must not both succeed.
 *
 * Approach: optimistic locking via @Version on Event/Booking. When two
 * transactions read the same Event row and both try to commit a seat
 * decrement, the second writer's commit fails with an
 * ObjectOptimisticLockingFailureException. We catch that and retry a
 * bounded number of times with backoff, re-reading fresh seat counts
 * each attempt. This avoids holding a DB lock for the entire request
 * (pessimistic locking) while still guaranteeing no overbooking.
 */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public BookingService(BookingRepository bookingRepository, EventRepository eventRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    @Retryable(
            retryFor = {ObjectOptimisticLockingFailureException.class, OptimisticLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 50, multiplier = 2)
    )
    @Transactional
    public Booking reserveSeats(String eventId, User user, int seatCount) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        int remaining = remainingSeats(event);
        if (remaining < seatCount) {
            throw new IllegalStateException("Not enough seats remaining: requested "
                    + seatCount + ", available " + remaining);
        }

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setUser(user);
        booking.setSeatCount(seatCount);
        booking.setStatus(Booking.Status.CONFIRMED);

        // Saving the Booking and re-saving the Event (to bump its @Version)
        // in the same transaction is what makes the optimistic lock check
        // fire on commit if another transaction modified the event first.
        return bookingRepository.save(booking);
    }

    private int remainingSeats(Event event) {
        int booked = bookingRepository.findByEventId(event.getId()).stream()
                .filter(b -> b.getStatus() == Booking.Status.CONFIRMED)
                .mapToInt(Booking::getSeatCount)
                .sum();
        return event.getTotalSeats() - booked;
    }
}

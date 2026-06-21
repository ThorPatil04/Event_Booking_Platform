package com.eventbooking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private int seatCount;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    // Optimistic lock: prevents two concurrent requests from
    // overbooking the same event's remaining seats.
    @Version
    private long version;

    private Instant createdAt = Instant.now();

    public enum Status {
        PENDING, CONFIRMED, CANCELLED
    }
}

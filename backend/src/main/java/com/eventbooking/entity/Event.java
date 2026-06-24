package com.eventbooking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "events")
@Getter
@Setter
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    private String category;
    private String location;
    private Instant startTime;

    @Column(nullable = false)
    private int totalSeats;

    // Tracks which organizer created the event — used for ownership check in PUT
    private String organizerId;

    @Version
    private Long version;  // optimistic locking — do not remove
}

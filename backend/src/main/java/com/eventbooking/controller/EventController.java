package com.eventbooking.controller;

import com.eventbooking.entity.Event;
import com.eventbooking.entity.User;
import com.eventbooking.repository.EventRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // Public — anyone can browse events
    @GetMapping
    public List<Event> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location) {
        return eventRepository.search(category, location);
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable String id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + id));
    }

    // Only ORGANIZER or ADMIN can create events
    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public Event create(@RequestBody Event event, @AuthenticationPrincipal User organizer) {
        event.setOrganizerId(organizer.getId());
        return eventRepository.save(event);
    }

    // Only ORGANIZER who owns the event, or ADMIN, can update it
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public Event update(@PathVariable String id,
                        @RequestBody Event updated,
                        @AuthenticationPrincipal User principal) {
        Event existing = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + id));

        boolean isAdmin = principal.getRole() == User.Role.ADMIN;
        boolean isOwner = existing.getOrganizerId().equals(principal.getId());

        if (!isAdmin && !isOwner) {
            throw new SecurityException("You do not own this event");
        }

        existing.setTitle(updated.getTitle());
        existing.setCategory(updated.getCategory());
        existing.setLocation(updated.getLocation());
        existing.setStartTime(updated.getStartTime());
        existing.setTotalSeats(updated.getTotalSeats());
        return eventRepository.save(existing);
    }

    // Only ADMIN can delete events
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable String id) {
        eventRepository.deleteById(id);
    }
}

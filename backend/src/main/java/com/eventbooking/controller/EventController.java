package com.eventbooking.controller;

import com.eventbooking.entity.Event;
import com.eventbooking.repository.EventRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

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

    @PostMapping
    public Event create(@RequestBody Event event) {
        return eventRepository.save(event);
    }
}

package com.eventbooking.controller;

import com.eventbooking.dto.BookingDtos.*;
import com.eventbooking.entity.Booking;
import com.eventbooking.entity.User;
import com.eventbooking.repository.BookingRepository;
import com.eventbooking.service.BookingService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    public BookingController(BookingService bookingService, BookingRepository bookingRepository) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    // Any authenticated user can book
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public BookingResponse create(@RequestBody CreateBookingRequest req,
                                  @AuthenticationPrincipal User user) {
        Booking booking = bookingService.reserveSeats(req.eventId(), user, req.seatCount());
        return toResponse(booking);
    }

    // Users can see their own bookings
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public List<BookingResponse> myBookings(@AuthenticationPrincipal User user) {
        return bookingRepository.findByUserId(user.getId())
                .stream().map(this::toResponse).toList();
    }

    // Organizer/Admin can see all bookings for an event
    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public List<BookingResponse> byEvent(@PathVariable String eventId) {
        return bookingRepository.findByEventId(eventId)
                .stream().map(this::toResponse).toList();
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(b.getId(), b.getEvent().getId(),
                b.getSeatCount(), b.getStatus().name());
    }
}

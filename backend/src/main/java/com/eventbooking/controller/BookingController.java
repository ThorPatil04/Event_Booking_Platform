package com.eventbooking.controller;

import com.eventbooking.dto.BookingDtos.*;
import com.eventbooking.entity.Booking;
import com.eventbooking.entity.User;
import com.eventbooking.repository.UserRepository;
import com.eventbooking.service.BookingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    // Note: @AuthenticationPrincipal wiring lands with the JWT filter (Day 3-4).
    // For now this assumes a userEmail header/param for early local testing.
    @PostMapping
    public BookingResponse create(@RequestBody CreateBookingRequest req, @RequestParam String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Booking booking = bookingService.reserveSeats(req.eventId(), user, req.seatCount());
        return new BookingResponse(booking.getId(), booking.getEvent().getId(),
                booking.getSeatCount(), booking.getStatus().name());
    }
}

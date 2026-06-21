package com.eventbooking.dto;

public class BookingDtos {

    public record CreateBookingRequest(String eventId, int seatCount) {}

    public record BookingResponse(String id, String eventId, int seatCount, String status) {}
}

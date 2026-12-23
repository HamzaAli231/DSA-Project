package com.cafegaming.backend.controller;

import com.cafegaming.backend.auth.AuthSessionStore;
import com.cafegaming.backend.auth.RoleGuard;
import com.cafegaming.backend.dto.BookingRequest;
import com.cafegaming.backend.model.Booking;
import com.cafegaming.backend.service.BookingService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final RoleGuard roleGuard;

    public BookingController(
            BookingService bookingService,
            RoleGuard roleGuard) {

        this.bookingService = bookingService;
        this.roleGuard = roleGuard;
    }

    // Create booking.

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestBody BookingRequest request) {

        AuthSessionStore.Principal customer =
                roleGuard.require("CUSTOMER");

        Booking booking = bookingService.createBooking(
                customer.id(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(booking);
    }

    // View reservations for a station on a selected date.

    @GetMapping("/availability")
    public List<Booking> getAvailability(
            @RequestParam Long stationId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        roleGuard.require("CUSTOMER");

        return bookingService.getStationBookings(
                stationId,
                date
        );
    }

    // View logged-in customer's bookings.

    @GetMapping("/my")
    public List<Booking> getMyBookings() {

        AuthSessionStore.Principal customer =
                roleGuard.require("CUSTOMER");

        return bookingService.getMyBookings(
                customer.id()
        );
    }

    // Admin and Staff can view the complete booking history.
    // Only PENDING bookings can be confirmed or rejected.
    @GetMapping("/manage")
    public List<Booking> getBookingsForManagement() {
        roleGuard.require("ADMIN", "STAFF");
        return bookingService.getBookingsForManagement(false);
    }

    // Staff and Admin can process pending booking requests.
    @PatchMapping("/{bookingId}/status")
    public ResponseEntity<Map<String, String>> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestBody Map<String, String> request) {
        roleGuard.require("ADMIN", "STAFF");
        bookingService.updatePendingBookingStatus(bookingId,
                request == null ? null : request.get("status"));
        return ResponseEntity.ok(Map.of("message", "Booking status updated successfully."));
    }

    // Cancel logged-in customer's future booking.

    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<Map<String, String>> cancelBooking(
            @PathVariable Long bookingId) {

        AuthSessionStore.Principal customer =
                roleGuard.require("CUSTOMER");

        bookingService.cancelBooking(
                bookingId,
                customer.id()
        );

        return ResponseEntity.ok(
            Map.of("message", "Booking cancelled successfully.")
        );
    }
}
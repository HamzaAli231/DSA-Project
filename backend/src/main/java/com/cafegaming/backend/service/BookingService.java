package com.cafegaming.backend.service;

import com.cafegaming.backend.dto.BookingRequest;
import com.cafegaming.backend.model.Booking;
import com.cafegaming.backend.repository.BookingRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository repository;

    public BookingService(BookingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Booking createBooking(Long customerId, BookingRequest request) {
        if (customerId == null) throw new IllegalArgumentException("Customer login is required.");
        if (request == null || request.getStationId() == null || request.getStartTime() == null || request.getEndTime() == null)
            throw new IllegalArgumentException("Station, start time and end time are required.");

        LocalDateTime start = request.getStartTime();
        LocalDateTime end = request.getEndTime();
        if (!end.isAfter(start)) throw new IllegalArgumentException("End time must be after start time.");
        if (!start.isAfter(LocalDateTime.now())) throw new IllegalArgumentException("You cannot book a time in the past.");
        if (start.getSecond() != 0 || start.getNano() != 0 || end.getSecond() != 0 || end.getNano() != 0)
            throw new IllegalArgumentException("Booking times must be whole minutes.");

        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < 30 || minutes > 720) throw new IllegalArgumentException("Booking duration must be between 30 minutes and 12 hours.");

        BigDecimal rate;
        try {
            rate = repository.lockStationAndGetRate(request.getStationId());
        } catch (EmptyResultDataAccessException ex) {
            throw new IllegalArgumentException("Station not found or currently under maintenance.");
        }
        if (repository.hasBookingConflict(request.getStationId(), start, end))
            throw new IllegalArgumentException("This station is already booked during that time.");

        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 6, RoundingMode.HALF_UP);
        BigDecimal total = rate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
        Booking booking = new Booking();
        booking.setCustomerId(customerId);
        booking.setStationId(request.getStationId());
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setBookingStatus("PENDING");
        booking.setTotalAmount(total);
        booking.setBookingId(repository.save(booking));
        return booking;
    }

    public List<Booking> getStationBookings(Long stationId, LocalDate date) {
        if (stationId == null || date == null) throw new IllegalArgumentException("Station ID and date are required.");
        if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Select today or a future date.");
        return repository.findByStationAndDate(stationId, date);
    }

    public List<Booking> getMyBookings(Long customerId) {
        return repository.findByCustomerId(customerId);
    }

    @Transactional
    public void cancelBooking(Long bookingId, Long customerId) {
        if (repository.cancelBooking(bookingId, customerId) == 0)
            throw new IllegalArgumentException("Booking not found, already cancelled, or cannot be cancelled.");
    }

    public List<Booking> getBookingsForManagement(boolean pendingOnly) {
        return repository.findForManagement(pendingOnly);
    }

    @Transactional
    public void updatePendingBookingStatus(Long bookingId, String requestedStatus) {
        if (bookingId == null) throw new IllegalArgumentException("Booking ID is required.");
        if (requestedStatus == null) throw new IllegalArgumentException("Booking status is required.");

        String status = requestedStatus.trim().toUpperCase();
        if (!status.equals("CONFIRMED") && !status.equals("REJECTED")) {
            throw new IllegalArgumentException("Status must be CONFIRMED or REJECTED.");
        }

        if (repository.updatePendingStatus(bookingId, status) == 0) {
            throw new IllegalArgumentException("Booking not found or it has already been processed.");
        }
    }
}

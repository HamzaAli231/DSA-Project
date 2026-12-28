package src;

import java.time.Duration;
import com.cafegaming.backend.model.Booking;

public class BookingManagement {

    int bookingId;
    int customerId;
    int pcId; // Stores station ID from the database.
    int hours;
    boolean status;

    int count = 0;
    BookingManagement[] bookings = new BookingManagement[1000];

    public void setBookingDetails(int bookingId, int customerId, int pcId, int hours) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.pcId = pcId;
        this.hours = hours;
    }

    // Copy database bookings into the DSA array.
    public void loadBookings(Booking[] records) {
        count = 0;
        if (records == null) return;

        for (int i = 0; i < records.length && count < bookings.length; i++) {
            Booking record = records[i];
            if (record == null || record.getBookingId() == null
                    || record.getCustomerId() == null || record.getStationId() == null) continue;

            int duration = 0;
            if (record.getStartTime() != null && record.getEndTime() != null) {
                duration = (int) Duration.between(
                        record.getStartTime(), record.getEndTime()).toHours();
            }

            BookingManagement item = new BookingManagement();
            item.setBookingDetails(record.getBookingId().intValue(),
                    record.getCustomerId().intValue(),
                    record.getStationId().intValue(), duration);
            item.status = !"CANCELLED".equalsIgnoreCase(record.getBookingStatus())
                    && !"REJECTED".equalsIgnoreCase(record.getBookingStatus());

            bookings[count] = item;
            count++;
        }
    }

    // Linear Search by booking ID.
    public BookingManagement searchBooking(int id) {
        for (int i = 0; i < count; i++) {
            if (bookings[i].bookingId == id) return bookings[i];
        }
        return null;
    }

    public BookingManagement[] displayBookings() {
        BookingManagement[] result = new BookingManagement[count];
        for (int i = 0; i < count; i++) result[i] = bookings[i];
        return result;
    }

    public int getBookingId() { return bookingId; }
    public int getCustomerId() { return customerId; }
    public int getPcId() { return pcId; }
    public int getHours() { return hours; }
    public boolean isStatus() { return status; }
    public int getCount() { return count; }
}

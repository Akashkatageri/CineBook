package com.cinebook;

import com.cinebook.model.RegularTicket;
import com.cinebook.model.StudentTicket;
import com.cinebook.model.Ticket;
import com.cinebook.model.VIPTicket;

import java.nio.file.Files;
import java.nio.file.Path;

public class CineBookTest {
    public static void main(String[] args) throws Exception {
        // 1. Polymorphic fare calculation
        Ticket reg = new RegularTicket("CB1", "S1", "Interstellar", "06:30 PM", "Akash", "A1", 200.0);
        Ticket vip = new VIPTicket("CB2", "S1", "Interstellar", "06:30 PM", "Akash", "A2", 200.0);
        Ticket stu = new StudentTicket("CB3", "S1", "Interstellar", "06:30 PM", "Akash", "A3", 200.0, "1CE25IS002");

        check(reg.calculateFare() == 210.0, "Regular ticket should add 5% fee");
        check(vip.calculateFare() == 320.0, "VIP ticket should add 120 fee");
        check(stu.calculateFare() == 160.0, "Student ticket should apply 20% discount");

        // 2. Booking, double-booking exception, cancellation, revenue, persistence
        Path tmp = Files.createTempFile("cinebook_", ".txt");
        try {
            BookingManager bm = new BookingManager(tmp.toString());
            Ticket t1 = bm.bookTicket("S1", "Akash Katageri", "B3", "Student", "1CE25IS002");
            bm.bookTicket("S2", "Rahul", "C4", "VIP", "");
            check(bm.getBookings().size() == 2, "Should have 2 bookings");
            check(bm.getTotalRevenue() == 520.0, "Revenue should be 200 + 320 = 520");

            boolean doubleBooked = false;
            try {
                bm.bookTicket("S1", "Another User", "B3", "Regular", "");
            } catch (BookingException ex) {
                doubleBooked = true;
            }
            check(doubleBooked, "Double booking same seat must throw BookingException");

            bm.cancelBooking(t1.getBookingId());
            check(!bm.findShow("S1").isSeatBooked("B3"), "Cancelled seat B3 must become available");

            BookingManager reloaded = new BookingManager(tmp.toString());
            check(reloaded.getBookings().size() == 1, "Reloaded manager must restore 1 booking");
            check(reloaded.findShow("S2").isSeatBooked("C4"), "Reloaded seat C4 must remain booked");
        } finally {
            Files.deleteIfExists(tmp);
        }
        System.out.println("ALL CINEBOOK TESTS PASSED!");
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("Failed: " + msg);
    }
}

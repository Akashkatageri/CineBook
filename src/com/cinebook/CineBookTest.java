package com.cinebook;

import com.cinebook.model.RegularTicket;
import com.cinebook.model.StudentTicket;
import com.cinebook.model.Ticket;
import com.cinebook.model.VIPTicket;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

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

            // 3. Multi-seat booking, atomic failure, duplicate/empty rejection, persistence
            ArrayList<Ticket> group = bm.bookMultipleTickets("S1", "Priya", new String[]{"B2", "B3", "B4"}, "Regular", "");
            check(group.size() == 3, "Multi-seat booking should return 3 tickets");
            check(bm.findShow("S1").isSeatBooked("B2") && bm.findShow("S1").isSeatBooked("B3") && bm.findShow("S1").isSeatBooked("B4"),
                    "All 3 seats B2, B3, B4 must be booked");
            check(bm.getTotalRevenue() == 1107.5, "Revenue should be 320 + (3 * 262.5) = 1107.5");

            boolean partialBlocked = false;
            try {
                bm.bookMultipleTickets("S1", "Kiran", new String[]{"B4", "B5"}, "Regular", "");
            } catch (BookingException ex) {
                partialBlocked = true;
            }
            check(partialBlocked, "Multi-seat booking with an occupied seat must throw BookingException");
            check(!bm.findShow("S1").isSeatBooked("B5"), "Seat B5 must remain unbooked after failed group booking");

            boolean dupBlocked = false;
            try {
                bm.bookMultipleTickets("S1", "Kiran", new String[]{"C1", "C1"}, "Regular", "");
            } catch (BookingException ex) {
                dupBlocked = true;
            }
            check(dupBlocked, "Duplicate seats in one request must throw BookingException");
            check(!bm.findShow("S1").isSeatBooked("C1"), "Seat C1 must remain unbooked after duplicate error");

            boolean emptyBlocked = false;
            try {
                bm.bookMultipleTickets("S1", "Kiran", new String[0], "Regular", "");
            } catch (BookingException ex) {
                emptyBlocked = true;
            }
            check(emptyBlocked, "Empty seat selection must throw BookingException");

            BookingManager reloaded = new BookingManager(tmp.toString());
            check(reloaded.getBookings().size() == 4, "Reloaded manager must restore 4 bookings");
            check(reloaded.findShow("S2").isSeatBooked("C4"), "Reloaded seat C4 must remain booked");
            check(reloaded.findShow("S1").isSeatBooked("B2") && reloaded.findShow("S1").isSeatBooked("B4"),
                    "Reloaded multi-seat booking must remain booked");
        } finally {
            Files.deleteIfExists(tmp);
        }
        System.out.println("ALL CINEBOOK TESTS PASSED!");
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("Failed: " + msg);
    }
}

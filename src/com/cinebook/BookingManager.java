package com.cinebook;

import com.cinebook.model.RegularTicket;
import com.cinebook.model.Show;
import com.cinebook.model.StudentTicket;
import com.cinebook.model.Ticket;
import com.cinebook.model.VIPTicket;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Scanner;

public class BookingManager {
    private final ArrayList<Show> shows = new ArrayList<>();
    private final ArrayList<Ticket> bookings = new ArrayList<>();
    private final File storageFile;
    private int nextId = 101;

    public BookingManager(String filePath) {
        this.storageFile = new File(filePath);
        shows.add(new Show("S1", "Dune 3", "Screen 1 (IMAX)", "06:30 PM", 250.0));
        shows.add(new Show("S2", "The Odyssey", "Screen 2 (Dolby)", "08:15 PM", 200.0));
        shows.add(new Show("S3", "Avengers Doomsday", "Screen 3 (Classic)", "04:00 PM", 150.0));
        loadFromFile();
    }

    public Ticket bookTicket(String showId, String customerName, String seatNo,
                             String ticketType, String studentId) throws BookingException {
        Show show = findShow(showId);
        if (show == null) throw new BookingException("Selected show not found.");
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new BookingException("Customer name is required.");
        }
        String seat = seatNo == null ? "" : seatNo.trim().toUpperCase();
        if (!seat.matches("^[A-D][1-6]$")) {
            throw new BookingException("Please select a valid seat (A1 to D6).");
        }
        if (show.isSeatBooked(seat)) {
            throw new BookingException("Seat " + seat + " is already booked for this show!");
        }
        if ("Student".equalsIgnoreCase(ticketType) && (studentId == null || studentId.trim().isEmpty())) {
            throw new BookingException("Student ID / USN is required for Student tickets.");
        }

        String bookingId = "CB" + (nextId++);
        Ticket ticket = createTicket(bookingId, show, customerName.trim(), seat, ticketType, clean(studentId));
        show.bookSeat(seat);
        bookings.add(ticket);
        saveToFile();
        return ticket;
    }

    public ArrayList<Ticket> bookMultipleTickets(String showId, String customerName, String[] seatNos,
                                                 String ticketType, String studentId) throws BookingException {
        Show show = findShow(showId);
        if (show == null) throw new BookingException("Selected show not found.");
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new BookingException("Customer name is required.");
        }
        if ("Student".equalsIgnoreCase(ticketType) && (studentId == null || studentId.trim().isEmpty())) {
            throw new BookingException("Student ID / USN is required for Student tickets.");
        }
        if (seatNos == null || seatNos.length == 0) {
            throw new BookingException("Please select at least one seat.");
        }

        // Validate every seat first so no partial booking happens if one fails
        ArrayList<String> validSeats = new ArrayList<>();
        for (String raw : seatNos) {
            String seat = raw == null ? "" : raw.trim().toUpperCase();
            if (seat.isEmpty()) continue;
            if (!seat.matches("^[A-D][1-6]$")) {
                throw new BookingException("Invalid seat: " + seat + " (choose A1 to D6).");
            }
            if (validSeats.contains(seat)) {
                throw new BookingException("Duplicate seat selected: " + seat);
            }
            if (show.isSeatBooked(seat)) {
                throw new BookingException("Seat " + seat + " is already booked for this show!");
            }
            validSeats.add(seat);
        }
        if (validSeats.isEmpty()) {
            throw new BookingException("Please select at least one seat.");
        }

        ArrayList<Ticket> created = new ArrayList<>();
        for (String seat : validSeats) {
            String bookingId = "CB" + (nextId++);
            Ticket ticket = createTicket(bookingId, show, customerName.trim(), seat, ticketType, clean(studentId));
            show.bookSeat(seat);
            bookings.add(ticket);
            created.add(ticket);
        }
        saveToFile();
        return created;
    }

    public void cancelBooking(String bookingId) throws BookingException {
        for (int i = 0; i < bookings.size(); i++) {
            Ticket t = bookings.get(i);
            if (t.getBookingId().equals(bookingId)) {
                Show show = findShow(t.getShowId());
                if (show != null) show.releaseSeat(t.getSeatNo());
                bookings.remove(i);
                saveToFile();
                return;
            }
        }
        throw new BookingException("Booking ID not found: " + bookingId);
    }

    public double previewFare(String showId, String ticketType, String studentId) throws BookingException {
        Show show = findShow(showId);
        if (show == null) throw new BookingException("Show not found.");
        return createTicket("PREVIEW", show, "Guest", "A1", ticketType, clean(studentId)).calculateFare();
    }

    public double getTotalRevenue() {
        double total = 0.0;
        for (Ticket t : bookings) {
            total += t.calculateFare();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public ArrayList<Show> getShows() { return shows; }
    public ArrayList<Ticket> getBookings() { return bookings; }

    public Show findShow(String showId) {
        for (Show s : shows) {
            if (s.getId().equals(showId)) return s;
        }
        return null;
    }

    private Ticket createTicket(String id, Show show, String customer, String seat,
                                String type, String studentId) {
        if ("VIP".equalsIgnoreCase(type) || "VIP Recliner".equalsIgnoreCase(type)) {
            return new VIPTicket(id, show.getId(), show.getMovieTitle(), show.getShowTime(), customer, seat, show.getBasePrice());
        }
        if ("Student".equalsIgnoreCase(type)) {
            return new StudentTicket(id, show.getId(), show.getMovieTitle(), show.getShowTime(), customer, seat, show.getBasePrice(), studentId);
        }
        return new RegularTicket(id, show.getId(), show.getMovieTitle(), show.getShowTime(), customer, seat, show.getBasePrice());
    }

    private void saveToFile() {
        if (storageFile.getParentFile() != null) storageFile.getParentFile().mkdirs();
        try (FileWriter fw = new FileWriter(storageFile, StandardCharsets.UTF_8)) {
            fw.write("NEXT|" + nextId + "\n");
            for (Ticket t : bookings) {
                String stuId = (t instanceof StudentTicket st) ? st.getStudentId() : "";
                fw.write(t.getBookingId() + "|" + t.getShowId() + "|" + b64(t.getCustomerName()) + "|"
                        + t.getSeatNo() + "|" + t.getTicketType() + "|" + b64(stuId) + "\n");
            }
        } catch (IOException ex) {
            System.out.println("Save error: " + ex.getMessage());
        }
    }

    private void loadFromFile() {
        if (!storageFile.exists()) return;
        try (Scanner sc = new Scanner(storageFile, StandardCharsets.UTF_8)) {
            while (sc.hasNextLine()) {
                String[] p = sc.nextLine().split("\\|", -1);
                if (p.length >= 2 && "NEXT".equals(p[0])) {
                    nextId = Integer.parseInt(p[1]);
                } else if (p.length >= 6) {
                    Show show = findShow(p[1]);
                    if (show != null) {
                        Ticket t = createTicket(p[0], show, unb64(p[2]), p[3], p[4], unb64(p[5]));
                        show.bookSeat(p[3]);
                        bookings.add(t);
                    }
                }
            }
        } catch (Exception ignored) { }
    }

    private String clean(String s) { return s == null ? "" : s.trim(); }
    private String b64(String s) { return Base64.getEncoder().encodeToString(clean(s).getBytes(StandardCharsets.UTF_8)); }
    private String unb64(String s) { return s.isEmpty() ? "" : new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
}

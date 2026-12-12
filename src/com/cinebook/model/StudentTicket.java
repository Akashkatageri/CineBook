package com.cinebook.model;

public class StudentTicket extends Ticket {
    private final String studentId;

    public StudentTicket(String bookingId, String showId, String movieTitle, String showTime,
                         String customerName, String seatNo, double basePrice, String studentId) {
        super(bookingId, showId, movieTitle, showTime, customerName, seatNo, basePrice);
        this.studentId = studentId;
    }

    @Override
    public double calculateFare() {
        return round2(getBasePrice() * 0.80);
    }

    @Override
    public String getTicketType() { return "Student"; }

    @Override
    public String getExtraInfo() { return "20% Off (ID: " + studentId + ")"; }

    public String getStudentId() { return studentId; }
}

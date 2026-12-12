package com.cinebook.model;

public class RegularTicket extends Ticket {
    public RegularTicket(String bookingId, String showId, String movieTitle, String showTime,
                         String customerName, String seatNo, double basePrice) {
        super(bookingId, showId, movieTitle, showTime, customerName, seatNo, basePrice);
    }

    @Override
    public double calculateFare() {
        return round2(getBasePrice() * 1.05);
    }

    @Override
    public String getTicketType() { return "Regular"; }

    @Override
    public String getExtraInfo() { return "Standard Seat (+5% fee)"; }
}

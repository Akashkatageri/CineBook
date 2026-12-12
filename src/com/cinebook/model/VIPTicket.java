package com.cinebook.model;

public class VIPTicket extends Ticket {
    private static final double RECLINER_FEE = 120.0;

    public VIPTicket(String bookingId, String showId, String movieTitle, String showTime,
                     String customerName, String seatNo, double basePrice) {
        super(bookingId, showId, movieTitle, showTime, customerName, seatNo, basePrice);
    }

    @Override
    public double calculateFare() {
        return round2(getBasePrice() + RECLINER_FEE);
    }

    @Override
    public String getTicketType() { return "VIP Recliner"; }

    @Override
    public String getExtraInfo() { return "Recliner + Popcorn (+Rs.120)"; }
}

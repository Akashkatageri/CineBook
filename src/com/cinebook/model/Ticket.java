package com.cinebook.model;

import com.cinebook.Bookable;

public abstract class Ticket implements Bookable {
    private final String bookingId;
    private final String showId;
    private final String movieTitle;
    private final String showTime;
    private final String customerName;
    private final String seatNo;
    private final double basePrice;

    public Ticket(String bookingId, String showId, String movieTitle, String showTime,
                  String customerName, String seatNo, double basePrice) {
        this.bookingId = bookingId;
        this.showId = showId;
        this.movieTitle = movieTitle;
        this.showTime = showTime;
        this.customerName = customerName;
        this.seatNo = seatNo;
        this.basePrice = basePrice;
    }

    public abstract String getTicketType();
    public abstract String getExtraInfo();

    protected double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public String getBookingId() { return bookingId; }
    public String getShowId() { return showId; }
    public String getMovieTitle() { return movieTitle; }
    public String getShowTime() { return showTime; }
    public String getCustomerName() { return customerName; }
    public String getSeatNo() { return seatNo; }
    public double getBasePrice() { return basePrice; }
}

package com.cinebook.model;

import java.util.HashSet;

public class Show {
    public static final int TOTAL_SEATS = 24;
    private final String id;
    private final String movieTitle;
    private final String screen;
    private final String showTime;
    private final double basePrice;
    private final HashSet<String> bookedSeats = new HashSet<>();

    public Show(String id, String movieTitle, String screen, String showTime, double basePrice) {
        this.id = id;
        this.movieTitle = movieTitle;
        this.screen = screen;
        this.showTime = showTime;
        this.basePrice = basePrice;
    }

    public boolean isSeatBooked(String seat) { return bookedSeats.contains(seat); }
    public void bookSeat(String seat) { bookedSeats.add(seat); }
    public void releaseSeat(String seat) { bookedSeats.remove(seat); }
    public int getAvailableCount() { return TOTAL_SEATS - bookedSeats.size(); }

    public String getId() { return id; }
    public String getMovieTitle() { return movieTitle; }
    public String getScreen() { return screen; }
    public String getShowTime() { return showTime; }
    public double getBasePrice() { return basePrice; }
    public HashSet<String> getBookedSeats() { return bookedSeats; }
}

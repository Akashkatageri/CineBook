package com.cinebook;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.cinebook.model.Show;
import com.cinebook.model.Ticket;

import java.awt.Desktop;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

public class Main implements HttpHandler {
    private final BookingManager manager;

    public Main(BookingManager manager) {
        this.manager = manager;
    }

    public static void main(String[] args) throws IOException {
        String envPort = System.getenv("PORT");
        int port = (args.length > 0) ? Integer.parseInt(args[0])
                : (envPort != null && !envPort.isBlank() ? Integer.parseInt(envPort.trim()) : 8080);
        BookingManager manager = new BookingManager("data/bookings.txt");
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new Main(manager));
        server.start();
        System.out.println("CineBook running at http://localhost:" + port);
        if (args.length == 0 && envPort == null && Desktop.isDesktopSupported()) {
            try { Desktop.getDesktop().browse(URI.create("http://localhost:" + port)); } catch (Exception ignored) {}
        }
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if ("/favicon.ico".equals(path)) { ex.sendResponseHeaders(204, -1); return; }
        if ("/".equals(path)) {
            send(ex, 200, "text/html; charset=UTF-8", Files.readAllBytes(Path.of("web/index.html")));
            return;
        }
        HashMap<String, String> p = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        try {
            String json = switch (path) {
                case "/api/state" -> stateJson();
                case "/api/book" -> {
                    String seatsParam = p.get("seatNos");
                    if (seatsParam == null || seatsParam.isBlank()) seatsParam = p.get("seatNo");
                    String[] seats = (seatsParam == null || seatsParam.isBlank()) ? new String[0] : seatsParam.split(",");
                    ArrayList<Ticket> booked = manager.bookMultipleTickets(
                            p.get("showId"), p.get("customerName"), seats, p.get("ticketType"), p.get("studentId"));
                    double totalFare = 0.0;
                    StringBuilder arr = new StringBuilder("[");
                    for (int i = 0; i < booked.size(); i++) {
                        if (i > 0) arr.append(",");
                        arr.append(ticketJson(booked.get(i)));
                        totalFare += booked.get(i).calculateFare();
                    }
                    arr.append("]");
                    totalFare = Math.round(totalFare * 100.0) / 100.0;
                    yield "{\"tickets\":" + arr + ",\"totalFare\":" + totalFare + ",\"state\":" + stateJson() + "}";
                }
                case "/api/cancel" -> { manager.cancelBooking(p.get("bookingId")); yield stateJson(); }
                case "/api/preview" -> "{\"fare\":" + manager.previewFare(p.get("showId"), p.get("ticketType"), p.get("studentId")) + "}";
                default -> throw new BookingException("Unknown route");
            };
            send(ex, 200, "application/json; charset=UTF-8", json.getBytes(StandardCharsets.UTF_8));
        } catch (BookingException e) {
            send(ex, 400, "application/json; charset=UTF-8", ("{\"error\":\"" + esc(e.getMessage()) + "\"}").getBytes(StandardCharsets.UTF_8));
        }
    }

    private String stateJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"totalRevenue\":").append(manager.getTotalRevenue())
          .append(",\"totalBookings\":").append(manager.getBookings().size())
          .append(",\"shows\":[");
        ArrayList<Show> shows = manager.getShows();
        for (int i = 0; i < shows.size(); i++) {
            Show s = shows.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"id\":\"").append(esc(s.getId())).append("\",\"movieTitle\":\"")
              .append(esc(s.getMovieTitle())).append("\",\"screen\":\"").append(esc(s.getScreen()))
              .append("\",\"showTime\":\"").append(esc(s.getShowTime())).append("\",\"basePrice\":")
              .append(s.getBasePrice()).append(",\"available\":").append(s.getAvailableCount())
              .append(",\"bookedSeats\":[");
            int j = 0;
            for (String seat : s.getBookedSeats()) {
                if (j++ > 0) sb.append(",");
                sb.append("\"").append(esc(seat)).append("\"");
            }
            sb.append("]}");
        }
        sb.append("],\"bookings\":[");
        ArrayList<Ticket> list = manager.getBookings();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(ticketJson(list.get(i)));
        }
        return sb.append("]}").toString();
    }

    private String ticketJson(Ticket t) {
        return "{\"bookingId\":\"" + esc(t.getBookingId()) + "\",\"showId\":\"" + esc(t.getShowId())
                + "\",\"movieTitle\":\"" + esc(t.getMovieTitle()) + "\",\"showTime\":\"" + esc(t.getShowTime())
                + "\",\"customerName\":\"" + esc(t.getCustomerName()) + "\",\"seatNo\":\"" + esc(t.getSeatNo())
                + "\",\"ticketType\":\"" + esc(t.getTicketType()) + "\",\"extraInfo\":\"" + esc(t.getExtraInfo())
                + "\",\"fare\":" + t.calculateFare() + "}";
    }

    private HashMap<String, String> parse(String body) {
        HashMap<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0) map.put(URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8),
                               URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8));
        }
        return map;
    }

    private String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void send(HttpExchange ex, int code, String type, byte[] data) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }
}

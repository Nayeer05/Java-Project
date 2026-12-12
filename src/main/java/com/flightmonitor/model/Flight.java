package com.flightmonitor.model;

import java.time.LocalDateTime;

/**
 * Represents a single flight offer, whether scraped or loaded from the
 * database. Encapsulates all fields as private with validation-free simple
 * getters/setters; validation itself lives in ValidationUtil so this class
 * stays a plain data holder.
 */
public class Flight {

    private int id;
    private String airline;
    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private int durationMinutes;
    private int stops;
    private double price;
    private String currency;
    private String source;
    private LocalDateTime scrapedAt;

    public Flight(int id, String airline, String flightNumber, String origin, String destination,
                  LocalDateTime departureTime, LocalDateTime arrivalTime, int durationMinutes,
                  int stops, double price, String currency, String source, LocalDateTime scrapedAt) {
        this.id = id;
        this.airline = airline;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.durationMinutes = durationMinutes;
        this.stops = stops;
        this.price = price;
        this.currency = currency;
        this.source = source;
        this.scrapedAt = scrapedAt;
    }

    /** Convenience constructor used by the scraper for not-yet-persisted flights. */
    public Flight(String airline, String flightNumber, String origin, String destination,
                  LocalDateTime departureTime, LocalDateTime arrivalTime, int durationMinutes,
                  int stops, double price, String currency, String source) {
        this(0, airline, flightNumber, origin, destination, departureTime, arrivalTime,
                durationMinutes, stops, price, currency, source, LocalDateTime.now());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAirline() { return airline; }
    public String getFlightNumber() { return flightNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getStops() { return stops; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCurrency() { return currency; }
    public String getSource() { return source; }
    public LocalDateTime getScrapedAt() { return scrapedAt; }

    @Override
    public String toString() {
        return airline + " " + flightNumber + " " + origin + "->" + destination + " $" + price;
    }
}

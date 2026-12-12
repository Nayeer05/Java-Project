package com.flightmonitor.model;

import java.time.LocalDateTime;

/** Links a user to a flight they have chosen to monitor for price changes. */
public class MonitoredFlight {

    private int id;
    private int userId;
    private int flightId;
    private LocalDateTime createdAt;

    public MonitoredFlight(int id, int userId, int flightId, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.flightId = flightId;
        this.createdAt = createdAt;
    }

    public MonitoredFlight(int userId, int flightId) {
        this(0, userId, flightId, LocalDateTime.now());
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getFlightId() { return flightId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

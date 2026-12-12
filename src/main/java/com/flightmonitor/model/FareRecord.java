package com.flightmonitor.model;

import java.time.LocalDateTime;

/** A single historical price reading for a monitored flight. */
public class FareRecord {

    private int id;
    private int monitoredFlightId;
    private double price;
    private LocalDateTime recordedAt;

    public FareRecord(int id, int monitoredFlightId, double price, LocalDateTime recordedAt) {
        this.id = id;
        this.monitoredFlightId = monitoredFlightId;
        this.price = price;
        this.recordedAt = recordedAt;
    }

    public FareRecord(int monitoredFlightId, double price) {
        this(0, monitoredFlightId, price, LocalDateTime.now());
    }

    public int getId() { return id; }
    public int getMonitoredFlightId() { return monitoredFlightId; }
    public double getPrice() { return price; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}

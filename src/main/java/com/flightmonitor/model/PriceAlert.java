package com.flightmonitor.model;

import java.time.LocalDateTime;

/** A user-defined target price for a monitored flight; triggers a notification when crossed. */
public class PriceAlert {

    private int id;
    private int monitoredFlightId;
    private double targetPrice;
    private boolean active;
    private LocalDateTime createdAt;

    public PriceAlert(int id, int monitoredFlightId, double targetPrice, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.monitoredFlightId = monitoredFlightId;
        this.targetPrice = targetPrice;
        this.active = active;
        this.createdAt = createdAt;
    }

    public PriceAlert(int monitoredFlightId, double targetPrice) {
        this(0, monitoredFlightId, targetPrice, true, LocalDateTime.now());
    }

    public int getId() { return id; }
    public int getMonitoredFlightId() { return monitoredFlightId; }
    public double getTargetPrice() { return targetPrice; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

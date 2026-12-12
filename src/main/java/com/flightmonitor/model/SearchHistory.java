package com.flightmonitor.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Records a single flight search performed by a user, for the "recent searches" feature. */
public class SearchHistory {

    private int id;
    private int userId;
    private String origin;
    private String destination;
    private LocalDate travelDate;
    private LocalDateTime searchedAt;

    public SearchHistory(int id, int userId, String origin, String destination,
                          LocalDate travelDate, LocalDateTime searchedAt) {
        this.id = id;
        this.userId = userId;
        this.origin = origin;
        this.destination = destination;
        this.travelDate = travelDate;
        this.searchedAt = searchedAt;
    }

    public SearchHistory(int userId, String origin, String destination, LocalDate travelDate) {
        this(0, userId, origin, destination, travelDate, LocalDateTime.now());
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDate getTravelDate() { return travelDate; }
    public LocalDateTime getSearchedAt() { return searchedAt; }
}

package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.model.Flight;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightDAOTest {

    private static final FlightDAO flightDAO = new FlightDAO();

    @BeforeAll
    static void setUpDatabase() throws Exception {
        DatabaseManager.initializeSchema();
    }

    @Test
    void insertAndFindById() throws Exception {
        LocalDateTime departure = LocalDateTime.now().plusDays(30);
        Flight flight = new Flight("Test Airline", "TA100", "DAC", "DXB",
                departure, departure.plusHours(4), 240, 0, 399.99, "USD", "test-source");

        Flight inserted = flightDAO.insert(flight);
        assertTrue(inserted.getId() > 0);

        Optional<Flight> found = flightDAO.findById(inserted.getId());
        assertTrue(found.isPresent());
        assertEquals("TA100", found.get().getFlightNumber());
        assertEquals(399.99, found.get().getPrice(), 0.001);
    }

    @Test
    void findByRouteReturnsResultsSortedByPriceAscending() throws Exception {
        LocalDateTime departure = LocalDateTime.now().plusDays(31);
        flightDAO.insert(new Flight("Airline X", "AX1", "SYD", "MEL", departure, departure.plusHours(1),
                60, 0, 200.0, "USD", "test-source"));
        flightDAO.insert(new Flight("Airline Y", "AY1", "SYD", "MEL", departure, departure.plusHours(1),
                60, 0, 150.0, "USD", "test-source"));

        List<Flight> results = flightDAO.findByRoute("SYD", "MEL");
        assertTrue(results.size() >= 2);
        assertTrue(results.get(0).getPrice() <= results.get(1).getPrice());
    }
}

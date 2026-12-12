package com.flightmonitor.service;

import com.flightmonitor.model.Flight;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlightSearchServiceTest {

    // sortBy*/filterBy*/cheapest never touch the scraper or DAOs, so nulls are
    // safe here - only search() would need real collaborators.
    private final FlightSearchService service = new FlightSearchService(null, null, null);

    private Flight flight(String airline, String flightNo, int durationMinutes, double price, int departHour) {
        LocalDateTime departure = LocalDateTime.now().plusDays(30).withHour(departHour).withMinute(0).withSecond(0).withNano(0);
        return new Flight(airline, flightNo, "DAC", "DXB", departure, departure.plusMinutes(durationMinutes),
                durationMinutes, 0, price, "USD", "test");
    }

    @Test
    void sortsByPriceAscending() {
        List<Flight> flights = List.of(
                flight("A", "A1", 200, 500, 8),
                flight("B", "B1", 200, 300, 10),
                flight("C", "C1", 200, 400, 12));

        List<Flight> sorted = service.sortByPrice(flights);
        assertEquals("B1", sorted.get(0).getFlightNumber());
        assertEquals("C1", sorted.get(1).getFlightNumber());
        assertEquals("A1", sorted.get(2).getFlightNumber());
    }

    @Test
    void sortsByDurationAscending() {
        List<Flight> flights = List.of(
                flight("A", "A1", 300, 500, 8),
                flight("B", "B1", 150, 300, 10));

        List<Flight> sorted = service.sortByDuration(flights);
        assertEquals("B1", sorted.get(0).getFlightNumber());
    }

    @Test
    void sortsByDepartureTimeAscending() {
        List<Flight> flights = List.of(
                flight("A", "A1", 200, 500, 20),
                flight("B", "B1", 200, 300, 6));

        List<Flight> sorted = service.sortByDeparture(flights);
        assertEquals("B1", sorted.get(0).getFlightNumber());
    }

    @Test
    void filtersByMaxPrice() {
        List<Flight> flights = List.of(
                flight("A", "A1", 200, 500, 8),
                flight("B", "B1", 200, 300, 10));

        List<Flight> filtered = service.filterByMaxPrice(flights, 400);
        assertEquals(1, filtered.size());
        assertEquals("B1", filtered.get(0).getFlightNumber());
    }

    @Test
    void filtersByAirlineCaseInsensitively() {
        List<Flight> flights = List.of(flight("Emirates", "EK1", 200, 500, 8));
        List<Flight> filtered = service.filterByAirline(flights, "emirates");
        assertEquals(1, filtered.size());
    }

    @Test
    void findsCheapestFlight() {
        List<Flight> flights = List.of(
                flight("A", "A1", 200, 500, 8),
                flight("B", "B1", 200, 300, 10));

        assertEquals("B1", service.cheapest(flights).getFlightNumber());
    }
}

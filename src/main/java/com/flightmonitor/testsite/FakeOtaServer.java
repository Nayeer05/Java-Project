package com.flightmonitor.testsite;

import com.flightmonitor.config.AppConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * A small self-hosted "fake OTA" HTTP server: the real target of this
 * project's Jsoup scraper. Real airline/booking sites render fares with
 * JavaScript and actively block automated scraping (see the project report's
 * Web Scraping Methodology section), so this server plays that role instead -
 * it serves genuine, server-rendered HTML over a genuine HTTP connection,
 * which is exactly what Jsoup is designed to scrape.
 *
 * Prices for each template flight drift +/-8% on every request, which is
 * what makes the "Monitor Fare" and "Price Alert" features demonstrable:
 * repeatedly hitting this server and re-scraping shows real price movement.
 */
public class FakeOtaServer {

    private record FlightTemplate(String airline, String flightNumber, int departureHour,
                                   int durationMinutes, int stops, double basePrice) {}

    private static final Map<String, List<FlightTemplate>> ROUTE_TEMPLATES = Map.of(
            "DAC-DXB", List.of(
                    new FlightTemplate("Biman Bangladesh Airlines", "BG147", 8, 255, 0, 420),
                    new FlightTemplate("Emirates", "EK586", 14, 240, 0, 510),
                    new FlightTemplate("FlyDubai", "FZ556", 22, 260, 1, 350)
            ),
            "DAC-JFK", List.of(
                    new FlightTemplate("Qatar Airways", "QR1", 2, 1080, 1, 890),
                    new FlightTemplate("Emirates", "EK586", 14, 1150, 1, 940),
                    new FlightTemplate("Turkish Airlines", "TK514", 20, 1230, 1, 820)
            ),
            "DAC-SIN", List.of(
                    new FlightTemplate("Singapore Airlines", "SQ448", 9, 260, 0, 410),
                    new FlightTemplate("Malaysia Airlines", "MH197", 16, 310, 1, 360)
            )
    );

    private static final List<FlightTemplate> DEFAULT_TEMPLATES = List.of(
            new FlightTemplate("Generic Air", "GA100", 10, 180, 0, 300),
            new FlightTemplate("Generic Air", "GA200", 18, 240, 1, 260)
    );

    private final HttpServer server;

    public FakeOtaServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/flights", new FlightsHandler());
        server.setExecutor(null);
    }

    public void start() {
        server.start();
        System.out.println("FakeOtaServer listening on port " + server.getAddress().getPort());
    }

    public void stop() {
        server.stop(0);
    }

    private static class FlightsHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> params = parseQuery(exchange.getRequestURI());
            String origin = params.getOrDefault("from", "DAC").toUpperCase();
            String destination = params.getOrDefault("to", "DXB").toUpperCase();

            List<FlightTemplate> templates = ROUTE_TEMPLATES.getOrDefault(
                    origin + "-" + destination, DEFAULT_TEMPLATES);

            String html = renderHtml(origin, destination, templates);
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private Map<String, String> parseQuery(URI uri) {
            String query = uri.getQuery();
            if (query == null || query.isBlank()) {
                return Map.of();
            }
            return Arrays.stream(query.split("&"))
                    .map(p -> p.split("=", 2))
                    .filter(p -> p.length == 2)
                    .collect(Collectors.toMap(p -> p[0], p -> p[1], (a, b) -> a));
        }

        private String renderHtml(String origin, String destination, List<FlightTemplate> templates) {
            Random random = ThreadLocalRandom.current();
            LocalDate travelDate = LocalDate.now().plusDays(30);

            StringBuilder sb = new StringBuilder();
            sb.append("<html><head><title>Fake OTA - Flight Results</title></head><body>");
            sb.append("<div class=\"flight-results\">");

            for (FlightTemplate t : templates) {
                double variance = 1.0 + (random.nextDouble() * 0.16 - 0.08); // +/-8%
                double price = Math.round(t.basePrice() * variance * 100.0) / 100.0;

                LocalDateTime departure = travelDate.atTime(t.departureHour(), 0);
                LocalDateTime arrival = departure.plusMinutes(t.durationMinutes());

                sb.append("<div class=\"flight-card\">");
                sb.append("<span class=\"airline-name\">").append(t.airline()).append("</span>");
                sb.append("<span class=\"flight-number\">").append(t.flightNumber()).append("</span>");
                sb.append("<span class=\"origin\">").append(origin).append("</span>");
                sb.append("<span class=\"destination\">").append(destination).append("</span>");
                sb.append("<span class=\"departure-time\">").append(departure).append("</span>");
                sb.append("<span class=\"arrival-time\">").append(arrival).append("</span>");
                sb.append("<span class=\"duration-minutes\">").append(t.durationMinutes()).append("</span>");
                sb.append("<span class=\"stops\">").append(t.stops()).append("</span>");
                sb.append("<span class=\"price\" data-currency=\"USD\">").append(price).append("</span>");
                sb.append("</div>");
            }

            sb.append("</div></body></html>");
            return sb.toString();
        }
    }

    /** Lets the test site run standalone: java -cp target/classes com.flightmonitor.testsite.FakeOtaServer */
    public static void main(String[] args) throws IOException {
        int port = AppConfig.getInt("testsite.port");
        new FakeOtaServer(port).start();
    }
}

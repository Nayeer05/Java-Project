# Flight Ticket Fare Monitor

A Java desktop application for a CSE university course project. Users search flights,
the app scrapes fare data via **Jsoup** over real HTTP, stores results in **SQLite**,
and lets users monitor fares over time with price-drop alerts.

## Features

- User registration/login (PBKDF2-hashed passwords)
- Flight search with real web scraping (Jsoup + a local fake-OTA test server)
- Sortable/filterable results table (JavaFX TableView), cheapest flight highlighted
- "Monitor Fare" -> saves a flight and starts tracking its price
- Fare History page: current/lowest/highest/average price, % change, line chart
- Price Alerts: notify when a monitored flight drops below a target price
- Dashboard with summary stats and recent activity
- Full search history

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Build | Maven |
| GUI | JavaFX |
| Scraping | Jsoup |
| Database | SQLite (via JDBC) |
| Tests | JUnit 5 |

## Why a local "fake OTA" test site instead of a live airline site?

Real OTA/airline sites (Google Flights, Skyscanner, Expedia, etc.) render fares with
JavaScript and actively block automated scraping via robots.txt, CAPTCHA, and
bot-detection. Bypassing those protections isn't attempted here - instead, the project
ships its own small HTTP server (`com.flightmonitor.testsite.FakeOtaServer`, built on
the JDK's own `com.sun.net.httpserver.HttpServer`, no extra dependency) that serves
genuine server-rendered HTML with prices that drift slightly on every request. The
`JsoupFlightScraper` makes a real HTTP GET request to this server and parses the real
HTML response with real Jsoup selectors - nothing about the scraping is faked, only
the *target* is self-hosted rather than a third party. This is exactly the same
pattern used by well-known public scraping-practice sites (e.g. `scrapethissite.com`),
and it's what makes the fare-monitoring and price-alert features reliably demoable.

## Project Structure

```
flightmonitor/
├── pom.xml
├── sample_data.sql
├── src/main/java/com/flightmonitor/
│   ├── Main.java
│   ├── model/          Flight, User, FareRecord, MonitoredFlight, PriceAlert, SearchHistory
│   ├── dao/             PreparedStatement-only data access objects
│   ├── scraper/         FlightScraper interface, AbstractFlightScraper, JsoupFlightScraper, MockFlightScraper
│   ├── testsite/        FakeOtaServer - the real scraping target
│   ├── service/         Business logic (search, monitoring, alerts, auth)
│   ├── database/        DatabaseManager (JDBC connections, schema init)
│   ├── controller/       JavaFX controllers + AppContext (shared services)
│   ├── util/            ValidationUtil, DateUtil, PasswordUtil
│   ├── config/          AppConfig (loads config.properties)
│   └── exception/       Custom checked exceptions
├── src/main/resources/
│   ├── config.properties
│   ├── fxml/            One FXML file per screen
│   ├── css/style.css
│   └── database/schema.sql
└── src/test/            Mirrors main structure; JUnit 5 tests + HTML fixtures
```

## Setup Instructions

### 1. Install Java 17+

Check with `java -version`. If needed, install a JDK 17+ distribution (e.g. Eclipse
Temurin) from https://adoptium.net.

### 2. Install Maven

Check with `mvn -version`. Install from https://maven.apache.org/install.html if needed.

### 3. Open the project

**IntelliJ IDEA:** File -> Open -> select the `flightmonitor` folder containing `pom.xml`.
IntelliJ will detect it as a Maven project and prompt to import dependencies.

**Eclipse:** File -> Import -> Maven -> Existing Maven Projects -> select `flightmonitor`.

### 4. Install dependencies

From the project root:

```bash
mvn clean install
```

This downloads JavaFX, Jsoup, the SQLite JDBC driver, and JUnit 5, and compiles the project.

### 5. Create the database

Nothing to do manually - `Main.java` calls `DatabaseManager.initializeSchema()` on
startup, which runs `schema.sql` (using `CREATE TABLE IF NOT EXISTS`, so it's safe to
run every time). The database file `flightmonitor.db` is created in the project root
on first launch.

To load optional sample flight data after the schema exists:

```bash
sqlite3 flightmonitor.db < sample_data.sql
```

### 6. Configure the scraper

Scraper settings live in `src/main/resources/config.properties`:

```properties
scraper.baseUrl=http://localhost:8081/flights
scraper.timeout=10000
testsite.port=8081
```

To point the scraper at a different HTML source later, change `scraper.baseUrl`; if
the new source's HTML uses different class names, update the selector constants at
the top of `AbstractFlightScraper.java` (they're all in one place by design).

### 7. Run the application

```bash
mvn javafx:run
```

This starts the fake OTA test server automatically (on port 8081 by default) and
opens the Login screen.

## Testing Instructions

Run the full test suite:

```bash
mvn test
```

What's covered:

| Test class | What it verifies |
|---|---|
| `ValidationUtilTest` | Every input-validation rule |
| `PasswordUtilTest` | Hashing, verification, salting |
| `FlightScraperTest` | HTML parsing against a local fixture, price-string parsing ($, commas), skipping malformed cards, detecting a changed page structure |
| `FlightSearchServiceTest` | Sorting and filtering logic |
| `FareMonitoringServiceTest` | Price summary calculations (lowest/highest/average/% change) |
| `AlertServiceTest` | Price-alert trigger logic |
| `UserDAOTest`, `FlightDAOTest` | Real database inserts/queries against an isolated test SQLite file (`test_flightmonitor.db`, configured in `src/test/resources/config.properties` so it never touches your real `flightmonitor.db`) |

To manually test the full flow end-to-end:

1. Run the app, click **Register**, create an account.
2. Log in.
3. Go to **Flight Search**, enter `DAC` -> `DXB` and any future date, click **Search**.
   You should see 2-3 flights returned by the local fake OTA server.
4. Select a flight, click **Monitor Fare**.
5. Go to **Monitored Flights**, select the flight, click **Refresh Selected Price**
   a few times - the price will move slightly each time (the fake server varies it
   +/-8% per request), which is what "monitoring" is demonstrating.
6. Go to **Fare History** to see the price trend and a line chart.
7. Go to **Price Alerts**, set a target price a bit below the current price, then
   keep refreshing on the Monitored Flights page until it drops below target.

## Notes on the "Web Scraping Methodology" (for the project report / viva)

1. **Source scraped:** the project's own `FakeOtaServer`, at `http://localhost:8081/flights`.
2. **HTTP request:** `Jsoup.connect(url).timeout(...).get()` in `JsoupFlightScraper`.
3. **HTML elements:** each flight is a `<div class="flight-card">` inside a
   `<div class="flight-results">` container.
4. **CSS selectors:** all declared as constants at the top of `AbstractFlightScraper.java`.
5. **Parsing:** Jsoup's DOM API (`Element.select`, `.selectFirst`, `.text()`), plus a
   regex (`[0-9]+(\.[0-9]+)?`) to strip currency symbols/commas from price text.
6. **If the site's structure changes:** a missing `.flight-results` container throws
   `ScrapingException`; a missing field inside one card causes only that card to be
   skipped (logged, not silently ignored), so one bad listing can't crash a whole search.
7. **Failed requests:** connection/timeout errors are caught and wrapped as
   `ScrapingException` with a friendly message shown in the GUI.

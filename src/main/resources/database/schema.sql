-- Flight Ticket Fare Monitor - Database Schema
-- Engine: SQLite

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    created_at    TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS flights (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    airline          TEXT NOT NULL,
    flight_number    TEXT NOT NULL,
    origin           TEXT NOT NULL,
    destination      TEXT NOT NULL,
    departure_time   TEXT NOT NULL,      -- ISO-8601 local date-time
    arrival_time     TEXT NOT NULL,
    duration_minutes INTEGER NOT NULL,
    stops            INTEGER NOT NULL DEFAULT 0,
    price            REAL NOT NULL,
    currency         TEXT NOT NULL DEFAULT 'USD',
    source           TEXT NOT NULL,      -- which scraper/source produced this row
    scraped_at       TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS search_history (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id        INTEGER NOT NULL,
    origin         TEXT NOT NULL,
    destination    TEXT NOT NULL,
    travel_date    TEXT NOT NULL,
    searched_at    TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS monitored_flights (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER NOT NULL,
    flight_id   INTEGER NOT NULL,
    created_at  TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id)   REFERENCES users(id)   ON DELETE CASCADE,
    FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS fare_history (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    monitored_flight_id   INTEGER NOT NULL,
    price                 REAL NOT NULL,
    recorded_at           TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (monitored_flight_id) REFERENCES monitored_flights(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS price_alerts (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    monitored_flight_id   INTEGER NOT NULL,
    target_price          REAL NOT NULL,
    is_active             INTEGER NOT NULL DEFAULT 1,  -- 0/1 boolean
    created_at            TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (monitored_flight_id) REFERENCES monitored_flights(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_flights_route ON flights(origin, destination);
CREATE INDEX IF NOT EXISTS idx_fare_history_monitored ON fare_history(monitored_flight_id);
CREATE INDEX IF NOT EXISTS idx_search_history_user ON search_history(user_id);

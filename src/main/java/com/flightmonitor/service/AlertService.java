package com.flightmonitor.service;

import com.flightmonitor.dao.PriceAlertDAO;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.exception.ValidationException;
import com.flightmonitor.model.FareRecord;
import com.flightmonitor.model.PriceAlert;
import com.flightmonitor.util.ValidationUtil;

import java.util.List;

/** Manages price alerts and decides whether a freshly recorded fare should trigger a notification. */
public class AlertService {

    private final PriceAlertDAO priceAlertDAO;

    public AlertService(PriceAlertDAO priceAlertDAO) {
        this.priceAlertDAO = priceAlertDAO;
    }

    public PriceAlert createAlert(int monitoredFlightId, double targetPrice)
            throws ValidationException, DatabaseException {
        ValidationUtil.validateTargetPrice(targetPrice);
        return priceAlertDAO.insert(new PriceAlert(monitoredFlightId, targetPrice));
    }

    public List<PriceAlert> getActiveAlerts() throws DatabaseException {
        return priceAlertDAO.findActiveAlerts();
    }

    /**
     * Returns a formatted alert message if the new fare crosses below the
     * alert's target price, otherwise null (no alert fires).
     */
    public String checkAlert(PriceAlert alert, FareRecord newRecord, double previousPrice) {
        if (!alert.isActive()) {
            return null;
        }
        if (newRecord.getPrice() < alert.getTargetPrice()) {
            return String.format(
                    "PRICE ALERT!%n%nYour monitored flight has dropped to $%.2f.%n" +
                    "Target price: $%.2f%nPrevious price: $%.2f",
                    newRecord.getPrice(), alert.getTargetPrice(), previousPrice);
        }
        return null;
    }

    public void deactivate(int alertId) throws DatabaseException {
        priceAlertDAO.deactivate(alertId);
    }
}

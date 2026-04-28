package com.busreservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Schedule {
    private String scheduleId;
    private String busId;
    private String routeId;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double fare;
    private boolean held;

    public Schedule(String scheduleId, String busId, String routeId, LocalDateTime departureTime, LocalDateTime arrivalTime, double fare) {
        this.scheduleId = scheduleId;
        this.busId = busId;
        this.routeId = routeId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.fare = fare;
        this.held = false;
    }

    public int getAvailability(Bus bus) {
        return bus.getAvailableSeats().size();
    }

    public void hold() {
        this.held = true;
    }

    public boolean matchesDate(LocalDate travelDate) {
        if (travelDate == null) {
            return true;
        }
        return departureTime.toLocalDate().equals(travelDate);
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(departureTime);
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String getBusId() {
        return busId;
    }

    public String getRouteId() {
        return routeId;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public double getFare() {
        return fare;
    }

    public boolean isHeld() {
        return held;
    }

    public String getDisplaySummary(Bus bus, Route route) {
        return String.format("Schedule %s | Bus %s (%s) | %s -> %s | Base fare %.2f | Available seats %d",
                scheduleId,
                bus.getBusNumber(),
                bus.getType(),
                departureTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                arrivalTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                fare,
                bus.getAvailableSeats().size());
    }
}
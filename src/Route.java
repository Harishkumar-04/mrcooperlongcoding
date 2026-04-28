package com.busreservation;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private String routeId;
    private String source;
    private String destination;
    private String[] stops;
    private double distanceKm;
    private double durationHrs;

    public Route(String routeId, String source, String destination, String[] stops, double distanceKm, double durationHrs) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.stops = stops;
        this.distanceKm = distanceKm;
        this.durationHrs = durationHrs;
    }

    public double getFare() {
        return distanceKm * 7 + 80;
    }

    public List<Schedule> getSchedules(List<Schedule> schedules) {
        List<Schedule> routeSchedules = new ArrayList<>();
        for (Schedule schedule : schedules) {
            if (routeId.equals(schedule.getRouteId())) {
                routeSchedules.add(schedule);
            }
        }
        return routeSchedules;
    }

    public String getRouteId() {
        return routeId;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public String[] getStops() {
        return stops;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getDurationHrs() {
        return durationHrs;
    }
}

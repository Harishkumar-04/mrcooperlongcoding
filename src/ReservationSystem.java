package com.busreservation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservationSystem {
    private final List<Bus> buses;
    private final List<Route> routes;
    private final List<Schedule> schedules;
    private final List<Booking> bookings;

    public ReservationSystem(List<Bus> buses, List<Route> routes, List<Schedule> schedules) {
        this.buses = new ArrayList<>(buses);
        this.routes = new ArrayList<>(routes);
        this.schedules = new ArrayList<>(schedules);
        this.bookings = new ArrayList<>();
    }

    public List<Schedule> searchSchedules(String source, String destination, LocalDate travelDate) {
        List<Schedule> matches = new ArrayList<>();
        for (Route route : routes) {
            if (route.getSource().equalsIgnoreCase(source) && route.getDestination().equalsIgnoreCase(destination)) {
                for (Schedule schedule : route.getSchedules(schedules)) {
                    if (schedule.matchesDate(travelDate) && !schedule.isExpired()) {
                        matches.add(schedule);
                    }
                }
            }
        }
        return matches;
    }

    public List<Schedule> searchAlternateSchedules(String source, String destination, LocalDate travelDate) {
        List<Schedule> alternates = new ArrayList<>();
        for (Route route : routes) {
            if (route.getSource().equalsIgnoreCase(source) && route.getDestination().equalsIgnoreCase(destination)) {
                for (Schedule schedule : route.getSchedules(schedules)) {
                    if (!schedule.isExpired() && !schedule.matchesDate(travelDate)) {
                        alternates.add(schedule);
                    }
                }
            }
        }
        return alternates;
    }

    public Optional<Bus> findBus(String busId) {
        return buses.stream().filter(bus -> bus.getBusId().equals(busId)).findFirst();
    }

    public Optional<Route> findRoute(String routeId) {
        return routes.stream().filter(route -> route.getRouteId().equals(routeId)).findFirst();
    }

    public Booking createBooking(Passenger passenger, Schedule schedule, Bus bus, String[] seats, boolean ladiesOnly) {
        Booking booking = passenger.bookTicket(generatePnr(passenger), schedule, seats, bus, ladiesOnly);
        bookings.add(booking);
        return booking;
    }

    public Optional<Booking> findBooking(String pnr) {
        return bookings.stream().filter(booking -> booking.getPnr().equalsIgnoreCase(pnr)).findFirst();
    }

    public String cancelBooking(String pnr, CancelPolicy policy) {
        Optional<Booking> existing = findBooking(pnr);
        if (existing.isEmpty()) {
            return "Booking not found.";
        }
        Booking booking = existing.get();
        Optional<Schedule> schedule = schedules.stream().filter(s -> s.getScheduleId().equals(booking.getScheduleId())).findFirst();
        if (schedule.isEmpty()) {
            return "Schedule not found for booking.";
        }
        double refund = booking.cancel(policy, schedule.get());
        Optional<Bus> bus = findBus(schedule.get().getBusId());
        bus.ifPresent(b -> {
            for (String seat : booking.getSeats()) {
                b.releaseSeat(seat);
            }
        });
        return String.format("Booking %s cancelled. Refund amount: %.2f", pnr, refund);
    }

    private String generatePnr(Passenger passenger) {
        return passenger.getPassengerId() + "-" + (bookings.size() + 1);
    }
}
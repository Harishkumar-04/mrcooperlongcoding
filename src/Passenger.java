package com.busreservation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Passenger {
    private String passengerId;
    private String name;
    private String phone;
    private String email;
    private String idProof;

    public Passenger(String passengerId, String name, String phone, String email, String idProof) {
        this.passengerId = passengerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.idProof = idProof;
    }

    public List<Schedule> searchBus(List<Route> routes, List<Schedule> schedules, String source, String destination, LocalDate travelDate) {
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

    public List<Schedule> searchBus(List<Route> routes, List<Schedule> schedules, String source, String destination) {
        return searchBus(routes, schedules, source, destination, null);
    }

    public Booking bookTicket(String pnr, Schedule schedule, String[] seats, Bus bus, boolean ladiesOnly) {
        if (seats == null || seats.length == 0) {
            throw new IllegalArgumentException("Select at least one seat.");
        }
        if (seats.length > 6) {
            throw new IllegalArgumentException("Maximum 6 seats per booking.");
        }
        if (schedule.isExpired()) {
            throw new IllegalArgumentException("Cannot book for past dates.");
        }

        double totalFare = 0;
        List<String> bookedSeats = new ArrayList<>();
        try {
            for (String seat : seats) {
                if (!bus.hasSeat(seat)) {
                    throw new IllegalArgumentException("Invalid seat: " + seat);
                }
                if (!bus.isSeatAvailable(seat)) {
                    throw new IllegalArgumentException("Seat just got booked, reselect: " + seat);
                }
                String category = bus.getSeatCategory(seat);
                if (ladiesOnly && !"LADIES".equalsIgnoreCase(category)) {
                    throw new IllegalArgumentException("Seat " + seat + " is not a ladies-only seat.");
                }
                if (!bus.assignSeat(seat)) {
                    throw new IllegalArgumentException("Seat just got booked, reselect: " + seat);
                }
                bookedSeats.add(seat);
                totalFare += bus.getSeatFare(seat);
            }
        } catch (IllegalArgumentException ex) {
            for (String assignedSeat : bookedSeats) {
                bus.releaseSeat(assignedSeat);
            }
            throw ex;
        }

        if (seats.length >= 5) {
            totalFare *= 0.9;
        }

        Booking booking = new Booking(pnr, passengerId, schedule.getScheduleId(), seats, totalFare);
        booking.confirm();
        return booking;
    }

    public Booking bookTicket(String pnr, Schedule schedule, String[] seats, Bus bus) {
        return bookTicket(pnr, schedule, seats, bus, false);
    }

    public double cancelTicket(Booking booking, CancelPolicy policy, Schedule schedule) {
        return booking.cancel(policy, schedule);
    }

    public String getPassengerId() {
        return passengerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getIdProof() {
        return idProof;
    }
}
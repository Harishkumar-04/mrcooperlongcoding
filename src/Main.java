package com.busreservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        Bus acBus = new Bus("BUS100", "TN01AB1234", "AC", 5, 4);
        Bus nonAcBus = new Bus("BUS200", "TN01CD5678", "NON-AC", 5, 4);
        Route route = new Route("R101", "Chennai", "Thiruvarur", new String[] {"villupuram"}, 320, 6.0);
        Schedule acSchedule = new Schedule("S101", acBus.getBusId(), route.getRouteId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(3), route.getFare());
        Schedule nonAcSchedule = new Schedule("S102", nonAcBus.getBusId(), route.getRouteId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(3), route.getFare() - 120);

        ReservationSystem system = new ReservationSystem(Arrays.asList(acBus, nonAcBus), Arrays.asList(route), Arrays.asList(acSchedule, nonAcSchedule));
        Passenger passenger = new Passenger("P100", "Harishkumar", "9345000297", "harishkumar@example.com", "A1234567");
        LocalDate travelDate = LocalDate.now().plusDays(1);

        List<Schedule> availableSchedules = system.searchSchedules("Chennai", "Thiruvarur", travelDate);
        if (availableSchedules.isEmpty()) {
            System.out.println("No buses available for the selected route and date.");
            List<Schedule> alternateSchedules = system.searchAlternateSchedules("Chennai", "Thiruvarur", travelDate);
            if (!alternateSchedules.isEmpty()) {
                System.out.println("Suggested alternate schedules:");
                for (Schedule schedule : alternateSchedules) {
                    Optional<Bus> altBus = system.findBus(schedule.getBusId());
                    if (altBus.isPresent()) {
                        System.out.println(schedule.getDisplaySummary(altBus.get(), route));
                    }
                }
            }
            return;
        }

        Schedule schedule = availableSchedules.get(0);
        Optional<Bus> optionalBus = system.findBus(schedule.getBusId());
        if (optionalBus.isEmpty()) {
            System.out.println("Selected bus was not found.");
            return;
        }

        Bus bus = optionalBus.get();
        System.out.println("Available seats: " + bus.getAvailableSeats().size());
        System.out.println("Ladies-only seats: " + bus.getAvailableSeats("LADIES"));
        System.out.println("General seats: " + bus.getAvailableSeats("GENERAL"));
        System.out.println(schedule.getDisplaySummary(bus, route));

        try {
            String[] seats = new String[] {"1A", "1B", "1C", "1D", "2A"};
            Booking booking = system.createBooking(passenger, schedule, bus, seats, false);
            System.out.println("Booking confirmed: " + booking.getPnr());
            System.out.println(booking.getBoardingPass());
        } catch (IllegalArgumentException ex) {
            System.out.println("Booking failed: " + ex.getMessage());
        }

        Optional<Booking> bookingOptional = system.findBooking("P100-1");
        if (bookingOptional.isPresent()) {
            System.out.println(system.cancelBooking("P100-1", new CancelPolicy(12, 80)));
            System.out.println("Available seats after cancellation: " + bus.getAvailableSeats().size());
        }

        Optional<Booking> missingBooking = system.findBooking("INVALID_PNR");
        if (missingBooking.isEmpty()) {
            System.out.println("Invalid PNR: booking not found.");
        }
    }
}
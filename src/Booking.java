package com.busreservation;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {
    private String pnr;
    private String passengerId;
    private String scheduleId;
    private String[] seats;
    private double fare;
    private String status;
    private String boardingPass;
    private LocalDateTime bookingTime;

    public Booking(String pnr, String passengerId, String scheduleId, String[] seats, double fare) {
        this.pnr = pnr;
        this.passengerId = passengerId;
        this.scheduleId = scheduleId;
        this.seats = seats;
        this.fare = fare;
        this.status = "PENDING";
        this.bookingTime = LocalDateTime.now();
    }

    public void confirm() {
        this.status = "CONFIRMED";
        this.boardingPass = generateBoardingPass();
    }

    public double cancel(CancelPolicy policy, Schedule schedule) {
        if (schedule.isExpired()) {
            this.status = "NO_REFUND";
            return 0;
        }
        long hoursRemaining = Duration.between(LocalDateTime.now(), schedule.getDepartureTime()).toHours();
        double refundPercent = policy.calculateRefund(hoursRemaining);
        double refund = fare * refundPercent / 100.0;
        this.status = "CANCELLED";
        return refund;
    }

    public String generateBoardingPass() {
        StringBuilder pass = new StringBuilder();
        pass.append("PNR: ").append(pnr).append("\n");
        pass.append("Passenger: ").append(passengerId).append("\n");
        pass.append("Schedule: ").append(scheduleId).append("\n");
        pass.append("Seats: ").append(String.join(", ", seats)).append("\n");
        pass.append("Fare: ").append(String.format("%.2f", fare)).append("\n");
        pass.append("Booking Time: ").append(bookingTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n");
        pass.append("Status: ").append(status).append("\n");
        return pass.toString();
    }

    public String getPnr() {
        return pnr;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public String[] getSeats() {
        return seats;
    }

    public double getFare() {
        return fare;
    }

    public String getStatus() {
        return status;
    }

    public String getBoardingPass() {
        return boardingPass;
    }

    public boolean isCancellable(Schedule schedule) {
        return !schedule.isExpired();
    }
}
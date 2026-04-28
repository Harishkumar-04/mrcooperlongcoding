package com.busreservation;

import java.util.ArrayList;
import java.util.List;

public class Bus {
    private String busId;
    private String busNumber;
    private String type;
    private int totalSeats;
    private boolean[][] seatMap;
    private String[][] seatCategory;

    public Bus(String busId, String busNumber, String type, int rows, int cols) {
        this.busId = busId;
        this.busNumber = busNumber;
        this.type = type;
        this.totalSeats = rows * cols;
        this.seatMap = new boolean[rows][cols];
        this.seatCategory = new String[rows][cols];
        initSeatCategories();
    }

    private void initSeatCategories() {
        for (int row = 0; row < seatCategory.length; row++) {
            for (int col = 0; col < seatCategory[row].length; col++) {
                if (row == 0) {
                    seatCategory[row][col] = "PREMIUM";
                } else if (row == seatCategory.length - 1) {
                    seatCategory[row][col] = "LADIES";
                } else {
                    seatCategory[row][col] = "STANDARD";
                }
            }
        }
    }

    public double getFare() {
        return "AC".equalsIgnoreCase(type) ? 600 : 400;
    }

    public double getSeatFare(String seatLabel) {
        String category = getSeatCategory(seatLabel);
        double baseFare = getFare();
        switch (category) {
            case "PREMIUM":
                return baseFare + 120;
            case "LADIES":
                return baseFare + 50;
            default:
                return baseFare;
        }
    }

    public int[] getSeatPosition(String seatLabel) {
        int row = Integer.parseInt(seatLabel.substring(0, seatLabel.length() - 1)) - 1;
        int col = seatLabel.charAt(seatLabel.length() - 1) - 'A';
        return new int[]{row, col};
    }

    public boolean hasSeat(String seatLabel) {
        try {
            int[] position = getSeatPosition(seatLabel);
            int row = position[0];
            int col = position[1];
            return row >= 0 && row < seatMap.length && col >= 0 && col < seatMap[row].length;
        } catch (Exception e) {
            return false;
        }
    }

    public String getSeatCategory(String seatLabel) {
        int[] position = getSeatPosition(seatLabel);
        return seatCategory[position[0]][position[1]];
    }

    public boolean isSeatAvailable(String seatLabel) {
        if (!hasSeat(seatLabel)) {
            return false;
        }
        int[] position = getSeatPosition(seatLabel);
        return !seatMap[position[0]][position[1]];
    }

    public List<String> getAvailableSeats() {
        return getAvailableSeats(null);
    }

    public List<String> getAvailableSeats(String preference) {
        List<String> available = new ArrayList<>();
        for (int row = 0; row < seatMap.length; row++) {
            for (int col = 0; col < seatMap[row].length; col++) {
                if (!seatMap[row][col]) {
                    String label = getSeatLabel(row, col);
                    if (preference == null) {
                        available.add(label);
                    } else if ("LADIES".equalsIgnoreCase(preference) && "LADIES".equals(seatCategory[row][col])) {
                        available.add(label);
                    } else if ("GENERAL".equalsIgnoreCase(preference) && !"LADIES".equals(seatCategory[row][col])) {
                        available.add(label);
                    }
                }
            }
        }
        return available;
    }

    public boolean assignSeat(int row, int col) {
        if (row < 0 || row >= seatMap.length || col < 0 || col >= seatMap[row].length) {
            return false;
        }
        if (seatMap[row][col]) {
            return false;
        }
        seatMap[row][col] = true;
        return true;
    }

    public boolean assignSeat(String seatLabel) {
        if (!hasSeat(seatLabel)) {
            return false;
        }
        int[] position = getSeatPosition(seatLabel);
        return assignSeat(position[0], position[1]);
    }

    public void releaseSeat(String seatLabel) {
        if (!hasSeat(seatLabel)) {
            return;
        }
        int[] position = getSeatPosition(seatLabel);
        seatMap[position[0]][position[1]] = false;
    }

    public String getBusId() {
        return busId;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public String getType() {
        return type;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public String getSeatLabel(int row, int col) {
        return (row + 1) + String.valueOf((char) ('A' + col));
    }
}
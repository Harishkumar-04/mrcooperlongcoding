package com.busreservation;

public class CancelPolicy {
    private int hoursBeforeDep;
    private double refundPercent;

    public CancelPolicy(int hoursBeforeDep, double refundPercent) {
        this.hoursBeforeDep = hoursBeforeDep;
        this.refundPercent = refundPercent;
    }

    public double calculateRefund(long hoursRemaining) {
        if (hoursRemaining >= hoursBeforeDep) {
            return refundPercent;
        }
        if (hoursRemaining > 0) {
            return refundPercent / 2;
        }
        return 0;
    }

    public int getHoursBeforeDep() {
        return hoursBeforeDep;
    }

    public double getRefundPercent() {
        return refundPercent;
    }
}

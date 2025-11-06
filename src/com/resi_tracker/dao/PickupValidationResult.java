package com.resi_tracker.dao;

public class PickupValidationResult {

    private int totalResi;
    private int scannedResi;
    private boolean isComplete;

    public PickupValidationResult(int totalResi, int scannedResi, boolean isComplete) {
        this.totalResi = totalResi;
        this.scannedResi = scannedResi;
        this.isComplete = isComplete;
    }

    public int getTotalResi() {
        return totalResi;
    }

    public int getScannedResi() {
        return scannedResi;
    }

    public boolean isComplete() {
        return isComplete;
    }
}

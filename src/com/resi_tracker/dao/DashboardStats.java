package com.resi_tracker.dao;

public class DashboardStats {

    private int allScan;
    private int packing;
    private int pickup;
    private int retur;
    private int cancel;

    public DashboardStats(int allScan, int packing, int pickup, int retur, int cancel) {
        this.allScan = allScan;
        this.packing = packing;
        this.pickup = pickup;
        this.retur = retur;
        this.cancel = cancel;
    }

    public int getAllScan() {
        return allScan;
    }

    public int getPacking() {
        return packing;
    }

    public int getPickup() {
        return pickup;
    }

    public int getRetur() {
        return retur;
    }

    public int getCancel() {
        return cancel;
    }
}

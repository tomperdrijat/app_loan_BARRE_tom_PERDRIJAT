package com.example.app_loan_barre_tom_perdrijat.data.model;

public class Game {

    private int nameRes;
    private int descRes;
    private boolean available;

    public Game(int nameRes, int descRes, boolean available) {
        this.nameRes = nameRes;
        this.descRes = descRes;
        this.available = available;
    }

    public int getNameRes() {
        return nameRes;
    }

    public int getDescRes() {
        return descRes;
    }

    public boolean isAvailable() {
        return available;
    }
}

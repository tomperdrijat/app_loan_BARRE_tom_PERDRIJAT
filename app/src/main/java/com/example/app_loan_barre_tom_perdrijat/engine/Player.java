package com.example.app_loan_barre_tom_perdrijat.engine;

import java.util.ArrayList;
import java.util.List;

public class Player {

    private String name;
    private List<Card> hand = new ArrayList<>();
    private int sips;

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Card> getHand() {
        return hand;
    }

    // total de gorgées bues depuis le début de la manche
    public int getSips() {
        return sips;
    }

    public void addSips(int amount) {
        sips = sips + amount;
    }
}

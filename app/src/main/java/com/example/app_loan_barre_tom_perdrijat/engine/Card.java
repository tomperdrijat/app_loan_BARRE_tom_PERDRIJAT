package com.example.app_loan_barre_tom_perdrijat.engine;

public class Card {

    // rang : 1 = As, 11 = Valet, 12 = Dame, 13 = Roi, 0 = Joker
    public static final int JOKER = 0;
    public static final int ACE = 1;
    public static final int JACK = 11;
    public static final int QUEEN = 12;
    public static final int KING = 13;

    public static final int NO_SUIT = -1;
    public static final int HEART = 0;
    public static final int DIAMOND = 1;
    public static final int SPADE = 2;
    public static final int CLUB = 3;

    private int rank;
    private int suit;

    public Card(int rank, int suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public int getRank() {
        return rank;
    }

    public int getSuit() {
        return suit;
    }

    public boolean isJoker() {
        return rank == JOKER;
    }

    public boolean isRed() {
        return suit == HEART || suit == DIAMOND;
    }
}

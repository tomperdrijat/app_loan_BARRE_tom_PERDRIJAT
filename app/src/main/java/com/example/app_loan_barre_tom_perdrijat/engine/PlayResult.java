package com.example.app_loan_barre_tom_perdrijat.engine;

public class PlayResult {

    private Card card;
    private int newScore;
    private int sipsToDrink;
    private int sipsToGive;
    private boolean reversed;
    private boolean roundOver;

    public Card getCard() {
        return card;
    }

    public void setCard(Card card) {
        this.card = card;
    }

    public int getNewScore() {
        return newScore;
    }

    public void setNewScore(int newScore) {
        this.newScore = newScore;
    }

    // gorgées que le joueur boit (dizaine franchie)
    public int getSipsToDrink() {
        return sipsToDrink;
    }

    public void setSipsToDrink(int sipsToDrink) {
        this.sipsToDrink = sipsToDrink;
    }

    // gorgées que le joueur doit distribuer (dizaine pile, Roi)
    public int getSipsToGive() {
        return sipsToGive;
    }

    public void setSipsToGive(int sipsToGive) {
        this.sipsToGive = sipsToGive;
    }

    public boolean isReversed() {
        return reversed;
    }

    public void setReversed(boolean reversed) {
        this.reversed = reversed;
    }

    public boolean isRoundOver() {
        return roundOver;
    }

    public void setRoundOver(boolean roundOver) {
        this.roundOver = roundOver;
    }
}

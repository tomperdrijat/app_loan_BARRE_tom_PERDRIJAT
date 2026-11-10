package com.example.app_loan_barre_tom_perdrijat.data.model;

public class Profile {

    private String pseudo;
    private boolean male;
    private int weight;
    private boolean young;

    public Profile(String pseudo, boolean male, int weight, boolean young) {
        this.pseudo = pseudo;
        this.male = male;
        this.weight = weight;
        this.young = young;
    }

    public String getPseudo() {
        return pseudo;
    }

    public boolean isMale() {
        return male;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isYoung() {
        return young;
    }
}

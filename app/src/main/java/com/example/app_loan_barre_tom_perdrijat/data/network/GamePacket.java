package com.example.app_loan_barre_tom_perdrijat.data.network;

import com.example.app_loan_barre_tom_perdrijat.engine.Card;

import java.util.List;

public class GamePacket {

    private EventType type;
    private String pseudo;
    private String host;
    private List<String> players;

    // STATE : ce que le joueur a besoin de voir
    private List<Card> hand;
    private int score;
    private int direction;
    private String activePlayer;
    private boolean myTurn;
    private int sips;
    private boolean everyoneDrinks;
    private boolean roundOver;

    // STATE : pour la distribution des gorgées (players = noms dans l'ordre de la table)
    private int seat;
    private int pendingSips;
    private boolean distributing;

    // STATE : gorgées à boire tout de suite (drinkFrom vide = dizaine franchie)
    private int drinkSips;
    private String drinkFrom;

    // GIVE_SIPS : gorgées données à chaque joueur, dans l'ordre de la table
    private List<Integer> amounts;

    // PLAY_CARD : cardIndex vient du joueur, playerIndex est mis par le serveur
    private int cardIndex;
    private int choice;
    private int playerIndex;

    public GamePacket(EventType type) {
        this.type = type;
    }

    public EventType getType() {
        return type;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public List<Card> getHand() {
        return hand;
    }

    public void setHand(List<Card> hand) {
        this.hand = hand;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    // 1 = sens horaire, -1 = anti-horaire
    public int getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        this.direction = direction;
    }

    // joueur dont c'est le tour (ou joueur qui a fini la manche)
    public String getActivePlayer() {
        return activePlayer;
    }

    public void setActivePlayer(String activePlayer) {
        this.activePlayer = activePlayer;
    }

    public boolean isMyTurn() {
        return myTurn;
    }

    public void setMyTurn(boolean myTurn) {
        this.myTurn = myTurn;
    }

    public int getSips() {
        return sips;
    }

    public void setSips(int sips) {
        this.sips = sips;
    }

    public boolean isEveryoneDrinks() {
        return everyoneDrinks;
    }

    public void setEveryoneDrinks(boolean everyoneDrinks) {
        this.everyoneDrinks = everyoneDrinks;
    }

    public boolean isRoundOver() {
        return roundOver;
    }

    public void setRoundOver(boolean roundOver) {
        this.roundOver = roundOver;
    }

    public int getCardIndex() {
        return cardIndex;
    }

    public void setCardIndex(int cardIndex) {
        this.cardIndex = cardIndex;
    }

    // +10 ou -10 pour le Valet, score choisi pour le Joker
    public int getChoice() {
        return choice;
    }

    public void setChoice(int choice) {
        this.choice = choice;
    }

    // place du joueur à la table
    public int getSeat() {
        return seat;
    }

    public void setSeat(int seat) {
        this.seat = seat;
    }

    public int getPendingSips() {
        return pendingSips;
    }

    public void setPendingSips(int pendingSips) {
        this.pendingSips = pendingSips;
    }

    // vrai pour le joueur qui doit distribuer ses gorgées
    public boolean isDistributing() {
        return distributing;
    }

    public void setDistributing(boolean distributing) {
        this.distributing = distributing;
    }

    public int getDrinkSips() {
        return drinkSips;
    }

    public void setDrinkSips(int drinkSips) {
        this.drinkSips = drinkSips;
    }

    // nom du joueur qui donne les gorgées, vide si le joueur boit à cause d'une dizaine
    public String getDrinkFrom() {
        return drinkFrom;
    }

    public void setDrinkFrom(String drinkFrom) {
        this.drinkFrom = drinkFrom;
    }

    public List<Integer> getAmounts() {
        return amounts;
    }

    public void setAmounts(List<Integer> amounts) {
        this.amounts = amounts;
    }

    public int getPlayerIndex() {
        return playerIndex;
    }

    public void setPlayerIndex(int playerIndex) {
        this.playerIndex = playerIndex;
    }
}

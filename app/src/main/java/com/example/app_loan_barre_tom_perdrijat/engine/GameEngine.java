package com.example.app_loan_barre_tom_perdrijat.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngine {

    public static final int MIN_PLAYERS = 1;
    public static final int MAX_PLAYERS = 8;
    public static final int HAND_SIZE = 4;
    public static final int MAX_SCORE = 98;
    public static final int KING_SCORE = 80;
    public static final int SIPS_PER_KING = 8;
    public static final int TEN = 10;
    public static final int JACK_VALUE = 10;

    private GameState state = GameState.LOBBY_WAITING;
    private List<Player> players = new ArrayList<>();
    private Deck deck;
    private List<Card> discard = new ArrayList<>();
    private int currentPlayer;
    private int direction = 1;
    private int score;
    private Card startCard;
    private boolean everyoneDrinks;
    private int pendingSips;

    // prépare la manche : 4 cartes par joueur, premier joueur au hasard
    public boolean startGame(List<String> names) {
        if (names.size() < MIN_PLAYERS || names.size() > MAX_PLAYERS) {
            return false;
        }
        players.clear();
        for (int i = 0; i < names.size(); i++) {
            players.add(new Player(names.get(i)));
        }
        deck = new Deck();
        discard.clear();
        dealCards();
        currentPlayer = new Random().nextInt(players.size());
        direction = 1;
        score = 0;
        startCard = null;
        everyoneDrinks = false;
        pendingSips = 0;
        state = GameState.INITIAL_DRAW;
        return true;
    }

    private void dealCards() {
        for (int i = 0; i < HAND_SIZE; i++) {
            for (int j = 0; j < players.size(); j++) {
                drawCard(players.get(j));
            }
        }
    }

    // tire la carte d'amorce : Valet, Dame et Joker sont remis sous la pioche
    public Card drawStartCard() {
        if (state != GameState.INITIAL_DRAW || startCard != null) {
            return null;
        }
        Card card = deck.draw();
        while (isForbiddenStart(card)) {
            deck.putUnderDeck(card);
            card = deck.draw();
        }
        startCard = card;
        discard.add(card);
        setStartScore(card);
        return card;
    }

    private boolean isForbiddenStart(Card card) {
        int rank = card.getRank();
        return rank == Card.JACK || rank == Card.QUEEN || rank == Card.JOKER;
    }

    // Roi ou 10 : tout le monde boit, sans comptage de gorgées
    private void setStartScore(Card card) {
        int rank = card.getRank();
        if (rank == Card.KING) {
            score = KING_SCORE;
        } else {
            score = rank;
        }
        everyoneDrinks = rank == Card.KING || rank == TEN;
    }

    // le premier tour commence (après l'alerte "Tout le monde boit" s'il y en a une)
    public void startFirstTurn() {
        if (state == GameState.INITIAL_DRAW && startCard != null) {
            state = GameState.AWAITING_TURN_ACTION;
        }
    }

    // le coup est-il permis ? choice : +10 ou -10 pour le Valet, le score pour le Joker
    public boolean isMoveValid(int cardIndex, int choice) {
        if (state != GameState.AWAITING_TURN_ACTION) {
            return false;
        }
        List<Card> hand = players.get(currentPlayer).getHand();
        if (cardIndex < 0 || cardIndex >= hand.size()) {
            return false;
        }
        Card card = hand.get(cardIndex);
        if (card.getRank() == Card.JACK) {
            return isJackChoiceValid(choice);
        }
        if (card.isJoker()) {
            return choice >= 0 && choice <= MAX_SCORE;
        }
        return true;
    }

    // -10 interdit sous 10
    private boolean isJackChoiceValid(int choice) {
        if (choice == JACK_VALUE) {
            return true;
        }
        return choice == -JACK_VALUE && score >= TEN;
    }

    // le joueur actif pose une carte, renvoie null si le coup n'est pas permis
    public PlayResult playCard(int cardIndex, int choice) {
        if (!isMoveValid(cardIndex, choice)) {
            return null;
        }
        Player player = players.get(currentPlayer);
        Card card = player.getHand().remove(cardIndex);
        discard.add(card);
        int oldScore = score;
        score = computeScore(card, choice);

        PlayResult result = new PlayResult();
        result.setCard(card);
        result.setNewScore(score);
        if (score >= MAX_SCORE) {
            endRound(result);
            return result;
        }
        applyCard(card, oldScore, result);
        player.addSips(result.getSipsToDrink());
        drawCard(player);
        endTurn(result);
        return result;
    }

    private int computeScore(Card card, int choice) {
        int rank = card.getRank();
        if (rank == Card.JOKER) {
            return choice;
        }
        if (rank == Card.KING) {
            return KING_SCORE;
        }
        if (rank == Card.JACK) {
            return score + choice;
        }
        if (rank == Card.QUEEN) {
            return score;
        }
        return score + rank;
    }

    // dizaines et pouvoirs : Dame, Roi, dizaine pile, dizaine franchie
    private void applyCard(Card card, int oldScore, PlayResult result) {
        int rank = card.getRank();
        if (rank == Card.QUEEN) {
            direction = -direction;
            result.setReversed(true);
            return;
        }
        if (rank == Card.KING) {
            result.setSipsToGive(SIPS_PER_KING);
            return;
        }
        if (score % TEN == 0) {
            result.setSipsToGive(score / TEN);
            return;
        }
        // seul un franchissement vers le haut coûte, le Joker n'a pas de malus
        boolean crossed = score > oldScore && score / TEN > oldScore / TEN;
        if (rank != Card.JOKER && crossed) {
            result.setSipsToDrink(score / TEN);
        }
    }

    // 98 ou plus : fin de manche, currentPlayer reste le joueur qui a perdu
    private void endRound(PlayResult result) {
        result.setRoundOver(true);
        state = GameState.ROUND_SUMMARY;
    }

    // s'il y a des gorgées à distribuer on attend, sinon joueur suivant
    // seul à la table, personne à qui donner : on passe directement
    private void endTurn(PlayResult result) {
        pendingSips = result.getSipsToGive();
        if (pendingSips > 0 && players.size() > 1) {
            state = GameState.AWAITING_DISTRIBUTION;
        } else {
            nextPlayer();
        }
    }

    private void nextPlayer() {
        int count = players.size();
        currentPlayer = (currentPlayer + direction + count) % count;
        state = GameState.AWAITING_TURN_ACTION;
    }

    // le joueur actif donne des gorgées à un autre joueur
    public boolean giveSips(int playerIndex, int amount) {
        if (state != GameState.AWAITING_DISTRIBUTION) {
            return false;
        }
        if (playerIndex < 0 || playerIndex >= players.size() || playerIndex == currentPlayer) {
            return false;
        }
        if (amount < 1 || amount > pendingSips) {
            return false;
        }
        players.get(playerIndex).addSips(amount);
        pendingSips = pendingSips - amount;
        if (pendingSips == 0) {
            nextPlayer();
        }
        return true;
    }

    private void drawCard(Player player) {
        if (deck.isEmpty()) {
            refillDeck();
        }
        Card card = deck.draw();
        if (card != null) {
            player.getHand().add(card);
        }
    }

    // pioche vide : la défausse est remélangée, la dernière carte reste sur la table
    private void refillDeck() {
        if (discard.size() < 2) {
            return;
        }
        Card top = discard.remove(discard.size() - 1);
        deck.addCards(discard);
        deck.shuffle();
        discard.clear();
        discard.add(top);
    }

    public GameState getState() {
        return state;
    }

    public List<Player> getPlayers() {
        return players;
    }

    // indice du joueur dont c'est le tour
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    // 1 = sens horaire, -1 = anti-horaire
    public int getDirection() {
        return direction;
    }

    public int getScore() {
        return score;
    }

    public Card getStartCard() {
        return startCard;
    }

    public boolean isEveryoneDrinks() {
        return everyoneDrinks;
    }

    public int getPendingSips() {
        return pendingSips;
    }

    public int getDeckSize() {
        return deck.size();
    }

    public Card getLastCard() {
        if (discard.isEmpty()) {
            return null;
        }
        return discard.get(discard.size() - 1);
    }
}

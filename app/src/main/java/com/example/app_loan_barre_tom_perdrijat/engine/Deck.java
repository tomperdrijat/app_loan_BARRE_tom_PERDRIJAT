package com.example.app_loan_barre_tom_perdrijat.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {

    private static final int SUIT_COUNT = 4;
    private static final int JOKER_COUNT = 2;

    // la carte du dessus est la dernière de la liste
    private List<Card> cards = new ArrayList<>();

    // paquet complet de 54 cartes, mélangé
    public Deck() {
        for (int suit = 0; suit < SUIT_COUNT; suit++) {
            for (int rank = Card.ACE; rank <= Card.KING; rank++) {
                cards.add(new Card(rank, suit));
            }
        }
        for (int i = 0; i < JOKER_COUNT; i++) {
            cards.add(new Card(Card.JOKER, Card.NO_SUIT));
        }
        shuffle();
    }

    // paquet fait avec ces cartes, sans mélanger
    public Deck(List<Card> newCards) {
        cards.addAll(newCards);
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    // renvoie null si le paquet est vide
    public Card draw() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(cards.size() - 1);
    }

    public void putUnderDeck(Card card) {
        cards.add(0, card);
    }

    public void addCards(List<Card> newCards) {
        cards.addAll(newCards);
    }

    public List<Card> getCards() {
        return cards;
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }
}

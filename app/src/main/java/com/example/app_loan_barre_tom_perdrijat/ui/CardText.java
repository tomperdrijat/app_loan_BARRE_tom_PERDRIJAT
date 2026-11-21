package com.example.app_loan_barre_tom_perdrijat.ui;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.engine.Card;

// texte et couleur d'une carte, utilisés par les écrans Master et Client
public class CardText {

    // exemple : "7 ♥", "R ♠" ou "Joker"
    public static String format(Context context, Card card) {
        String[] ranks = context.getResources().getStringArray(R.array.card_ranks);
        String rank = ranks[card.getRank()];
        if (card.isJoker()) {
            return rank;
        }
        String[] suits = context.getResources().getStringArray(R.array.card_suits);
        return rank + " " + suits[card.getSuit()];
    }

    // rouge pour cœur et carreau, noir sinon
    public static int getColor(Context context, Card card) {
        if (card.isRed()) {
            return ContextCompat.getColor(context, R.color.red);
        }
        return ContextCompat.getColor(context, R.color.ink);
    }
}

package com.example.app_loan_barre_tom_perdrijat.ui.table;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.app_loan_barre_tom_perdrijat.data.network.EventType;
import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;
import com.example.app_loan_barre_tom_perdrijat.data.network.GameServer;
import com.example.app_loan_barre_tom_perdrijat.engine.Card;
import com.example.app_loan_barre_tom_perdrijat.engine.GameEngine;
import com.example.app_loan_barre_tom_perdrijat.engine.GameState;
import com.example.app_loan_barre_tom_perdrijat.engine.PlayResult;
import com.example.app_loan_barre_tom_perdrijat.engine.Player;

import java.util.ArrayList;
import java.util.List;

// le Master est la seule autorité : il valide les coups et renvoie l'état à chaque joueur
public class GameMasterViewModel extends ViewModel {

    private GameEngine engine = new GameEngine();
    private GameServer server;
    private String lastPlayer = "";
    private MutableLiveData<GameEngine> table = new MutableLiveData<>();

    // l'écran observe le moteur : il est renvoyé à chaque changement
    public LiveData<GameEngine> getTable() {
        return table;
    }

    public GameEngine getEngine() {
        return engine;
    }

    // nom du dernier joueur qui a posé une carte, vide au début
    public String getLastPlayer() {
        return lastPlayer;
    }

    // lance la manche avec les joueurs connectés
    public boolean startGame(GameServer server) {
        this.server = server;
        List<String> names = server.lockPlayers();
        engine = new GameEngine();
        lastPlayer = "";
        if (!engine.startGame(names)) {
            return false;
        }
        server.sendToAll(new GamePacket(EventType.GAME_START));
        return true;
    }

    // tire la carte d'amorce une seule fois et envoie les mains aux joueurs
    public Card drawStartCard() {
        if (engine.getStartCard() == null) {
            engine.drawStartCard();
            sendStates();
        }
        return engine.getStartCard();
    }

    public void startFirstTurn() {
        engine.startFirstTurn();
        sendStates();
        table.setValue(engine);
    }

    // un joueur demande à poser une carte
    public void onRequest(GamePacket packet) {
        if (packet == null || packet.getType() != EventType.PLAY_CARD) {
            return;
        }
        if (packet.getPlayerIndex() != engine.getCurrentPlayer()) {
            return;
        }
        String name = engine.getPlayers().get(engine.getCurrentPlayer()).getName();
        PlayResult result = engine.playCard(packet.getCardIndex(), packet.getChoice());
        if (result == null) {
            return;
        }
        lastPlayer = name;
        sendStates();
        table.setValue(engine);
    }

    private void sendStates() {
        int count = engine.getPlayers().size();
        for (int seat = 0; seat < count; seat++) {
            server.sendTo(seat, makeState(seat));
        }
    }

    // chaque joueur ne reçoit que sa propre main
    private GamePacket makeState(int seat) {
        Player player = engine.getPlayers().get(seat);
        Player active = engine.getPlayers().get(engine.getCurrentPlayer());
        GameState state = engine.getState();
        GamePacket packet = new GamePacket(EventType.STATE);
        packet.setHand(new ArrayList<Card>(player.getHand()));
        packet.setScore(engine.getScore());
        packet.setDirection(engine.getDirection());
        packet.setActivePlayer(active.getName());
        packet.setMyTurn(state == GameState.AWAITING_TURN_ACTION && engine.getCurrentPlayer() == seat);
        packet.setSips(player.getSips());
        packet.setEveryoneDrinks(state == GameState.INITIAL_DRAW && engine.isEveryoneDrinks());
        packet.setRoundOver(state == GameState.ROUND_SUMMARY);
        return packet;
    }
}

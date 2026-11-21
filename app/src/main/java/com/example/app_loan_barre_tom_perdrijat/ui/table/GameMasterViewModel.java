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

    // gorgées à faire boire à chaque joueur, envoyées une seule fois dans le prochain STATE
    private int[] drinkSips = new int[0];
    private String[] drinkFrom = new String[0];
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
        resetNotices();
        server.sendToAll(new GamePacket(EventType.GAME_START));
        return true;
    }

    // nouvelle manche avec les joueurs encore connectés, seulement après la fin d'une manche
    public boolean replay() {
        if (engine.getState() != GameState.ROUND_SUMMARY) {
            return false;
        }
        boolean started = startGame(server);
        if (started) {
            table.setValue(engine);
        }
        return started;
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

    // un joueur demande à poser une carte, à distribuer ses gorgées ou à rejouer
    public void onRequest(GamePacket packet) {
        if (packet == null) {
            return;
        }
        if (packet.getType() == EventType.REPLAY) {
            replay();
            return;
        }
        if (packet.getPlayerIndex() != engine.getCurrentPlayer()) {
            return;
        }
        if (packet.getType() == EventType.GIVE_SIPS) {
            giveSips(packet.getAmounts());
            return;
        }
        if (packet.getType() != EventType.PLAY_CARD) {
            return;
        }
        String name = engine.getPlayers().get(engine.getCurrentPlayer()).getName();
        PlayResult result = engine.playCard(packet.getCardIndex(), packet.getChoice());
        if (result == null) {
            return;
        }
        lastPlayer = name;
        drinkSips[packet.getPlayerIndex()] = result.getSipsToDrink();
        sendStates();
        resetNotices();
        table.setValue(engine);
    }

    // le joueur actif répartit ses gorgées : le total doit être exact
    private void giveSips(List<Integer> amounts) {
        if (!isDistributionValid(amounts)) {
            return;
        }
        String giver = engine.getPlayers().get(engine.getCurrentPlayer()).getName();
        for (int i = 0; i < amounts.size(); i++) {
            if (amounts.get(i) > 0) {
                engine.giveSips(i, amounts.get(i));
                drinkSips[i] = amounts.get(i);
                drinkFrom[i] = giver;
            }
        }
        sendStates();
        resetNotices();
        table.setValue(engine);
    }

    // plus aucune gorgée à annoncer
    private void resetNotices() {
        int count = engine.getPlayers().size();
        drinkSips = new int[count];
        drinkFrom = new String[count];
        for (int i = 0; i < count; i++) {
            drinkFrom[i] = "";
        }
    }

    private boolean isDistributionValid(List<Integer> amounts) {
        if (engine.getState() != GameState.AWAITING_DISTRIBUTION) {
            return false;
        }
        if (amounts == null || amounts.size() != engine.getPlayers().size()) {
            return false;
        }
        int total = 0;
        for (int i = 0; i < amounts.size(); i++) {
            Integer amount = amounts.get(i);
            if (amount == null || amount < 0) {
                return false;
            }
            if (amount > 0 && i == engine.getCurrentPlayer()) {
                return false;
            }
            total = total + amount;
        }
        return total == engine.getPendingSips();
    }

    private List<String> getNames() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < engine.getPlayers().size(); i++) {
            names.add(engine.getPlayers().get(i).getName());
        }
        return names;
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
        packet.setSeat(seat);
        packet.setPlayers(getNames());
        packet.setPendingSips(engine.getPendingSips());
        packet.setDistributing(state == GameState.AWAITING_DISTRIBUTION && engine.getCurrentPlayer() == seat);
        packet.setDrinkSips(drinkSips[seat]);
        packet.setDrinkFrom(drinkFrom[seat]);
        return packet;
    }
}

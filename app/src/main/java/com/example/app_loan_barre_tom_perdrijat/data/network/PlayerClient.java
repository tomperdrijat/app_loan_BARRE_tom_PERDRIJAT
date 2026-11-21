package com.example.app_loan_barre_tom_perdrijat.data.network;

import androidx.lifecycle.MutableLiveData;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.List;

public class PlayerClient extends WebSocketClient {

    public static final int IDLE = 0;
    public static final int CONNECTED = 1;
    public static final int FAILED = 2;
    public static final int FULL = 3;
    public static final int CLOSED = 4;

    private static final int CONNECT_TIMEOUT = 5000;

    private Gson gson = new Gson();
    private String pseudo;
    private MutableLiveData<Integer> status;
    private MutableLiveData<List<String>> players;
    private MutableLiveData<String> host;
    private MutableLiveData<GamePacket> game;
    private boolean opened = false;
    private boolean finished = false;

    public PlayerClient(URI uri, String pseudo, MutableLiveData<Integer> status,
                        MutableLiveData<List<String>> players, MutableLiveData<String> host,
                        MutableLiveData<GamePacket> game) {
        super(uri, new Draft_6455(), null, CONNECT_TIMEOUT);
        this.pseudo = pseudo;
        this.status = status;
        this.players = players;
        this.host = host;
        this.game = game;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        opened = true;
        GamePacket packet = new GamePacket(EventType.JOIN);
        packet.setPseudo(pseudo);
        send(gson.toJson(packet));
        status.postValue(CONNECTED);
    }

    @Override
    public void onMessage(String message) {
        GamePacket packet = readPacket(message);
        if (packet == null || finished) {
            return;
        }
        if (packet.getType() == EventType.PLAYER_LIST) {
            host.postValue(packet.getHost());
            players.postValue(packet.getPlayers());
        } else if (packet.getType() == EventType.TABLE_FULL) {
            finish(FULL);
        } else if (packet.getType() == EventType.GAME_START || packet.getType() == EventType.STATE) {
            game.postValue(packet);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        finish(CLOSED);
    }

    @Override
    public void onError(Exception ex) {
        if (opened) {
            finish(CLOSED);
        } else {
            finish(FAILED);
        }
    }

    public void sendPlayCard(int cardIndex, int choice) {
        if (!isOpen()) {
            return;
        }
        GamePacket packet = new GamePacket(EventType.PLAY_CARD);
        packet.setCardIndex(cardIndex);
        packet.setChoice(choice);
        send(gson.toJson(packet));
    }

    public void sendGiveSips(List<Integer> amounts) {
        if (!isOpen()) {
            return;
        }
        GamePacket packet = new GamePacket(EventType.GIVE_SIPS);
        packet.setAmounts(amounts);
        send(gson.toJson(packet));
    }

    public void sendReplay() {
        if (isOpen()) {
            send(gson.toJson(new GamePacket(EventType.REPLAY)));
        }
    }

    // le joueur part de lui-même : on n'envoie plus rien à l'écran
    public synchronized void leave() {
        finished = true;
        close();
    }

    private GamePacket readPacket(String message) {
        try {
            return gson.fromJson(message, GamePacket.class);
        } catch (JsonSyntaxException e) {
            return null;
        }
    }

    // un seul résultat final : le premier gagne (ex. TABLE_FULL puis fermeture)
    private synchronized void finish(int result) {
        if (finished) {
            return;
        }
        finished = true;
        status.postValue(result);
    }
}

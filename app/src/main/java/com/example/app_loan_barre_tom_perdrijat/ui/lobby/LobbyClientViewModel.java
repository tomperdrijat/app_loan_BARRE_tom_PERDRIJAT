package com.example.app_loan_barre_tom_perdrijat.ui.lobby;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;
import com.example.app_loan_barre_tom_perdrijat.data.network.PlayerClient;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public class LobbyClientViewModel extends ViewModel {

    private PlayerClient client;
    private MutableLiveData<Integer> status = new MutableLiveData<>(PlayerClient.IDLE);
    private MutableLiveData<List<String>> players = new MutableLiveData<>(new ArrayList<String>());
    private MutableLiveData<String> host = new MutableLiveData<>("");
    private MutableLiveData<GamePacket> game = new MutableLiveData<>();

    public LiveData<Integer> getStatus() {
        return status;
    }

    public LiveData<List<String>> getPlayers() {
        return players;
    }

    public LiveData<String> getHost() {
        return host;
    }

    // dernier message de la partie reçu du Master (GAME_START ou STATE)
    public LiveData<GamePacket> getGame() {
        return game;
    }

    public void playCard(int cardIndex, int choice) {
        if (client != null) {
            client.sendPlayCard(cardIndex, choice);
        }
    }

    public void giveSips(List<Integer> amounts) {
        if (client != null) {
            client.sendGiveSips(amounts);
        }
    }

    public void replay() {
        if (client != null) {
            client.sendReplay();
        }
    }

    public void connect(String url, String pseudo) {
        leave();
        try {
            client = new PlayerClient(new URI(url), pseudo, status, players, host, game);
            client.connect();
        } catch (URISyntaxException e) {
            status.setValue(PlayerClient.FAILED);
        }
    }

    // coupe la connexion et remet tout à zéro
    public void leave() {
        if (client != null) {
            client.leave();
            client = null;
        }
        status.setValue(PlayerClient.IDLE);
        players.setValue(new ArrayList<String>());
        host.setValue("");
        game.setValue(null);
    }

    @Override
    protected void onCleared() {
        if (client != null) {
            client.leave();
        }
    }
}

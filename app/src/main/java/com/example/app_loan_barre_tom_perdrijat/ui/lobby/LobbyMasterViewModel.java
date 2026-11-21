package com.example.app_loan_barre_tom_perdrijat.ui.lobby;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.app_loan_barre_tom_perdrijat.data.network.GameServer;
import com.example.app_loan_barre_tom_perdrijat.data.network.GamePacket;

import java.util.ArrayList;
import java.util.List;

public class LobbyMasterViewModel extends ViewModel {

    private GameServer server;
    private String ip;
    private MutableLiveData<List<String>> players = new MutableLiveData<>(new ArrayList<String>());
    private MutableLiveData<Boolean> failed = new MutableLiveData<>(false);
    private MutableLiveData<GamePacket> requests = new MutableLiveData<>();

    public LiveData<List<String>> getPlayers() {
        return players;
    }

    public LiveData<Boolean> getFailed() {
        return failed;
    }

    // demandes des joueurs pendant la partie (PLAY_CARD...)
    public LiveData<GamePacket> getRequests() {
        return requests;
    }

    // la demande est traitée : le prochain écran ne doit pas la recevoir une seconde fois
    public void clearRequest() {
        requests.setValue(null);
    }

    public GameServer getServer() {
        return server;
    }

    public String getIp() {
        return ip;
    }

    public boolean isRunning() {
        return server != null;
    }

    // host = pseudo du Master, envoyé aux joueurs pour le nom de la table
    public void startServer(String host) {
        stopServer();
        players.setValue(new ArrayList<String>());
        failed.setValue(false);
        requests = new MutableLiveData<>();
        ip = GameServer.findIp();
        if (ip == null) {
            return;
        }
        server = new GameServer(host, players, failed, requests);
        server.start();
    }

    public void stopServer() {
        if (server != null) {
            server.shutdown();
            server = null;
        }
    }

    @Override
    protected void onCleared() {
        stopServer();
    }
}

package com.example.app_loan_barre_tom_perdrijat.ui.lobby;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.app_loan_barre_tom_perdrijat.data.network.GameServer;

import java.util.ArrayList;
import java.util.List;

public class LobbyMasterViewModel extends ViewModel {

    private GameServer server;
    private String ip;
    private MutableLiveData<List<String>> players = new MutableLiveData<>(new ArrayList<String>());
    private MutableLiveData<Boolean> failed = new MutableLiveData<>(false);

    public LiveData<List<String>> getPlayers() {
        return players;
    }

    public LiveData<Boolean> getFailed() {
        return failed;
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
        ip = GameServer.findIp();
        if (ip == null) {
            return;
        }
        server = new GameServer(host, players, failed);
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

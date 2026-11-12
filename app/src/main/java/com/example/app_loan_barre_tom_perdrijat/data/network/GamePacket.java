package com.example.app_loan_barre_tom_perdrijat.data.network;

import java.util.List;

public class GamePacket {

    private EventType type;
    private String pseudo;
    private String host;
    private List<String> players;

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
}

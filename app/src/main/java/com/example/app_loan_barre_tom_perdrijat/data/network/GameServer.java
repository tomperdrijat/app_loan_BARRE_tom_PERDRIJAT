package com.example.app_loan_barre_tom_perdrijat.data.network;

import androidx.lifecycle.MutableLiveData;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GameServer extends WebSocketServer {

    public static final int PORT = 8080;
    public static final int MIN_PLAYERS = 1;
    public static final int MAX_PLAYERS = 8;

    private static final int STOP_TIMEOUT = 1000;

    private Gson gson = new Gson();
    private String host;
    private Map<WebSocket, String> players = new LinkedHashMap<>();
    private MutableLiveData<List<String>> playersLive;
    private MutableLiveData<Boolean> failed;
    private MutableLiveData<GamePacket> requests;
    private List<WebSocket> seats = new ArrayList<>();
    private boolean started = false;

    public GameServer(String host, MutableLiveData<List<String>> playersLive,
                      MutableLiveData<Boolean> failed, MutableLiveData<GamePacket> requests) {
        super(new InetSocketAddress(PORT));
        this.host = host;
        this.playersLive = playersLive;
        this.failed = failed;
        this.requests = requests;
        setReuseAddr(true);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        // le joueur n'est ajouté qu'à la réception de son message JOIN
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        removePlayer(conn);
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        GamePacket packet = readPacket(message);
        if (packet == null) {
            return;
        }
        if (packet.getType() == EventType.JOIN) {
            addPlayer(conn, packet.getPseudo());
        } else if (packet.getType() == EventType.PLAY_CARD || packet.getType() == EventType.GIVE_SIPS
                || packet.getType() == EventType.REPLAY) {
            askPlay(conn, packet);
        }
    }

    // conn est null quand le serveur lui-même n'a pas pu démarrer
    @Override
    public void onError(WebSocket conn, Exception ex) {
        if (conn == null) {
            failed.postValue(true);
        }
    }

    @Override
    public void onStart() {
    }

    public void shutdown() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    stop(STOP_TIMEOUT);
                } catch (InterruptedException e) {
                    // rien à faire, le serveur s'arrête
                }
            }
        }).start();
    }

    // adresse du Master sur le Wi-Fi ou le hotspot, null s'il n'y en a pas
    public static String findIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface net = interfaces.nextElement();
                String ip = readIp(net);
                if (ip != null) {
                    return ip;
                }
            }
        } catch (SocketException e) {
            return null;
        }
        return null;
    }

    private static String readIp(NetworkInterface net) throws SocketException {
        String name = net.getName();
        boolean wifi = name.contains("wlan") || name.startsWith("ap") || name.startsWith("eth");
        if (!wifi || !net.isUp()) {
            return null;
        }
        Enumeration<InetAddress> addresses = net.getInetAddresses();
        while (addresses.hasMoreElements()) {
            InetAddress address = addresses.nextElement();
            if (address instanceof Inet4Address && address.isSiteLocalAddress()) {
                return address.getHostAddress();
            }
        }
        return null;
    }

    private GamePacket readPacket(String message) {
        try {
            return gson.fromJson(message, GamePacket.class);
        } catch (JsonSyntaxException e) {
            return null;
        }
    }

    private synchronized void addPlayer(WebSocket conn, String pseudo) {
        if (pseudo == null || pseudo.isEmpty() || players.containsKey(conn)) {
            return;
        }
        if (started || players.size() >= MAX_PLAYERS) {
            conn.send(gson.toJson(new GamePacket(EventType.TABLE_FULL)));
            conn.close();
            return;
        }
        players.put(conn, pseudo);
        sendPlayerList();
    }

    private synchronized void removePlayer(WebSocket conn) {
        if (players.remove(conn) != null && !started) {
            sendPlayerList();
        }
    }

    // la manche commence : les joueurs gardent leur place (indice dans la liste)
    public synchronized List<String> lockPlayers() {
        started = true;
        seats = new ArrayList<>(players.keySet());
        return new ArrayList<>(players.values());
    }

    public synchronized void sendTo(int seat, GamePacket packet) {
        WebSocket conn = seats.get(seat);
        if (conn.isOpen()) {
            conn.send(gson.toJson(packet));
        }
    }

    public void sendToAll(GamePacket packet) {
        broadcast(gson.toJson(packet));
    }

    // la place est donnée par le serveur : un joueur ne peut pas jouer pour un autre
    private synchronized void askPlay(WebSocket conn, GamePacket packet) {
        int seat = seats.indexOf(conn);
        if (seat < 0) {
            return;
        }
        packet.setPlayerIndex(seat);
        requests.postValue(packet);
    }

    private void sendPlayerList() {
        List<String> names = new ArrayList<>(players.values());
        GamePacket packet = new GamePacket(EventType.PLAYER_LIST);
        packet.setHost(host);
        packet.setPlayers(names);
        broadcast(gson.toJson(packet));
        playersLive.postValue(names);
    }
}

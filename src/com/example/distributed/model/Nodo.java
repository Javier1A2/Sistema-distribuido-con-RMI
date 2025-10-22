package com.example.distributed.model;

import java.io.Serializable;

public class Nodo implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String host;
    private final int port;

    public Nodo(String id, String host, int port) {
        this.id = id;
        this.host = host;
        this.port = port;
    }

    public String getId() { return id; }
    public String getHost() { return host; }
    public int getPort() { return port; }
}

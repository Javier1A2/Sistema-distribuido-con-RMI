package com.example.distributed.impl;

import com.example.distributed.api.NodoService;
import com.example.distributed.model.Nodo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NodoServiceImpl extends UnicastRemoteObject implements NodoService {
    private static final long serialVersionUID = 1L;
    private final List<Nodo> nodes = new CopyOnWriteArrayList<>();

    protected NodoServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public void registerNode(Nodo node) throws RemoteException {
        nodes.add(node);
    }

    @Override
    public List<Nodo> listNodes() throws RemoteException {
        return new ArrayList<>(nodes);
    }
}

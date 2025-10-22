package com.example.distributed.impl;

import com.example.distributed.api.BalanceadorCargaService;
import com.example.distributed.model.BalanceInfo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class BalanceadorCargaImpl extends UnicastRemoteObject implements BalanceadorCargaService {
    private static final long serialVersionUID = 1L;
    private final NodoServiceImpl nodoService;

    protected BalanceadorCargaImpl(NodoServiceImpl nodoService) throws RemoteException {
        super();
        this.nodoService = nodoService;
    }

    @Override
    public BalanceInfo getLoad() throws RemoteException {
        Map<String,Integer> loads = new HashMap<>();
        nodoService.listNodes().forEach(n -> loads.put(n.getId(), (int)(Math.random()*10)));
        return new BalanceInfo(loads);
    }
}

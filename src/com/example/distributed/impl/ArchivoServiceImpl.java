package com.example.distributed.impl;

import com.example.distributed.api.ArchivoService;
import com.example.distributed.model.Archivo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class ArchivoServiceImpl extends UnicastRemoteObject implements ArchivoService {
    private static final long serialVersionUID = 1L;
    private final ConcurrentMap<String, Archivo> store = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, byte[]> content = new ConcurrentHashMap<>();

    protected ArchivoServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public String store(byte[] data, String owner, String token) throws RemoteException {
        String id = UUID.randomUUID().toString();
        Archivo a = new Archivo(id, owner, data == null ? 0 : data.length, Instant.now());
        store.put(id, a);
        content.put(id, data == null ? new byte[0] : data);
        return id;
    }

    @Override
    public Archivo getMeta(String id, String token) throws RemoteException {
        return store.get(id);
    }

    @Override
    public byte[] download(String id, String token) throws RemoteException {
        return content.get(id);
    }

    @Override
    public java.util.List<Archivo> listFiles(String owner, String token) throws RemoteException {
        java.util.List<Archivo> out = new java.util.ArrayList<>();
        for (Archivo a : store.values()) if (owner == null || owner.equals(a.getOwner())) out.add(a);
        return out;
    }

    @Override
    public boolean delete(String id, String token) throws RemoteException {
        Archivo r = store.remove(id);
        content.remove(id);
        return r != null;
    }

    @Override
    public boolean update(String id, byte[] data, String token) throws RemoteException {
        Archivo a = store.get(id);
        if (a == null) return false;
        Archivo na = new Archivo(a.getId(), a.getOwner(), data == null ? 0 : data.length, a.getCreatedAt());
        store.put(id, na);
        content.put(id, data == null ? new byte[0] : data);
        return true;
    }
}

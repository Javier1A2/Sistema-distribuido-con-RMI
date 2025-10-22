package com.example.distributed.impl;

import com.example.distributed.api.UserService;
import com.example.distributed.model.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class UserServiceImpl extends UnicastRemoteObject implements UserService {
    private static final long serialVersionUID = 1L;
    private final ConcurrentMap<String, User> users = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, String> tokens = new ConcurrentHashMap<>(); // token -> username
    private final SecureRandom random = new SecureRandom();

    protected UserServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean register(String username, String password) throws RemoteException {
        String hash = hash(password);
        User u = new User(username, hash);
        return users.putIfAbsent(username, u) == null;
    }

    @Override
    public String authenticate(String username, String password) throws RemoteException {
        User u = users.get(username);
        if (u == null) return null;
        if (!u.getPasswordHash().equals(hash(password))) return null;
        // generar token simple (no JWT) - para demo
        byte[] t = new byte[24];
        random.nextBytes(t);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(t);
        tokens.put(token, username);
        return token;
    }

    // Exponer método package-private para que el controlador de seguridad pueda validar
    String validateTokenInternal(String token) {
        return tokens.get(token);
    }

    @Override
    public User getUser(String username, String token) throws RemoteException {
        if (username == null || token == null) return null;
        String owner = tokens.get(token);
        if (owner == null) return null;
        // simple authorization: user can fetch self or any if token valid
        return users.get(username);
    }

    private String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(password.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(d);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

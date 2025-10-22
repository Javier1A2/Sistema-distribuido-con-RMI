package com.example.distributed.impl;

import com.example.distributed.api.ControladorSeguridadService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ControladorSeguridadImpl extends UnicastRemoteObject implements ControladorSeguridadService {
    private static final long serialVersionUID = 1L;
    private final UserServiceImpl userService;

    protected ControladorSeguridadImpl(UserServiceImpl userService) throws RemoteException {
        super();
        this.userService = userService;
    }

    @Override
    public String validateToken(String token) throws RemoteException {
        if (token == null) return null;
        return userService.validateTokenInternal(token);
    }
}

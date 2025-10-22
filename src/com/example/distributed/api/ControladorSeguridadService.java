package com.example.distributed.api;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ControladorSeguridadService extends Remote {
    // Validar token y devolver username si válido, o null
    String validateToken(String token) throws RemoteException;
}

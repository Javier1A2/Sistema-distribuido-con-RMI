package com.example.distributed.api;

import com.example.distributed.model.User;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface UserService extends Remote {
    // Registrar un nuevo usuario (username único)
    boolean register(String username, String password) throws RemoteException;

    // Autenticar y devolver token simple (devuelve token o null)
    String authenticate(String username, String password) throws RemoteException;

    // Obtener usuario; devuelve User o null
    User getUser(String username, String token) throws RemoteException;
}

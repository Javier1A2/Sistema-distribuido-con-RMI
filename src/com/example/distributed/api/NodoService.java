package com.example.distributed.api;

import com.example.distributed.model.Nodo;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface NodoService extends Remote {
    void registerNode(Nodo node) throws RemoteException;
    List<Nodo> listNodes() throws RemoteException;
}

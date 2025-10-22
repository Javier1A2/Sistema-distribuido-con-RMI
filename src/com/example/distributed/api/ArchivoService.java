package com.example.distributed.api;

import com.example.distributed.model.Archivo;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ArchivoService extends Remote {
    String store(byte[] data, String owner, String token) throws RemoteException;
    Archivo getMeta(String id, String token) throws RemoteException;
    byte[] download(String id, String token) throws RemoteException;
    java.util.List<Archivo> listFiles(String owner, String token) throws RemoteException;
    boolean delete(String id, String token) throws RemoteException;
    boolean update(String id, byte[] data, String token) throws RemoteException;
}

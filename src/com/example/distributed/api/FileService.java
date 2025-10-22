package com.example.distributed.api;

import com.example.distributed.model.FileMeta;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface FileService extends Remote {
    String upload(byte[] data, String owner, String token) throws RemoteException;
    FileMeta getMeta(String id, String token) throws RemoteException;
    byte[] download(String id, String token) throws RemoteException;
    List<FileMeta> listFiles(String owner, String token) throws RemoteException;
}

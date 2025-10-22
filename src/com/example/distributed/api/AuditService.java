package com.example.distributed.api;

import com.example.distributed.model.AuditEntry;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface AuditService extends Remote {
    void record(AuditEntry entry) throws RemoteException;
    List<AuditEntry> query(String actor, long sinceEpochMillis) throws RemoteException;
}

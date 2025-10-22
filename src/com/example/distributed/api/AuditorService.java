package com.example.distributed.api;

import com.example.distributed.model.Auditor;
import com.example.distributed.model.AuditEntry;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface AuditorService extends Remote {
    void registerAuditor(Auditor auditor) throws RemoteException;
    void record(AuditEntry entry) throws RemoteException;
    List<AuditEntry> query(String actor, long sinceEpochMillis) throws RemoteException;
}

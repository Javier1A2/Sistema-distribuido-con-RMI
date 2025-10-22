package com.example.distributed.impl;

import com.example.distributed.api.AuditorService;
import com.example.distributed.model.Auditor;
import com.example.distributed.model.AuditEntry;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AuditorServiceImpl extends UnicastRemoteObject implements AuditorService {
    private static final long serialVersionUID = 1L;
    private final List<Auditor> auditors = new CopyOnWriteArrayList<>();
    private final List<AuditEntry> entries = new CopyOnWriteArrayList<>();

    protected AuditorServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public void registerAuditor(Auditor auditor) throws RemoteException {
        auditors.add(auditor);
    }

    @Override
    public void record(AuditEntry entry) throws RemoteException {
        entries.add(entry);
    }

    @Override
    public List<AuditEntry> query(String actor, long sinceEpochMillis) throws RemoteException {
        List<AuditEntry> out = new ArrayList<>();
        for (AuditEntry e : entries) {
            if ((actor == null || actor.equals(e.getActor())) && e.getTimestamp().toEpochMilli() >= sinceEpochMillis) {
                out.add(e);
            }
        }
        return Collections.unmodifiableList(out);
    }
}

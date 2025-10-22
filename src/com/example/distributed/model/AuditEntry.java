package com.example.distributed.model;

import java.io.Serializable;
import java.time.Instant;

public class AuditEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Instant timestamp;
    private final String actor;
    private final String action;
    private final String details;

    public AuditEntry(Instant timestamp, String actor, String action, String details) {
        this.timestamp = timestamp;
        this.actor = actor;
        this.action = action;
        this.details = details;
    }

    public Instant getTimestamp() { return timestamp; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
}

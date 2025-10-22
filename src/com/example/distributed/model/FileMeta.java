package com.example.distributed.model;

import java.io.Serializable;
import java.time.Instant;

public class FileMeta implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String owner;
    private final long size;
    private final Instant createdAt;

    public FileMeta(String id, String owner, long size, Instant createdAt) {
        this.id = id;
        this.owner = owner;
        this.size = size;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getOwner() { return owner; }
    public long getSize() { return size; }
    public Instant getCreatedAt() { return createdAt; }
}

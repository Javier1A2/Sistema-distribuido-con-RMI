package com.example.distributed.model;

import java.io.Serializable;

public class Auditor implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String name;

    public Auditor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}

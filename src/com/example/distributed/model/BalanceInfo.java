package com.example.distributed.model;

import java.io.Serializable;
import java.util.Map;

public class BalanceInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String,Integer> loadPerNode;

    public BalanceInfo(Map<String,Integer> loadPerNode) {
        this.loadPerNode = loadPerNode;
    }

    public Map<String,Integer> getLoadPerNode() { return loadPerNode; }
}

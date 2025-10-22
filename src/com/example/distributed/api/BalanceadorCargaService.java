package com.example.distributed.api;

import com.example.distributed.model.BalanceInfo;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface BalanceadorCargaService extends Remote {
    BalanceInfo getLoad() throws RemoteException;
}

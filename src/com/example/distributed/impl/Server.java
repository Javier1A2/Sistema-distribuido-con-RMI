package com.example.distributed.impl;

import com.example.distributed.api.UserService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {
    public static void main(String[] args) {
        try {
            // crear registro RMI local en el puerto 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            UserServiceImpl userService = new UserServiceImpl();
            ArchivoServiceImpl archivoService = new ArchivoServiceImpl();
            AuditorServiceImpl auditorService = new AuditorServiceImpl();
            NodoServiceImpl nodoService = new NodoServiceImpl();
            ControladorSeguridadImpl seguridad = new ControladorSeguridadImpl(userService);
            BalanceadorCargaImpl balanceador = new BalanceadorCargaImpl(nodoService);

            registry.rebind("UserService", userService);
            registry.rebind("ArchivoService", archivoService);
            registry.rebind("AuditorService", auditorService);
            registry.rebind("NodoService", nodoService);
            registry.rebind("ControladorSeguridad", seguridad);
            registry.rebind("BalanceadorCarga", balanceador);

            System.out.println("Server listo: servicios registrados en el RMI Registry");

            // arrancar web server para demo UI
            try {
                WebServer web = new WebServer(8080, userService, archivoService, nodoService, seguridad, balanceador, auditorService);
                web.start();
            } catch (Exception e) {
                System.err.println("No se pudo iniciar WebServer: " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}

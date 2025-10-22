package com.example.distributed.impl;

import com.example.distributed.api.UserService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
 

public class Client {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            UserService userService = (UserService) registry.lookup("UserService");
            com.example.distributed.api.ArchivoService archivoService = (com.example.distributed.api.ArchivoService) registry.lookup("ArchivoService");
            com.example.distributed.api.AuditorService auditorService = (com.example.distributed.api.AuditorService) registry.lookup("AuditorService");
            com.example.distributed.api.NodoService nodoService = (com.example.distributed.api.NodoService) registry.lookup("NodoService");
            com.example.distributed.api.ControladorSeguridadService seguridad = (com.example.distributed.api.ControladorSeguridadService) registry.lookup("ControladorSeguridad");
            com.example.distributed.api.BalanceadorCargaService balanceador = (com.example.distributed.api.BalanceadorCargaService) registry.lookup("BalanceadorCarga");

            String username = "alice";
            String password = "secret";

            boolean created = userService.register(username, password);
            System.out.println("Usuario creado: " + created);

            String token = userService.authenticate(username, password);
            if (token == null) {
                System.out.println("Autenticación fallida");
                return;
            }
            System.out.println("Token: " + token);

            com.example.distributed.model.User u = userService.getUser(username, token);
            System.out.println("Usuario recuperado: " + (u != null ? u.getUsername() : "no encontrado"));

            // Probar archivo
            String fid = archivoService.store(new byte[10], username, token);
            System.out.println("Archivo almacenado: " + fid);

            com.example.distributed.model.Archivo meta = archivoService.getMeta(fid, token);
            System.out.println("Meta archivo owner: " + (meta != null ? meta.getOwner() : "null"));

            // Registrar y consultar varios nodos con diferentes nombres
            com.example.distributed.model.Nodo nodoA = new com.example.distributed.model.Nodo("nodoA", "localhost", 1099);
            com.example.distributed.model.Nodo nodoB = new com.example.distributed.model.Nodo("nodoB", "localhost", 1100);
            com.example.distributed.model.Nodo nodoC = new com.example.distributed.model.Nodo("nodoC", "localhost", 1101);
            nodoService.registerNode(nodoA);
            nodoService.registerNode(nodoB);
            nodoService.registerNode(nodoC);
            System.out.println("Nodos registrados: " + nodoService.listNodes().size());

            // Validar token via controlador seguridad
            String who = seguridad.validateToken(token);
            System.out.println("Controlador seguridad validó token como: " + who);

            // Obtener info de balanceador
            com.example.distributed.model.BalanceInfo info = balanceador.getLoad();
            System.out.println("Balance info nodos: " + info.getLoadPerNode().size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
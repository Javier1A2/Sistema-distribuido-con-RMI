package com.example.distributed.impl;

import com.example.distributed.model.Archivo;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class WebServer {
    private final UserServiceImpl userService;
    private final ArchivoServiceImpl archivoService;
    private final NodoServiceImpl nodoService;
    private final ControladorSeguridadImpl seguridad;
    private final BalanceadorCargaImpl balanceador;
    private final AuditorServiceImpl auditorService;
    private final HttpServer server;
    private final Path webRoot;

    public WebServer(int port,
                     UserServiceImpl userService,
                     ArchivoServiceImpl archivoService,
                     NodoServiceImpl nodoService,
                     ControladorSeguridadImpl seguridad,
                     BalanceadorCargaImpl balanceador,
                     AuditorServiceImpl auditorService) throws IOException {
        this.userService = userService;
        this.archivoService = archivoService;
        this.nodoService = nodoService;
        this.seguridad = seguridad;
        this.balanceador = balanceador;
        this.auditorService = auditorService;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.webRoot = Paths.get(System.getProperty("user.dir"), "web");
        createContexts();
    }

    private void createContexts() {
        server.createContext("/", new StaticHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/auth", new AuthHandler());
        server.createContext("/api/user", new GetUserHandler());
        server.createContext("/api/nodes", new NodesHandler());
        server.createContext("/api/registerNode", new RegisterNodeHandler());
        server.createContext("/api/storeFile", new StoreFileHandler());
    server.createContext("/api/listFiles", new ListFilesHandler());
    server.createContext("/api/download", new DownloadHandler());
    server.createContext("/api/deleteFile", new DeleteHandler());
    server.createContext("/api/updateFile", new UpdateHandler());
        server.createContext("/api/balance", new BalanceHandler());
    }

    public void start() {
        server.start();
        System.out.println("Web server started at http://localhost:" + server.getAddress().getPort());
    }

    private class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            URI uri = exchange.getRequestURI();
            String path = uri.getPath();
            if (path.equals("/")) path = "/index.html";
            Path file = webRoot.resolve(path.substring(1)).normalize();
            if (!file.startsWith(webRoot) || !Files.exists(file)) {
                writeResponse(exchange, 404, "Not found");
                return;
            }
            String type = Files.probeContentType(file);
            if (type == null) type = "application/octet-stream";
            Headers h = exchange.getResponseHeaders();
            h.set("Content-Type", type);
            byte[] bytes = Files.readAllBytes(file);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                writeResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            Map<String,String> params = readForm(exchange);
            String username = params.get("username");
            String password = params.get("password");
            try {
                boolean ok = userService.register(username, password);
                writeResponse(exchange, 200, "{\"created\":" + ok + "}");
            } catch (RemoteException e) {
                writeResponse(exchange, 500, "error");
            }
        }
    }

    private class AuthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) { writeResponse(exchange,405,"Method Not Allowed"); return; }
            Map<String,String> params = readForm(exchange);
            String username = params.get("username");
            String password = params.get("password");
            try {
                String token = userService.authenticate(username, password);
                writeResponse(exchange, 200, "{\"token\":" + (token==null?"null":"\""+token+"\"") + "}");
            } catch (RemoteException e) {
                writeResponse(exchange,500,"error");
            }
        }
    }

    private class GetUserHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String q = exchange.getRequestURI().getQuery();
            Map<String,String> qs = splitQuery(q);
            String username = qs.get("username");
            String token = qs.get("token");
            try {
                com.example.distributed.model.User u = userService.getUser(username, token);
                if (u == null) writeResponse(exchange,200,"null");
                else writeResponse(exchange,200,"{\"username\":\""+u.getUsername()+"\"}");
            } catch (RemoteException e) {
                writeResponse(exchange,500,"error");
            }
        }
    }

    private class NodesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                java.util.List<com.example.distributed.model.Nodo> nodes = nodoService.listNodes();
                StringBuilder sb = new StringBuilder();
                sb.append("[");
                boolean first=true;
                for (com.example.distributed.model.Nodo n: nodes) {
                    if (!first) sb.append(','); first=false;
                    sb.append('{').append("\"id\":\""+n.getId()+"\",\"host\":\""+n.getHost()+"\",\"port\":").append(n.getPort()).append('}');
                }
                sb.append("]");
                writeResponse(exchange,200,sb.toString());
            } catch (RemoteException e) { writeResponse(exchange,500,"error"); }
        }
    }

    private class RegisterNodeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) { writeResponse(exchange,405,"Method Not Allowed"); return; }
            Map<String,String> params = readForm(exchange);
            String id = params.get("id");
            String host = params.get("host");
            int port = Integer.parseInt(params.getOrDefault("port","1099"));
            try {
                nodoService.registerNode(new com.example.distributed.model.Nodo(id, host, port));
                writeResponse(exchange,200,"{\"ok\":true}");
            } catch (RemoteException e) { writeResponse(exchange,500,"error"); }
        }
    }

    private class StoreFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) { writeResponse(exchange,405,"Method Not Allowed"); return; }
            Map<String,String> params = readForm(exchange);
            String owner = params.get("owner");
            String token = params.get("token");
            String content = params.get("content");
            try {
                String id = archivoService.store(content == null ? new byte[0] : content.getBytes("UTF-8"), owner, token);
                writeResponse(exchange,200,"{\"id\":\""+id+"\"}");
            } catch (RemoteException e) { writeResponse(exchange,500,"error"); }
        }
    }

    private class ListFilesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String,String> qs = splitQuery(exchange.getRequestURI().getQuery());
            String owner = qs.get("owner");
            try {
                java.util.List<Archivo> list = archivoService.listFiles(owner, null);
                StringBuilder sb = new StringBuilder(); sb.append("[");
                boolean f=true;
                for (Archivo a: list){
                    if(!f) sb.append(",");
                    f=false;
                    sb.append("{\"id\":\"").append(a.getId()).append("\",\"owner\":\"").append(a.getOwner()).append("\",\"size\":").append(a.getSize()).append("}");
                }
                sb.append("]");
                writeResponse(exchange,200,sb.toString());
            } catch(Exception e){ writeResponse(exchange,500,"error"); }
        }
    }

    private class DownloadHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String,String> qs = splitQuery(exchange.getRequestURI().getQuery());
            String id = qs.get("id");
            try {
                byte[] data = archivoService.download(id, null);
                if (data == null) { writeResponse(exchange,404,"null"); return; }
                exchange.getResponseHeaders().set("Content-Type","application/octet-stream");
                exchange.sendResponseHeaders(200,data.length);
                try(OutputStream os=exchange.getResponseBody()){ os.write(data); }
            } catch(Exception e){ writeResponse(exchange,500,"error"); }
        }
    }

    private class DeleteHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if(!exchange.getRequestMethod().equalsIgnoreCase("POST")) { writeResponse(exchange,405,"Method Not Allowed"); return; }
            Map<String,String> params = readForm(exchange);
            String id = params.get("id");
            try { boolean ok = archivoService.delete(id, null); writeResponse(exchange,200,"{\"ok\":"+ok+"}"); } catch(Exception e){ writeResponse(exchange,500,"error"); }
        }
    }

    private class UpdateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if(!exchange.getRequestMethod().equalsIgnoreCase("POST")) { writeResponse(exchange,405,"Method Not Allowed"); return; }
            Map<String,String> params = readForm(exchange);
            String id = params.get("id");
            String content = params.get("content");
            try { boolean ok = archivoService.update(id, content==null?new byte[0]:content.getBytes("UTF-8"), null); writeResponse(exchange,200,"{\"ok\":"+ok+"}"); } catch(Exception e){ writeResponse(exchange,500,"error"); }
        }
    }

    private class BalanceHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                com.example.distributed.model.BalanceInfo info = balanceador.getLoad();
                StringBuilder sb = new StringBuilder(); sb.append('{');
                boolean first=true;
                for (Map.Entry<String,Integer> e: info.getLoadPerNode().entrySet()){
                    if(!first) sb.append(','); first=false;
                    sb.append('"').append(e.getKey()).append('"').append(':').append(e.getValue());
                }
                sb.append('}');
                writeResponse(exchange,200,sb.toString());
            } catch (RemoteException e) { writeResponse(exchange,500,"error"); }
        }
    }

    private Map<String,String> readForm(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), "UTF-8");
        Map<String,String> map = new HashMap<>();
        for (String kv: body.split("&")) {
            if (kv.isEmpty()) continue;
            String[] parts = kv.split("=",2);
            String k = java.net.URLDecoder.decode(parts[0], "UTF-8");
            String v = parts.length>1 ? java.net.URLDecoder.decode(parts[1], "UTF-8") : "";
            map.put(k,v);
        }
        return map;
    }

    private Map<String,String> splitQuery(String q) {
        Map<String,String> map = new HashMap<>();
        if (q == null) return map;
        for (String kv: q.split("&")) {
            String[] parts = kv.split("=",2);
            try { map.put(java.net.URLDecoder.decode(parts[0],"UTF-8"), parts.length>1?java.net.URLDecoder.decode(parts[1],"UTF-8"):""); } catch(Exception e){}
        }
        return map;
    }

    private void writeResponse(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
    }
}

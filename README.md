# Sistema Distribuido — Prototipo educativo en Java RMI

Este repositorio contiene un prototipo sencillo (educativo) de un sistema distribuido que gestiona usuarios, archivos y auditoría mediante servicios remotos (Java RMI) y un pequeño servidor HTTP integrado que sirve una UI de demostración.

## Resumen rápido
- Tecnologías: Java (JDK), Java RMI, java.net.HttpServer (embedded HTTP), HTML/JS para UI.
- Propósito: demostrar conceptos de diseño distribuido (servicios remotos, autenticación básica, operaciones CRUD sobre archivos, auditoría mínima) en un ejemplo que se puede correr localmente.

## Contenido del repositorio (resumen)
- `src/com/example/distributed/model/` — modelos serializables (Usuario/User, Archivo, Nodo, AuditEntry, BalanceInfo, ...).
- `src/com/example/distributed/api/` — interfaces remotas (UserService, ArchivoService, NodoService, ControladorSeguridad, BalanceadorCarga, AuditorService, ...).
- `src/com/example/distributed/impl/` — implementaciones en memoria, el servidor RMI (`Server`), un cliente demo (`Client`) y un servidor web integrado (`WebServer`).
- `web/` — UI estática: `index.html` y `app.js` (single-page simple para login y gestión de archivos).

## Cómo compilar y ejecutar (Windows PowerShell)
1. Abrir PowerShell en la carpeta raíz del repo (por ejemplo `C:\Futuro YO\Programación distribuida\Sistema Ditribuido\SistemaDistribuido`).

2. Compilar todo (ejemplo):
```powershell
# crea carpeta out si no existe y compila todos los .java
if (-Not (Test-Path out)) { New-Item -ItemType Directory out }
Get-ChildItem -Recurse -Filter "*.java" | ForEach-Object { $_.FullName } | %{ javac -d out $_ }
```

3. Ejecutar el servidor (mantenerlo en ejecución):
```powershell
java -cp out com.example.distributed.impl.Server
```

4. Abrir la UI en tu navegador: http://localhost:8080/

5. Opcional: ejecutar el cliente demo (en otra terminal) para ver llamadas de ejemplo:
```powershell
java -cp out com.example.distributed.impl.Client
```

## Endpoints HTTP expuestos por el `WebServer` (resumen)
- `GET  /` — sirve `web/index.html` y activos estáticos (`/app.js`).
- `POST /api/register` — crear usuario (form-urlencoded): username, password → responde JSON {"created":true|false}.
- `POST /api/auth` — autenticar: username, password → responde JSON {"token":"..."} o {"token":null}.
- `GET  /api/user?username=...&token=...` — obtener datos básicos del usuario (usa token para validar).
- `GET  /api/nodes` — lista nodos registrados.
- `POST /api/registerNode` — registra un nodo (id, host, port).
- `POST /api/storeFile` — guarda archivo: owner, token, content → devuelve JSON {"id":"..."}.
- `GET  /api/listFiles?owner=...` — lista metadatos de archivos del owner.
- `GET  /api/download?id=...` — descarga el contenido (application/octet-stream).
- `POST /api/updateFile` — actualizar: id, content, token → responde {"ok":true|false}.
- `POST /api/deleteFile` — eliminar: id, token → responde {"ok":true|false}.
- `GET  /api/balance` — obtiene carga por nodo (JSON objeto).

## Flujo típico (UI/demo)
1. El usuario se registra con `/api/register` (opcional si ya existe).
2. Inicia sesión con `/api/auth`. El backend devuelve un token (string) guardado en memoria por el `UserServiceImpl`.
3. El UI guarda temporalmente el token y lo envía como parámetro `token` en las llamadas que lo requieren (`/api/storeFile`, `/api/updateFile`, `/api/deleteFile`).
4. Operaciones CRUD de archivos (store/list/download/update/delete) interactúan con `ArchivoServiceImpl` que en este prototipo guarda los bytes en memoria.

## Comportamiento implementado y limitaciones actuales
- Persistencia: todo está en memoria (no hay almacenamiento persistente). Al reiniciar el servidor se pierden usuarios y archivos.
- Seguridad: se usa hashing SHA-256 para contraseñas y tokens aleatorios en memoria. No hay TLS, ni JWT con firma/expiración.
- Replicación: no implementada; este documento contiene una descripción conceptual de un esquema primario/backup con WAL como guía.
- Concurrencia: estructuras de datos concurrentes (`ConcurrentHashMap`, listas thread-safe) para evitar condiciones en este prototipo.

## Prueba rápida (comprobada localmente en este entorno)
- Registro: `POST /api/register` → {"created":true}
- Autenticación: `POST /api/auth` → {"token":"..."}
- Guardar archivo: `POST /api/storeFile` (owner, token, content) → {"id":"..."}
- Listar archivos: `GET /api/listFiles?owner=...` → lista de metadatos JSON

## Contacto y uso en clase
Este prototipo está pensado para demostraciones y trabajos prácticos en los que se quiera explicar los conceptos: servicios remotos, serialización, autenticación básica, y diseño de replicación. Para preguntas o mejoras proponlas en issues o haz un fork y abre un PR.

---
Fecha: 2025-10-21

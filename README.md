# 📡 Network Traffic Monitor

Herramienta de escritorio con interfaz gráfica para hacer **diagnósticos básicos de red** sobre un dominio o una dirección IP: resolver su DNS, comprobar si responde, hacer *ping*, buscar puertos comunes abiertos y trazar la ruta de los paquetes (*traceroute*).

Está desarrollada en **Java 11 con Swing** y se compila con **Maven**. Los resultados se muestran en una consola con estilo *terminal* (texto verde sobre fondo negro).

> ⚖️ **Uso responsable.** Usa esta herramienta únicamente sobre equipos, redes y servidores **que sean tuyos o para los que tengas autorización expresa**. Escanear puertos de sistemas ajenos sin permiso puede ser ilegal y violar las políticas de tu proveedor de internet.

---

## 🎬 Demostración

📺 **Video:** [Ver la demostración en YouTube](https://www.youtube.com/watch?v=bxmmo_TUVq4&t=12s)

## 📸 Captura de pantalla

<p align="center">
  <img src="https://github.com/user-attachments/assets/785cd3c1-9fbb-47da-9db7-8214393291d8" width="850" alt="Network Traffic Monitor en ejecución">
</p>

La ventana (1000 × 750 px) tiene dos zonas:

| Zona | Qué muestra |
|------|-------------|
| **Barra superior** | Un campo **🎯 Target (URL/IP)** (por defecto `google.com`), los tres botones de acción y una etiqueta de estado. |
| **Consola de resultados** | Área de texto de solo lectura, con fondo negro y letras verdes, donde se va escribiendo la salida de cada análisis. Se desplaza sola hacia el final conforme llegan resultados. |

### Los tres botones

| Botón | Qué hace |
|-------|----------|
| **🔍 Resolver IP Real** | Consulta el DNS del objetivo y lista **todas las direcciones IP** asociadas con su nombre de host. Después hace una prueba de conectividad (timeout de 3 s) e informa `✅ ONLINE` u `❌ OFFLINE`. La etiqueta de estado muestra la IP resuelta. |
| **📡 Escanear Puertos + Ping** | Ejecuta `ping` (4 paquetes) y luego prueba una conexión TCP a **13 puertos comunes**. Solo reporta los que están **abiertos** (`✅ 443 ABIERTO`). |
| **🗺️ Traceroute** | Ejecuta `tracert` con un máximo de 15 saltos y 1 s de espera por salto, mostrando cada línea en la consola con el prefijo `TRACEROUTE:`. |

### Puertos que revisa el escaneo

| Puerto | Servicio habitual |
|:------:|-------------------|
| 21 | FTP |
| 22 | SSH |
| 23 | Telnet |
| 25 | SMTP |
| 53 | DNS |
| 80 | HTTP |
| 443 | HTTPS |
| 8080 | HTTP alterno |
| 8443 | HTTPS alterno |
| 3389 | Escritorio remoto (RDP) |
| 5432 | PostgreSQL |
| 3306 | MySQL |
| 1433 | SQL Server |

---

## ✨ Características

- 🌐 **Acepta URL o IP:** si escribes una dirección completa (por ejemplo `https://ejemplo.com/ruta`), extrae automáticamente el nombre de host.
- 🧵 **No congela la ventana:** cada análisis se ejecuta en un hilo aparte y los resultados llegan en tiempo real.
- ⏱️ **Tiempos de espera acotados:** 3 s para la prueba de conectividad y 1.5 s por puerto.
- 📜 **Consola con auto-desplazamiento** que conserva el historial de todos los análisis de la sesión, separados por líneas de `=`.
- 🪟 **Aspecto nativo:** usa el *Look & Feel* del sistema operativo.

---

## 🧰 Tecnologías

| Tecnología | Uso |
|------------|-----|
| Java 11 | Lenguaje y plataforma |
| Swing / AWT | Interfaz gráfica |
| `java.net` | Resolución DNS, prueba de conectividad y conexiones TCP |
| `ProcessBuilder` | Ejecución de `ping` y `tracert` del sistema |
| `ExecutorService` | Ejecución de las tareas en segundo plano |
| Maven | Compilación y empaquetado (con *Shade Plugin* para generar un JAR ejecutable) |

---

## 📁 Estructura del proyecto

```
Networck-Traffic-Monitor/
├── README.md
└── NetworkTrafficMonitor/
    ├── pom.xml                                   # Configuración de Maven
    └── src/main/java/com/hackerai/
        └── NetworkTrafficMonitor.java            # Aplicación completa (interfaz + lógica)
```

---

## ▶️ Cómo ejecutarlo

### Requisitos

- **Windows** (los botones de *ping* y *traceroute* usan los comandos `ping -n` y `tracert` de Windows).
- [JDK 11](https://adoptium.net/) o superior.
- [Maven](https://maven.apache.org/) 3.6 o superior.

### Pasos

1. Clona el repositorio:
   ```bash
   git clone https://github.com/Aldair-Desarrollador-de-Software/Networck-Traffic-Monitor.git
   cd Networck-Traffic-Monitor/NetworkTrafficMonitor
   ```
2. Compila y genera el JAR ejecutable:
   ```bash
   mvn clean package
   ```
3. Ejecútalo:
   ```bash
   java -jar target/NetworkTrafficMonitor-1.0-SNAPSHOT.jar
   ```

También puedes lanzarlo directamente sin empaquetar:

```bash
mvn compile exec:java -Dexec.mainClass=com.hackerai.NetworkTrafficMonitor
```

### Cómo usarlo

1. Escribe un dominio, una IP o una URL en el campo **Target**.
2. Pulsa el botón del análisis que quieras.
3. Observa los resultados en la consola. Las tareas se ejecutan **una por una** (si pulsas varios botones seguidos, se encolan).

---

## ⚠️ Limitaciones conocidas

- 🪟 **Solo Windows** para *ping* y *traceroute*. En Linux o macOS, esos dos análisis fallan porque los comandos y sus opciones son distintos (`ping -c`, `traceroute`).
- 📛 **Pese a su nombre, no captura tráfico de red.** Hace diagnósticos activos (DNS, ping, puertos, traceroute), pero no monitorea paquetes en vivo. El proyecto declara la librería *Pcap4J* en el `pom.xml`, pero el código todavía no la utiliza.
- ⌨️ La etiqueta inicial dice *"F6 para ejecutar"*, pero ese atajo **aún no está implementado**.
- 🏷️ El título de la ventana indica *v2.0*, mientras que la versión de Maven es `1.0-SNAPSHOT`.
- 🐢 El escaneo de puertos es **secuencial** (uno por uno), por lo que puede tardar hasta unos 20 segundos si todos los puertos están filtrados.
- 🔒 El texto del campo se divide por espacios para ejecutar `ping` y `tracert`; conviene escribir únicamente un nombre de host o una IP.

---

## 🚀 Ideas para mejorar

- **Captura real de paquetes** con Pcap4J (que requiere [Npcap](https://npcap.com/) en Windows) para dar sentido al nombre del proyecto: tráfico entrante y saliente, protocolos y conexiones activas.
- Compatibilidad con **Linux y macOS** detectando el sistema operativo.
- Escaneo de puertos **concurrente** y con rangos personalizados.
- Detección del servicio y la versión de cada puerto abierto.
- Botón para **guardar o exportar** los resultados a un archivo.
- Botón para **cancelar** un análisis en curso.
- Implementar el atajo **F6**.
- Gráficas de latencia en tiempo real.
- Historial de objetivos consultados.

---

## 📄 Licencia

Proyecto con fines educativos. Agrega aquí la licencia de tu preferencia (por ejemplo, MIT).

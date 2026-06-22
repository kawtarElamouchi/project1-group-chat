# Group Chat Application
### Mini Project 1 — Advanced Distributed Programming Paradigms

A real-time group chat system built with Java TCP Sockets and JavaFX.

---

## Features

| Feature | Details |
|---|---|
| Multiple clients | Thread-per-connection model |
| Username authentication | Required before chatting |
| Read-Only Mode | Blank username → cannot send messages |
| `allUsers` command | Lists all connected users (private reply) |
| `bye` / `end` command | Graceful disconnect |
| Timestamped messages | Format: `[HH:mm:ss] username: message` |
| Server user list | Live ListView with random color per user |
| Server log | Real-time activity log |
| Config file | `config.properties` for IP & port |
| MVC separation | Model has zero JavaFX imports |

---

## Project Structure

```
Project1/
├── config.properties          ← shared network config
│
├── TCPServer/
│   ├── pom.xml
│   └── src/main/
│       ├── java/server/
│       │   ├── TCPServer.java         ← Model: accepts connections, broadcasts
│       │   ├── ClientHandler.java     ← Model: one thread per client
│       │   ├── ServerController.java  ← View: JavaFX controller
│       │   └── ServerApp.java         ← JavaFX entry point
│       └── resources/
│           ├── server.fxml
│           ├── server.css
│           └── config.properties
│
└── TCPClient/
    ├── pom.xml
    └── src/main/
        ├── java/client/
        │   ├── ChatClient.java        ← Model: TCP socket, send/receive
        │   ├── ConfigLoader.java      ← Model: reads config.properties
        │   ├── ClientController.java  ← View: JavaFX controller
        │   └── ClientApp.java         ← JavaFX entry point
        └── resources/
            ├── client.fxml
            ├── client.css
            └── config.properties
```

---

## How to Run

### Prerequisites
- JDK 21 or later
- Maven 3.8+
- JavaFX 21 (handled by Maven)

### Implemented Requirements
## Implemented Requirements

Multiple simultaneous client connections

Username authentication

Read-Only Mode

Real-time group messaging

allUsers command

bye/end disconnection

Online status indicator

Server-side user monitoring

Random color assignment for connected users

Runtime configuration via config.properties

Separation of Concerns (Model–View Decoupling)

Thread-per-connection TCP architecture

### 1. Start the Server

```bash
cd TCPServer
mvn javafx:run
```

Or via command line:
```bash
java -jar target/TCPServer-1.0.jar
```

### 2. Start the Client(s)

```bash
cd TCPClient
mvn javafx:run
```

Or with arguments:
```bash
java -jar target/TCPClient-1.0.jar localhost 3000
```

Open multiple client windows to simulate group chat.

---

## Commands

| Command | Effect |
|---|---|
| `allUsers` | Server returns list of all connected users (private) |
| `bye` or `end` | Disconnect from server |

---

## Configuration

Edit `config.properties` to change server address/port without recompiling:

```properties
server.ip=localhost
server.port=3000
```

---

## Architecture

### Class Diagram (simplified)

The project includes the full UML design in a single file:

[Download UML Diagrams](Class diagram and Deployment Diagram.drawio.pdf)

- Page 1: Class Diagram  
- Page 2: Deployment Diagram 

---

## Technology Stack

- Language: Java 17
- Network: Java Sockets (TCP) — thread-per-connection
- GUI: JavaFX 21 (FXML + CSS)
- Build: Apache Maven
- IDE: IntelliJ IDEA
## Separation of Concerns

The application follows a Model–View architecture:

### Model
- TCPServer
- ClientHandler
- ChatClient
- ConfigLoader

### View / Controller
- ServerController
- ClientController
- ServerApp
- ClientApp

The networking layer contains no JavaFX dependencies, allowing the communication logic to operate independently from the graphical interface.

## Main Java Networking APIs Used

- ServerSocket
- Socket
- BufferedReader
- PrintWriter
- Thread
# Postbox Mail System

[![Java tests](https://github.com/Frero0/postbox-mail-system/actions/workflows/tests.yml/badge.svg)](https://github.com/Frero0/postbox-mail-system/actions/workflows/tests.yml)

University project developed for the **Programming III (Network Programming)** course at the University of Turin during the third year of the Computer Science degree.

Postbox is a local client-server mail simulator written in Java. It combines two independent JavaFX desktop applications: a mail client for composing and managing messages, and a concurrent server that validates requests, stores inboxes and delivers updates through TCP sockets.

## Project overview

The application reproduces the main operations of a small email service:

- login with one of the addresses registered on the server;
- send one message to one or more recipients;
- receive messages while online or retrieve them after reconnecting;
- browse received and sent mail;
- reply, reply to all and forward a message;
- delete received messages from both the client and server;
- preserve local client sessions and inboxes between launches;
- generate an automatic delivery-failure message for unknown recipients;
- report connection state and server activity in the graphical interfaces.

No external mail provider is contacted. The complete simulation runs locally on `127.0.0.1` and uses a small set of demonstration accounts.

## Architecture

```text
JavaFX client
    │
    ├── login, logout and inbox update ── TCP 12349
    ├── outgoing messages ─────────────── TCP 12345
    ├── message deletion ──────────────── TCP 12380
    ├── connection checks ─────────────── TCP 12350
    │
    └── callback listener ◄────────────── server delivery
                                              │
                                      concurrent queues
                                              │
                                      JSON inbox storage
```

The server separates network requests from message processing. Login, reception, deletion and ping services run independently, while two blocking queues connect the validation and delivery stages. Short-lived socket requests are handled with Java virtual threads. Shared session data uses concurrent collections, and per-inbox read/write locks protect persistent JSON files.

Each message has a stable UUID. This allows duplicate delivery to be rejected and deletion to target the correct message even when two emails contain the same text. Inbox updates are based on timestamps, while file replacement is performed atomically whenever the platform supports it.

## Graphical interfaces

The client provides:

- a login screen with server-availability feedback;
- separate received and sent views;
- a message composer with recipient and subject validation;
- HTML message rendering;
- reply, reply-all, forward and delete actions;
- empty states, message counts and connection status.

The server dashboard displays registered addresses, currently connected users and a live event console. Both interfaces are defined with JavaFX FXML and CSS and use logical system fonts, so they run on Windows, macOS and Linux.

## Repository structure

```text
.
├── client/
│   ├── src/main/java/       Client models, controllers and network services
│   ├── src/main/resources/  FXML views, CSS and SVG icons
│   └── src/test/java/       Client unit tests
├── server/
│   ├── data/
│   │   └── availablemail.json  Registered demonstration addresses
│   ├── src/main/java/       Server services, queues and persistence
│   ├── src/main/resources/  Server dashboard resources
│   └── src/test/java/       Server unit and persistence tests
├── .github/workflows/       Automatic Maven test workflow
├── pom.xml                  Multi-module Maven build
└── README.md
```

Runtime inboxes, serialized sessions, logs, Maven targets and editor settings are excluded from version control.

## Requirements

- JDK 21
- an internet connection during the first build, so Maven can download JavaFX and the other dependencies

The Maven Wrapper is included, so a separate Maven installation is not required. JavaFX dependencies are resolved for the current operating system.

## Build and test the project

Clone the repository and enter its directory:

```bash
git clone https://github.com/Frero0/postbox-mail-system.git
cd postbox-mail-system
```

Compile both applications and run the complete test suite:

```bash
./mvnw clean test
```

On Windows Command Prompt, use `mvnw.cmd clean test` instead.

## Run the application

The server must be started before the client. Open two terminals at the repository root.

In the first terminal:

```bash
cd server
../mvnw javafx:run
```

In the second terminal:

```bash
cd client
../mvnw javafx:run
```

On Windows, replace `../mvnw` with `..\mvnw.cmd`.

The client opens on the login screen. Enter one of the registered demonstration addresses; no password is required:

```text
alice@postbox.local
bob@postbox.local
carol@postbox.local
david@postbox.local
federico@postbox.local
```

After login, select **Compose**, enter one or more comma-separated recipients, add a subject and write the message. Sending to the current account is the quickest way to observe the complete send-and-receive cycle with one client. To test communication between users, start a second client instance and log in with another address.

Messages sent to an offline registered user are stored by the server and delivered after that user logs in. A message addressed to an unregistered user produces a mailer-daemon notification in the sender's inbox.

Close the application windows to stop each process cleanly. The server creates its inbox files under `server/data/inbox/`, while the client stores its local session under `client/session/` and cached mail under `client/inbox/`.

## Tests

The project contains 12 automated tests based on JUnit 5. They verify:

- email-address validation;
- message identity and copy semantics;
- inbox ordering and duplicate prevention;
- queue capacity and FIFO behavior;
- server-side normalization and recipient deduplication;
- rejection of malformed messages;
- JSON persistence, chronological loading and UUID-based deletion;
- loading of the registered demonstration accounts.

Run all tests from the repository root:

```bash
./mvnw clean test
```

Run one module only with:

```bash
./mvnw -pl client test
./mvnw -pl server test
```

The same suite runs automatically on GitHub Actions after every push to `main` and for every pull request.

## Network protocol

The protocol is intentionally compact and belongs to the educational scope of the project. Control requests use line-based commands, while mail payloads use JSON.

| Service | Port | Purpose |
| --- | ---: | --- |
| Login and updates | `12349` | Registers clients, logs them out and requests stored mail. |
| Mail reception | `12345` | Accepts and validates JSON messages. |
| Mail deletion | `12380` | Removes a received message by UUID. |
| Ping | `12350` | Reports whether the server is reachable. |
| Client callback | dynamic | Receives live messages from the server. |

Successful write operations return `OK`; invalid requests return an explanatory `ERROR` response.

## Design scope

Postbox is an educational network-programming project rather than a production email service. It deliberately uses a local trusted environment and a custom socket protocol to make concurrency, callbacks, queues, persistence and failure handling directly observable.

It does not provide authentication, encryption, SMTP/IMAP compatibility, attachments, remote deployment or protection against hostile clients. The registered accounts are demonstration identities and do not represent real email addresses.

## Academic context

This repository documents the client-server mail system developed by Federico Santorsola for the University of Turin course *Programming III (Network Programming)*. The project applies the course topics through a complete desktop simulation: TCP communication, concurrent services, shared queues, client callbacks, persistent state and graphical event monitoring.

The codebase has been organized so that the original academic work can be built, tested and explored independently on the main desktop operating systems.

No project-wide open-source license has been selected for the source code.

## Author

Federico Santorsola

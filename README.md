# Redis-lite (Java)

A lightweight Redis-inspired in-memory key-value store implemented in Java.
Runs as a TCP server and supports multiple concurrent clients (one thread per client).

## What this project demonstrates
- TCP networking and protocol parsing
- Thread-safe shared state using concurrent data structures
- Time-based key expiration (TTL) semantics
- Basic server architecture and concurrency trade-offs

## Features
- In-memory storage (RAM)
- Concurrent clients (one thread per connection)
- Commands:
  - `SET key value [EX seconds]`
  - `GET key`
  - `DEL key`
  - `EXPIRE key seconds`
  - `TTL key`

### TTL behavior
- `TTL` returns `-2` if the key does not exist (or is expired)
- `TTL` returns `-1` if the key exists but has no expiry
- Otherwise returns seconds remaining (floor)

## Run

### Requirements
- Java 17+

### Start the server

```bash
# Windows (PowerShell)
.\gradlew.bat run

# macOS/Linux
./gradlew run

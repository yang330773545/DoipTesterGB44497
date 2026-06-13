# AGENTS.md

## Project Overview

Java 8 Maven project implementing a DoIP (Diagnostics over IP) tester for GB44497 (Chinese automotive diagnostic standard). Connects to vehicle gateways via UDP for vehicle discovery and TCP for UDS (Unified Diagnostic Services) communication.

## Build & Run

```bash
mvn clean compile          # Compile
mvn package                # Build JAR
mvn exec:java -Dexec.mainClass="com.renyizhi.Main"  # Run (requires vehicle IP)
```

No tests exist yet. `src/test/` is empty.

## Architecture

```
com.renyizhi
├── Main.java                    # Entry point - hardcodes target IPs
├── gb44497/
│   ├── GB44497.java             # Core flow: UDP discovery → TCP connect → UDS
│   ├── GB44497UDS.java          # Abstract UDS handler (template method pattern)
│   └── DuvonnGB44497UDS.java    # Duvonn brand implementation
├── doip/message/
│   ├── Message.java             # Abstract DoIP frame (8-byte header + payload)
│   ├── MessageFactory.java      # Registry-based message parser
│   └── [UDP/TCP message types]  # 16 message implementations
└── common/
    └── ByteUtils.java           # Byte/hex conversion utilities
```

## Key Quirks

- **Hardcoded IPs in Main.java**: `192.168.1.108:13400` (tester) and `192.168.1.102:13400` (gateway). Modify for your network.
- **Java 8 only**: `maven.compiler.source=8`, no var or modern features.
- **No error recovery**: Multiple TODOs in code for retry/validation logic.
- **BlockingQueue-based**: Receiver threads feed data into `GB44497UDS.receiverDataQueue` (capacity 500).
- **Chinese comments**: Codebase uses Chinese for documentation.

## DoIP Protocol Flow

1. UDP broadcast → receive `VehicleAnnouncementMessage` (get VIN)
2. TCP connect → send `RoutingActivationRequest` → get tester/entity addresses
3. UDS: `10 03` (enter extended mode) → security access → file transfer → exit

## Development Notes

- All DoIP messages extend `Message`, register in `MessageFactory.MESSAGE_REGISTRY`
- New message types: add enum to `EHeaderPayloadType`, implement `Message` subclass, register in factory
- `GB44497UDS` subclasses must implement: `securityCheck()`, `integratedJSONRetrieval()`, `analysisJSONFile()`, `videoFileRetrieval()`

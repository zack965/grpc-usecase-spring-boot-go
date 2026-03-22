# gRPC Microservices — Order & Shipping

## What is gRPC?

gRPC (Google Remote Procedure Call) is a high-performance, open-source framework that allows services written in different languages to call each other's functions directly over the network, as if they were local function calls.

### How it works

Instead of sending plain text like REST/JSON, gRPC uses **Protocol Buffers (protobuf)** — a binary serialization format. You define your service contract once in a `.proto` file, and gRPC generates type-safe client and server code in any supported language (Java, Go, Python, etc.).

```
Client                        Server
  │                             │
  │  gRPC call (binary/HTTP2)   │
  │ ─────────────────────────►  │
  │                             │  executes function
  │  response (binary/HTTP2)    │
  │ ◄─────────────────────────  │
```

### Why gRPC over REST?

| Feature | REST/JSON | gRPC/Protobuf |
|---|---|---|
| Serialization | Text (verbose) | Binary (compact, fast) |
| Contract | Optional (OpenAPI) | Mandatory `.proto` file |
| Code generation | Optional | Built-in |
| Transport | HTTP/1.1 | HTTP/2 (multiplexed) |
| Cross-language | Manual mapping | Auto-generated stubs |

### Key concepts

- **`.proto` file** — the single source of truth. Defines messages and service methods.
- **Stub** — generated code the client uses to make calls. Looks like a local function call.
- **Server implementation** — generated interface the server must implement.
- **Channel** — the connection between client and server (address + port).

---

## Project Overview

This project demonstrates gRPC communication between two microservices:

- **Order Service** — Spring Boot (Java), acts as the **gRPC client**
- **Shipping Service** — Go, acts as the **gRPC server**

### Flow

```
HTTP Request (REST)
      │
      ▼
Order Service (Spring Boot — port 9090)
      │
      │  gRPC: GetShippingOptions(country)
      ▼
Shipping Service (Go — port 50051)
      │
      │  returns: list of shipping companies
      ▼
Order Service saves the order with available companies
```

Before saving an order, the Order Service calls the Shipping Service via gRPC to retrieve available shipping companies for the given country. The Shipping Service is a mock that returns generated company names based on the requested country.

---

## Project Structure

```
gRPC/
├── proto/
│   └── shipping.proto              # Shared service contract
├── order-service-spring/           # gRPC client (Spring Boot)
│   └── src/main/
│       ├── java/com/grpc/order_service_spring/
│       └── proto/shipping.proto    # Copy of proto for Maven code generation
└── shipping-service-go/            # gRPC server (Go)
    └── shipping-service-go/shippingpb/
        ├── shipping.pb.go          # Generated message types
        └── shipping_grpc.pb.go     # Generated service interface
```

---

## Proto Contract

Defined in `proto/shipping.proto`:

```protobuf
service ShippingService {
  rpc GetShippingOptions (ShippingRequest) returns (ShippingResponse);
}

message ShippingRequest {
  string country = 1;
}

message ShippingResponse {
  repeated string companies = 1;
}
```

---

## Setup & Running

### Prerequisites

- Java 25, Maven
- Go 1.26+
- `protoc` with `protoc-gen-go` and `protoc-gen-go-grpc` plugins

### 1. Generate Go stubs (from repo root)

```bash
# Install protoc plugins (once)
go install google.golang.org/protobuf/cmd/protoc-gen-go@latest
go install google.golang.org/grpc/cmd/protoc-gen-go-grpc@latest

# Generate from: /home/zack/Documents/gRPC
protoc \
  --go_out=shipping-service-go \
  --go-grpc_out=shipping-service-go \
  --proto_path=proto \
  proto/shipping.proto
```

### 2. Generate Java stubs

```bash
# Copy proto then generate — from: /home/zack/Documents/gRPC
cp proto/shipping.proto order-service-spring/src/main/proto/shipping.proto

# From: /home/zack/Documents/gRPC/order-service-spring
./mvnw generate-sources
```

> **IntelliJ users:** after generating, reload the Maven project so IntelliJ picks up `target/generated-sources/protobuf` as a source root. Adding `build-helper-maven-plugin` to `pom.xml` makes this permanent.

### 3. Start the Shipping Service (Go — gRPC server)

```bash
# From: /home/zack/Documents/gRPC/shipping-service-go
go run main.go
# Listening on :50051
```

### 4. Start the Order Service (Spring Boot — gRPC client)

```bash
# From: /home/zack/Documents/gRPC/order-service-spring
./mvnw spring-boot:run
# Listening on :9090
```

---

## Testing

With both services running:

```bash
curl "http://localhost:9090/orders/shipping?country=Germany"
# ["Germany - FastShip", "Germany - QuickDeliver", "Germany - ExpressPost"]
```

---

## Configuration

### Order Service (`application.properties`)

```properties
server.port=9090
spring.grpc.client.channels.shipping.address=static://localhost:50051
```

The channel name `shipping` maps to the `@Bean` that creates the `ShippingServiceGrpc.ShippingServiceBlockingStub`.

### Shipping Service

Listens on port `50051` (gRPC default). No external configuration file — port is hardcoded in `main.go`.

---

## Dependencies

### Order Service (Java)

| Dependency | Version | Purpose |
|---|---|---|
| `spring-boot-starter-webmvc` | 4.0.4 | REST endpoints |
| `spring-grpc-client-spring-boot-starter` | 1.0.2 | gRPC client auto-configuration |
| `grpc-services` | 1.77.1 | gRPC core |
| `protobuf-maven-plugin` (ascopes) | 4.0.3 | Java stub generation from proto |

### Shipping Service (Go)

| Module | Version | Purpose |
|---|---|---|
| `google.golang.org/grpc` | 1.79.3 | gRPC runtime |
| `google.golang.org/protobuf` | 1.36.11 | Protobuf runtime |

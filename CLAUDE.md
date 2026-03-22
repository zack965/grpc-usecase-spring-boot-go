# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Two-service gRPC system demonstrating inter-service communication between Java/Spring Boot and Go:

- **Order Service** (Spring Boot, port 9090) — receives order requests, queries the Shipping Service via gRPC before saving orders
- **Shipping Service** (Go) — gRPC server implementing `GetAvailableCompanies(country)` → returns mock shipping company names

The shared proto contract is at `proto/shipping.proto`.

## Commands

### Order Service (Spring Boot)

```bash
cd order-service-spring

./mvnw spring-boot:run          # Run
./mvnw clean package            # Build JAR
./mvnw test                     # Run all tests
./mvnw generate-sources         # Regenerate gRPC stubs from proto
```

### Shipping Service (Go)

```bash
cd shipping-service-go

go run main.go      # Run
go build            # Build binary
go test ./...       # Run all tests
go fmt ./...        # Format
go vet ./...        # Lint
```

## Architecture

### Proto Contract

`proto/shipping.proto` defines the single service:

```protobuf
service ShippingService {
  rpc GetAvailableCompanies (ShippingRequest) returns (ShippingResponse);
}
// ShippingRequest { string country }
// ShippingResponse { repeated string companies }
```

### Code Generation

- **Java:** The `protobuf-maven-plugin` in `pom.xml` auto-generates stubs into `com.example.order.grpc` during `mvn generate-sources` (runs as part of build). Stubs land in `target/generated-sources/`.
- **Go:** Stubs must be generated manually with `protoc`. The generated Go files should live in `shipping-service-go/` (or a subdirectory).

### Service Roles

- Order Service acts as a **gRPC client** — it calls `ShippingService.GetAvailableCompanies` before persisting an order.
- Shipping Service acts as a **gRPC server** — mock implementation returns `[countryName + fakerName]` pairs.

### Key Config

- Order Service port: `server.port=9090` (`application.properties`)
- gRPC dependency versions: gRPC 1.77.1, Protobuf 4.33.4 (Java); gRPC 1.79.3, Protobuf 1.36.11 (Go)

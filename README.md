# Custom HTTP Audit Starter

A Spring Boot 3 starter for HTTP request auditing in microservices environments with Java 21.

## Overview

This starter automatically injects a filter that logs structured audit information for each HTTP request, including:
- Service name
- Request path and method
- Response time
- Optional headers

It uses Mapped Diagnostic Context (MDC) for enhanced observability in distributed systems.

## Modern Java Features

This starter leverages modern Java 21+ features for clean, maintainable code:

- **Java Records**: Immutable configuration with `AuditProperties` and data transfer objects
- **Text Blocks**: Multi-line string templates for audit log formatting
- **Var Keyword**: Local variable type inference for cleaner code
- **Pattern Matching**: Enhanced null-safety and type checking
- **Modern Testing**: JUnit 5 with comprehensive test coverage

## Installation

Add the dependency to your Spring Boot project:

```xml
<dependency>
    <groupId>com.company</groupId>
    <artifactId>custom-http-audit-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

## Configuration

The starter works out-of-the-box with default settings. Customize via `application.yml`:

```yaml
company:
  audit:
    enabled: true
    service-name: "my-service"
    include-headers: false
```

### Properties

- `company.audit.enabled` (boolean, default: true): Enable/disable auditing
- `company.audit.service-name` (string, default: "unknown"): Service name for logs
- `company.audit.include-headers` (boolean, default: false): Include User-Agent in logs

## Usage

Once added, all HTTP requests will generate audit logs like:

```
2024-11-28 06:08:27 INFO  AUDIT | Service: my-service | Path: /api/users | Method: GET | Time: 150ms | User-Agent: N/A
```

With MDC context for observability tools.

## Architecture

- **custom-http-audit-core**: Core filter logic, reusable outside Spring
- **custom-http-audit-autoconfigure**: Spring Boot auto-configuration
- **custom-http-audit-starter**: Convenience module with all dependencies

## Prerequisites

- Java 21+
- Maven 3.6+ (or use Maven Wrapper)

### Installing Maven

If you get "'mvn' is not recognized as an internal or external command", you need to install Maven:

1. Download from [maven.apache.org](https://maven.apache.org/download.cgi)
2. Extract and add `bin` directory to your PATH
3. Verify with `mvn -v`

Alternatively, generate Maven Wrapper in the project:

```bash
mvn wrapper:wrapper
```

Then use `./mvnw` (Unix) or `mvnw.cmd` (Windows) instead of `mvn`.



```bash
mvn clean install
```

## Testing

Run the unit tests:

```bash
mvn test
```

The starter includes unit tests for core functionality. Integration tests should be written in projects that use the starter.

## Production Ready

✅ **Build Status**: All tests pass  
✅ **Architecture**: Multi-module Maven structure  
✅ **Configuration**: Externalized properties  
✅ **Observability**: MDC context support  
✅ **Performance**: Lightweight filter implementation

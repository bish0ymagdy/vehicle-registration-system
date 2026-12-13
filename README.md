# Vehicle Registration System

A Java backend for managing vehicle owners, vehicles, licenses, inspections and traffic fines, built with Spring Boot and Jakarta Persistence.

## Features

- **Users and roles:** user accounts with unique email and national ID, linked to one or more roles
- **Vehicles:** registration by VIN and plate number, each with one owner
- **Licenses:** issue and expiry dates with a status for each vehicle
- **Inspections:** pass or fail results, inspector name and notes
- **Fines:** amounts, reasons and payment status, linked to a vehicle and a user
- **Request validation:** input rules declared with Jakarta Bean Validation

## Tech Stack

- Java
- Spring Boot
- Spring Security with JWT (`UserDetails`, role-based authorities)
- Jakarta Persistence (JPA) with Hibernate
- MySQL
- Jakarta Bean Validation
- Lombok
- JSpecify

## Domain Model

```mermaid
erDiagram
    USER }o--o{ ROLE : has
    USER ||--o{ VEHICLE : owns
    USER ||--o{ FINE : receives
    VEHICLE ||--o| LICENSE : holds
    VEHICLE ||--o{ INSPECTION : undergoes
    VEHICLE ||--o{ FINE : incurs
```

| Entity | Table | Key fields |
|---|---|---|
| `User` | `users` | `email` (unique), `nationalId` (unique), `password`, `enabled` |
| `Role` | `roles` | `name` (unique) |
| `Vehicle` | `vehicles` | `vin` (unique), `plateNumber` (unique), `make`, `model`, `manufactureYear`, `color` |
| `License` | `licenses` | `licenseNumber` (unique), `issueDate`, `expiryDate`, `status` |
| `Inspection` | `inspections` | `inspectionDate`, `result`, `inspectorName`, `notes` |
| `Fine` | `fines` | `amount`, `reason`, `status`, `issuedAt` |

Users and roles are joined through the `user_roles` table. Each vehicle can have at most one license record.

### Status values

| Type | Values |
|---|---|
| `LicenseStatus` | `ACTIVE`, `EXPIRED`, `SUSPENDED`, `REVOKED` |
| `InspectionResult` | `PASSED`, `FAILED` |
| `FineStatus` | `PENDING`, `PAID`, `DISPUTED` |

## Authentication

Users sign in with their email and password. The authentication response contains:

| Field | Description |
|---|---|
| `accessToken` | JWT for the signed-in user |
| `tokenType` | How to send the token, `Bearer` (`Authorization: Bearer <accessToken>`) |
| `user` | The user's profile and roles |

## Request Reference

### Register a user (`UserRegistrationRequest`)

| Field | Required | Rules |
|---|---|---|
| `firstName` | Yes | 2 to 50 characters |
| `lastName` | Yes | 2 to 50 characters |
| `email` | Yes | Valid email address |
| `password` | Yes | 8 to 100 characters |
| `nationalId` | Yes | Exactly 16 characters |
| `phoneNumber` | Yes | 11 to 15 characters |

```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@example.com",
  "password": "change-me-123",
  "nationalId": "1234567890123456",
  "phoneNumber": "01000000000"
}
```

### Log in (`UserLoginRequest`)

| Field | Required | Rules |
|---|---|---|
| `email` | Yes | Valid email address |
| `password` | Yes | Not blank |

### Update a user (`UserUpdateRequest`)

All fields are optional: `firstName` and `lastName` (2 to 50 characters), `email` (valid address), `phoneNumber` (11 to 15 characters).

### Vehicle (`VehicleRequest`)

| Field | Required | Rules |
|---|---|---|
| `vin` | Yes | Exactly 17 characters |
| `plateNumber` | No | Up to 20 characters |
| `make` | Yes | Up to 50 characters |
| `model` | Yes | Up to 50 characters |
| `manufactureYear` | Yes | Positive number |
| `color` | Yes | Up to 30 characters |
| `ownerId` | Yes | ID of the owning user |

### License (`LicenseRequest`)

| Field | Required | Rules |
|---|---|---|
| `licenseNumber` | Yes | Up to 50 characters |
| `issueDate` | Yes | Date (`YYYY-MM-DD`) |
| `expiryDate` | Yes | Future date |
| `vehicleId` | Yes | ID of the vehicle |

### Inspection (`InspectionRequest`)

| Field | Required | Rules |
|---|---|---|
| `inspectionDate` | Yes | Today or in the past |
| `result` | Yes | `PASSED` or `FAILED` |
| `notes` | No | Free text |
| `inspectorName` | No | Up to 100 characters |
| `vehicleId` | Yes | ID of the vehicle |

### Fine (`FineRequest`)

| Field | Required | Rules |
|---|---|---|
| `amount` | Yes | At least 0.01 |
| `reason` | Yes | Up to 255 characters |
| `status` | Yes | `PENDING`, `PAID` or `DISPUTED` |
| `issuedAt` | Yes | Date and time (`YYYY-MM-DDTHH:mm:ss`) |
| `vehicleId` | Yes | ID of the vehicle |
| `userId` | Yes | ID of the fined user |

## Project Structure

```
src/main
├── java/com/vehicle/licensing
│   ├── Config
│   │   └── security
│   ├── controller
│   ├── dto                  # Request and response objects
│   ├── exception
│   ├── helpers              # Methods that a used frecuantly
│   ├── mapper
│   ├── model                # JPA entities
│   │   └── security
│   ├── repo                 # Repositories
│   ├── security             # JwtAuthFilter, JwtTokenHandler
│   ├── service
│   └── VehicleRegistrationSystemApplication.java
└── resources
    ├── application.properties
    └── data.sql
```

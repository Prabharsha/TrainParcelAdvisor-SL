# Database Schema Documentation - SLR Parcel Web Backend

## Overview
This document describes the database schema and entity structure for the SLR (Sri Lanka Railway) Parcel Web Backend application. The application uses MySQL database with JPA/Hibernate for ORM and follows a Spring Boot architecture.

**Database**: MySQL  
**Schema Name**: `slr_web`  
**ORM**: JPA/Hibernate  
**Java Version**: 21  
**Spring Boot Version**: 3.3.4

---

## Base Entity

### BaseEntity (Abstract)
All entities inherit from this base entity which provides audit fields.

| Field | Type | Description |
|-------|------|-------------|
| createdDateTime | LocalDateTime | Timestamp when record was created (auto-generated) |
| updatedDateTime | LocalDateTime | Timestamp when record was last updated (auto-generated) |

**Annotations**: `@MappedSuperclass`, `@CreationTimestamp`, `@UpdateTimestamp`

---

## Core Entities

### 1. User
**Table**: `user`  
**Purpose**: Stores user information for authentication and authorization

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| userId | String | Default: UUID | Unique identifier for user |
| username | String | - | User's username |
| email | String | Unique | User's email address |
| nic | String | - | National Identity Card number |
| mobileNumber | String | - | Contact number |
| password | String | - | Encrypted password |
| fullName | String | - | User's full name |
| station | String | - | Assigned station (for station masters) |
| role | UserRole (Enum) | - | User role (ADMIN/STATION_MASTER/CUSTOMER) |
| roles | List<String> | ElementCollection | List of role strings |
| userStatus | String | - | Status (ACTIVE/PENDING/DISABLED) |
| loginAttempts | int | Default: 0 | Failed login attempt counter |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Transient Fields**: 
- `grantedAuthoritiesList`: Collection<GrantedAuthority> (not persisted)

**Indexes**: 
- Unique index on `email`

---

### 2. Parcel
**Table**: `parcel`  
**Purpose**: Stores parcel booking and tracking information

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| trackingNumber | String | Unique | Unique tracking number for parcel |
| senderName | String | - | Name of sender |
| senderAddress | String | - | Sender's address |
| senderNic | String | - | Sender's NIC |
| senderMobile | String | - | Sender's contact number |
| senderEmail | String | - | Sender's email |
| startingDestination | String | - | Origin station |
| destination | String | - | Destination station |
| receiverName | String | - | Name of receiver |
| receiverAddress | String | - | Receiver's address |
| receiverEmail | String | - | Receiver's email |
| parcelType | String | - | Type of parcel (references ParcelType) |
| numberOfParcels | Integer | - | Number of parcel items |
| deliveryDate | LocalDate | - | Expected delivery date |
| weightInKg | Double | - | Total weight in kilograms |
| trainNumber | String | - | Assigned train number |
| totalCharge | Double | - | Total calculated charge |
| status | ParcelStatus (Enum) | - | Current status of parcel |
| statusUpdatedAt | LocalDateTime | - | When status was last updated |
| statusUpdatedBy | String | - | User who updated the status |
| remarks | String | - | Additional notes/remarks |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Indexes**: 
- Unique index on `trackingNumber`

---

### 3. Destination
**Table**: `destinations`  
**Purpose**: Stores railway station destinations and distance multipliers

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| code | String | Unique, Not Null | Unique station code |
| name | String | Not Null | Station name |
| distanceMultiplier | double | Not Null | Multiplier for distance-based pricing |
| description | String | - | Additional information |
| active | boolean | Not Null, Default: true | Whether destination is active |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Indexes**: 
- Unique index on `code`

---

### 4. Train
**Table**: `trains`  
**Purpose**: Stores train schedule information

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| trainNumber | String | Unique, Not Null | Unique train identifier |
| name | String | Not Null | Train name |
| departureTime | LocalTime | Not Null | Scheduled departure time |
| arrivalTime | LocalTime | Not Null | Scheduled arrival time |
| departureStation | String | Not Null | Starting station |
| destinationStation | String | Not Null | End station |
| active | boolean | Not Null, Default: true | Whether train is active |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Indexes**: 
- Unique index on `trainNumber`

---

### 5. ParcelType
**Table**: `parcel_types`  
**Purpose**: Defines different types of parcels and their pricing multipliers

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| code | String | Unique, Not Null | Unique type code |
| name | String | Not Null | Type name (e.g., Standard, Express) |
| multiplier | double | Not Null | Price multiplier for this type |
| description | String | - | Type description |
| active | boolean | Not Null, Default: true | Whether type is active |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Indexes**: 
- Unique index on `code`

---

### 6. PriceConfig
**Table**: `price_configs`  
**Purpose**: Stores pricing configuration for parcel charges

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| code | String | Unique, Not Null | Unique configuration code |
| name | String | Not Null | Configuration name |
| baseRate | double | Not Null | Base rate for calculation |
| perKgRate | double | Not Null | Rate per kilogram |
| description | String | - | Configuration description |
| active | boolean | Not Null, Default: true | Whether config is active |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Indexes**: 
- Unique index on `code`

---

### 7. Role
**Table**: `role`  
**Purpose**: Defines user roles and their permissions

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| name | String | PK | Role name (primary key) |
| displayName | String | - | User-friendly role name |
| permissions | List<String> | ElementCollection | List of permissions |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

---

## Enumerations

### ParcelStatus
**Location**: `org.slrparcelwebbe.enums.ParcelStatus`

| Value | Description |
|-------|-------------|
| PENDING | Initial status when parcel is booked |
| ACCEPTED | When station master accepts the parcel |
| IN_TRANSIT | When parcel is on the train |
| ARRIVED | When parcel reaches destination station |
| READY_FOR_PICKUP | When parcel is ready for pickup at destination |
| DELIVERED | When parcel is delivered to receiver |
| CANCELLED | If order is cancelled |
| REJECTED | If station master rejects the parcel |

### UserRole
**Location**: `org.slrparcelwebbe.enums.UserRole`

| Value | Role String | Description |
|-------|------------|-------------|
| ADMIN | ROLE_ADMIN | System administrator |
| STATION_MASTER | ROLE_STATION_MASTER | Station master user |
| CUSTOMER | ROLE_CUSTOMER | Regular customer user |

### UserStatus
**Location**: `org.slrparcelwebbe.enums.UserStatus`

| Value | Description |
|-------|-------------|
| ACTIVE | User account is active |
| PENDING | User registration is pending approval |
| DISABLED | User account is disabled |

---

## Entity Relationships

### Diagram Overview
```
User (1) ----< (n) Parcel [tracks parcels created by users]
Parcel (n) ----< (1) ParcelType [parcel type reference via string]
Parcel (n) ----< (1) Destination [destination reference via string]
Parcel (n) ----< (1) Train [train reference via trainNumber]
User (n) ----< (1) Role [role reference via role field]
```

**Note**: The relationships are mostly reference-based (via string fields) rather than foreign key constraints, providing flexibility in the system design.

---

## Pricing Calculation Logic

The total parcel charge is calculated using:
```
Total Charge = (baseRate + (weightInKg × perKgRate)) × distanceMultiplier × parcelTypeMultiplier
```

Where:
- **baseRate** and **perKgRate** come from `PriceConfig`
- **distanceMultiplier** comes from `Destination`
- **parcelTypeMultiplier** comes from `ParcelType`

---

## Database Configuration

**Connection Details**:
- **URL**: `jdbc:mysql://localhost:3306/slr_web`
- **Dialect**: MySQL
- **DDL Auto**: update (Hibernate auto-updates schema)
- **Show SQL**: enabled (for development)

**JPA Configuration**:
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
```

---

## Audit Trail

All entities inherit audit fields from `BaseEntity`:
- **createdDateTime**: Automatically set on entity creation
- **updatedDateTime**: Automatically updated on entity modification

These are managed by Hibernate annotations:
- `@CreationTimestamp`
- `@UpdateTimestamp`

---

## Security Considerations

1. **Password Storage**: Passwords in the `User` entity are encrypted (implementation in SecurityConfig)
2. **Login Attempts**: Tracked in `User.loginAttempts` to prevent brute force attacks
3. **User Status**: Controls access via `userStatus` field
4. **Role-Based Access**: Implemented via `UserRole` enum and Spring Security

---

## Additional Features

### Element Collections
- **User.roles**: Stores multiple role strings for a user
- **Role.permissions**: Stores multiple permission strings for a role

### UUID Generation
- **User.userId**: Automatically generated UUID for external reference

### Soft Delete Pattern
- Entities use `active` boolean field instead of hard deletion
- Applicable to: Destination, Train, ParcelType, PriceConfig

---

## Indexes and Performance

**Unique Indexes**:
- `user.email`
- `parcel.trackingNumber`
- `destination.code`
- `train.trainNumber`
- `parcel_type.code`
- `price_config.code`

**Auto-increment Primary Keys**:
All entities (except Role) use auto-increment Long IDs for optimal performance.

---

## Technology Stack

### Core Framework
- **Spring Boot**: 3.3.4
- **Java**: 21
- **Build Tool**: Gradle

### Dependencies
- **ORM**: Spring Data JPA, Hibernate
- **Database**: MySQL Connector
- **Security**: Spring Security, JWT (io.jsonwebtoken, Auth0)
- **Email**: Spring Mail, Jakarta Mail
- **Validation**: Jakarta Validation API, Hibernate Validator
- **Utilities**: Lombok, Apache POI (Excel), Google ZXing (QR Code)
- **Development**: Spring DevTools

---

## Notes

1. The schema is designed for a railway parcel tracking and management system
2. Uses JPA annotations for ORM mapping
3. Lombok is used extensively for reducing boilerplate code
4. All timestamp fields are automatically managed by Hibernate
5. The system supports multi-role users through the roles list
6. Parcel status tracking includes detailed workflow states
7. Pricing is highly configurable through multiple multiplier factors
8. QR code generation capability for parcel tracking
9. Email notification system integrated

---

**Document Version**: 1.0  
**Last Updated**: January 10, 2026  
**Generated for**: SLR Parcel Web Backend Application


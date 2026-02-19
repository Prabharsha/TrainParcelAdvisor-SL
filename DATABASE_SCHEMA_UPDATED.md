# Database Schema Documentation - Train Parcel Advisor SL

## Overview
This document describes the complete database schema and entity structure for the Train Parcel Advisor SL Backend application. The application uses MySQL database with JPA/Hibernate for ORM and follows a Spring Boot architecture.

**Database**: MySQL  
**Schema Name**: `slr_web`  
**ORM**: JPA/Hibernate  
**Java Version**: 21  
**Spring Boot Version**: 3.3.4  
**Project Name**: train-parcel-advisor-sl

---

## Table of Contents

1. [Base Entity](#base-entity)
2. [User Management](#user-management)
3. [Parcel Management](#parcel-management)
4. [Train Management](#train-management)
5. [Ticket Booking System](#ticket-booking-system)
6. [Configuration & Lookup](#configuration--lookup)
7. [Entity Relationships](#entity-relationships)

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

## User Management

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

### 2. Role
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

## Parcel Management

### 3. Parcel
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

### 4. ParcelType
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

## Train Management

### 5. Train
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

### 6. Destination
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

## Ticket Booking System

### 7. TrainRoute
**Table**: `train_routes`  
**Purpose**: Represents a specific train route on a specific date with seat availability

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| train_id | Long | FK, Not Null | Foreign key to trains table |
| source_station | String | Not Null | Starting station for this route |
| destination_station | String | Not Null | Ending station for this route |
| travel_date | LocalDate | Not Null | Date of travel |
| first_class_total_seats | Integer | Not Null, Default: 50 | Total first class seats |
| first_class_available_seats | Integer | Not Null, Default: 50 | Available first class seats |
| second_class_total_seats | Integer | Not Null, Default: 100 | Total second class seats |
| second_class_available_seats | Integer | Not Null, Default: 100 | Available second class seats |
| third_class_total_seats | Integer | Not Null, Default: 150 | Total third class seats |
| third_class_available_seats | Integer | Not Null, Default: 150 | Available third class seats |
| first_class_price | Double | Not Null | Price per first class seat |
| second_class_price | Double | Not Null | Price per second class seat |
| third_class_price | Double | Not Null | Price per third class seat |
| active | boolean | Not Null, Default: true | Whether route is active |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Relationships**:
- ManyToOne with Train (Lazy)

**Unique Constraints**: 
- Unique combination of (train_id, travel_date, source_station, destination_station)

**Indexes**: 
- Index on train_id
- Index on travel_date
- Composite index on (source_station, destination_station, travel_date)

**Business Methods**:
- `reserveSeats(TicketClass, int)`: Reserve seats for booking
- `releaseSeats(TicketClass, int)`: Release seats when cancelled
- `getAvailableSeats(TicketClass)`: Get available seats for class
- `getPrice(TicketClass)`: Get price for class

---

### 8. TicketBooking
**Table**: `ticket_bookings`  
**Purpose**: Stores passenger ticket bookings

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| booking_reference | String | Unique, Not Null | Unique booking reference number |
| train_route_id | Long | FK, Not Null | Foreign key to train_routes table |
| user_id | Long | FK, Nullable | Foreign key to user table (if logged in) |
| ticket_class | TicketClass (Enum) | Not Null | Ticket class (FIRST/SECOND/THIRD) |
| number_of_seats | Integer | Not Null | Number of seats booked |
| total_price | Double | Not Null | Total booking price |
| status | TicketStatus (Enum) | Not Null, Default: BOOKED | Booking status |
| contact_email | String | Not Null | Contact email address |
| contact_phone | String | Not Null | Contact phone number |
| booked_by_name | String | Not Null | Name of person who booked |
| booked_by_nic | String | Nullable | NIC of person who booked |
| cancelled_at | LocalDateTime | Nullable | When booking was cancelled |
| cancelled_by | String | Nullable | Who cancelled the booking |
| cancellation_reason | String | Nullable | Reason for cancellation |
| remarks | String | Nullable | Additional remarks |
| createdDateTime | LocalDateTime | Inherited | Creation timestamp (booking time) |
| updatedDateTime | LocalDateTime | Inherited | Last update timestamp |

**Relationships**:
- ManyToOne with TrainRoute (Lazy)
- ManyToOne with User (Lazy, Optional)
- OneToMany with Passenger (Cascade ALL, Orphan Removal)

**Indexes**: 
- Unique index on `booking_reference`
- Index on `user_id`
- Index on `booked_by_nic`
- Index on `contact_email`
- Index on `status`

**Business Methods**:
- `addPassenger(Passenger)`: Add passenger to booking
- `removePassenger(Passenger)`: Remove passenger from booking

---

### 9. Passenger
**Table**: `passengers`  
**Purpose**: Stores individual passenger information for ticket bookings

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto-increment | Primary key |
| full_name | String | Not Null | Passenger full name |
| nic_or_passport | String | Not Null | NIC or Passport number |
| age | Integer | Not Null | Passenger age |
| gender | String | Nullable | Passenger gender |
| ticket_booking_id | Long | FK, Not Null | Foreign key to ticket_bookings table |

**Relationships**:
- ManyToOne with TicketBooking (Lazy)

**Indexes**: 
- Index on `ticket_booking_id`
- Index on `nic_or_passport`

---

## Configuration & Lookup

### 10. PriceConfig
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

## Enumerations

### UserRole
**Location**: `org.slrparcelwebbe.enums.UserRole`

| Value | Description |
|-------|-------------|
| ADMIN | System administrator |
| STATION_MASTER | Station master user |
| CUSTOMER | Regular customer |

---

### UserStatus
**Location**: `org.slrparcelwebbe.enums.UserStatus`

| Value | Description |
|-------|-------------|
| ACTIVE | User account is active |
| PENDING | User account pending approval |
| DISABLED | User account is disabled |

---

### ParcelStatus
**Location**: `org.slrparcelwebbe.enums.ParcelStatus`

| Value | Description |
|-------|-------------|
| PENDING | Initial status when parcel is booked |
| ACCEPTED | Parcel accepted by station |
| IN_TRANSIT | Parcel is in transit |
| DELIVERED | Parcel delivered to recipient |
| CANCELLED | Parcel booking cancelled |

---

### TicketStatus
**Location**: `org.slrparcelwebbe.enums.TicketStatus`

| Value | Description |
|-------|-------------|
| BOOKED | Ticket is active and booked |
| CANCELLED | Ticket has been cancelled |
| EXPIRED | Ticket has expired (travel date passed) |
| COMPLETED | Journey completed |

---

### TicketClass
**Location**: `org.slrparcelwebbe.enums.TicketClass`

| Value | Display Name | Description |
|-------|--------------|-------------|
| FIRST_CLASS | 1st Class | First class seats |
| SECOND_CLASS | 2nd Class | Second class seats |
| THIRD_CLASS | 3rd Class | Third class seats |

---

## Entity Relationships

### Entity Relationship Diagram (Textual)

```
User (1) ────────── (*) TicketBooking
                         │
Train (1) ──────┐        │
                │        │
                ▼        │
TrainRoute (1) ────── (*) TicketBooking (1) ────── (*) Passenger
                         
Destination (*) ────── (No direct FK, referenced by station codes)
Train (*) ────────────── (Used in TrainRoute)

Parcel (No direct FK to other booking entities - separate system)
ParcelType (Referenced by Parcel.parcelType as String)
PriceConfig (Used for parcel price calculation)
Role (Referenced by User.roles as ElementCollection)
```

### Relationship Details

#### User → TicketBooking
- **Type**: One-to-Many (Optional)
- **Description**: A logged-in user can have multiple ticket bookings. Guest users can also book without User FK.
- **Cascade**: None
- **Fetch**: Lazy

#### Train → TrainRoute
- **Type**: One-to-Many
- **Description**: A train can have multiple routes (different dates, different stations)
- **Cascade**: None (Routes must be manually deleted before train)
- **Fetch**: Lazy

#### TrainRoute → TicketBooking
- **Type**: One-to-Many
- **Description**: A train route can have multiple bookings
- **Cascade**: None (Cannot delete route with bookings)
- **Fetch**: Lazy

#### TicketBooking → Passenger
- **Type**: One-to-Many
- **Description**: A booking has one or more passengers
- **Cascade**: ALL (Delete booking deletes passengers)
- **Orphan Removal**: true
- **Fetch**: Eager (Passengers loaded with booking)

---

## Database Constraints

### Foreign Key Constraints

1. `fk_train_route_train`: train_routes.train_id → trains.id
2. `fk_ticket_booking_route`: ticket_bookings.train_route_id → train_routes.id
3. `fk_ticket_booking_user`: ticket_bookings.user_id → user.id
4. `fk_passenger_booking`: passengers.ticket_booking_id → ticket_bookings.id

### Unique Constraints

1. `uk_user_email`: user.email (Unique)
2. `uk_train_number`: trains.train_number (Unique)
3. `uk_destination_code`: destinations.code (Unique)
4. `uk_parcel_tracking`: parcel.tracking_number (Unique)
5. `uk_parcel_type_code`: parcel_types.code (Unique)
6. `uk_price_config_code`: price_configs.code (Unique)
7. `uk_booking_reference`: ticket_bookings.booking_reference (Unique)
8. `uk_train_route`: train_routes(train_id, travel_date, source_station, destination_station)

### Check Constraints

1. Seat availability cannot be negative
2. Total seats must be greater than 0
3. Available seats must be <= total seats
4. Prices must be >= 0
5. Age must be between 1 and 120
6. Number of seats must be between 1 and 10

---

## Indexing Strategy

### Primary Indexes (Auto-created on PKs)
- All primary key columns have clustered indexes

### Foreign Key Indexes
- All foreign key columns have non-clustered indexes for join performance

### Business Logic Indexes
1. **ticket_bookings**: 
   - `idx_booking_nic` on booked_by_nic (for booking history lookup)
   - `idx_booking_email` on contact_email (for booking history lookup)
   - `idx_booking_status` on status (for filtering by status)

2. **train_routes**:
   - `idx_route_date` on travel_date (for date-based searches)
   - `idx_route_stations` on (source_station, destination_station) (for route searches)

3. **passengers**:
   - `idx_passenger_nic` on nic_or_passport (for passenger search)

---

## Sample Data Requirements

### For Development/Testing

1. **Destinations**: At least 10 major railway stations
2. **Trains**: At least 5 trains with different routes
3. **TrainRoutes**: Routes for next 30 days
4. **Users**: Admin, Station Masters for each station, Sample customers
5. **ParcelTypes**: Standard, Express, Fragile
6. **PriceConfig**: Default pricing configuration

---

## Migration Notes

### From Old Schema to New Schema

**New Tables Added**:
1. `train_routes` - Manages train schedules and seat inventory
2. `ticket_bookings` - Stores passenger ticket bookings
3. `passengers` - Stores passenger information

**New Enums**:
1. `TicketStatus` - Booking status values
2. `TicketClass` - Ticket class types

**No Breaking Changes**:
- All existing parcel management tables remain unchanged
- Existing functionality continues to work

---

## Performance Considerations

1. **Seat Reservation**: Uses synchronized block to prevent race conditions
2. **Eager Loading**: Passengers loaded with bookings to reduce N+1 queries
3. **Lazy Loading**: Train and TrainRoute loaded lazily to optimize memory
4. **Indexes**: Strategic indexes on frequently queried columns
5. **Query Optimization**: JPQL queries with JOIN FETCH for better performance

---

## Backup & Recovery

### Critical Tables (Frequent Backup Required)
1. ticket_bookings
2. passengers
3. train_routes
4. parcel

### Configuration Tables (Daily Backup)
1. user
2. trains
3. destinations
4. parcel_types
5. price_configs

---

**End of Database Schema Documentation**

Last Updated: January 21, 2026

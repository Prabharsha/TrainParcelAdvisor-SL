# Train Parcel Advisor SL - API Documentation

**Version:** 1.0.0  
**Base URL:** `http://localhost:8082/api`  
**Project Name:** train-parcel-advisor-sl

---

## Table of Contents

1. [Overview](#overview)
2. [Common Response Format](#common-response-format)
3. [Error Codes](#error-codes)
4. [Passenger Ticket Booking APIs](#passenger-ticket-booking-apis)
   - [Search Trains](#1-search-trains)
   - [Get Train Availability](#2-get-train-availability)
   - [Get Trains by Date](#3-get-trains-by-date)
   - [Book Ticket](#4-book-ticket)
   - [Get Booking by Reference](#5-get-booking-by-reference)
   - [Get Bookings by NIC](#6-get-bookings-by-nic)
   - [Get Bookings by Email](#7-get-bookings-by-email)
   - [Cancel Booking](#8-cancel-booking)
   - [Get My Bookings](#9-get-my-bookings)
5. [Admin - Train Route Management APIs](#admin-train-route-management-apis)
   - [Create Train Route](#10-create-train-route)
   - [Get All Train Routes](#11-get-all-train-routes)
   - [Get Train Route by ID](#12-get-train-route-by-id)
   - [Update Train Route](#13-update-train-route)
   - [Change Train Route Status](#14-change-train-route-status)
   - [Delete Train Route](#15-delete-train-route)
   - [Get Routes by Train](#16-get-routes-by-train)
6. [Admin - Booking Management APIs](#admin-booking-management-apis)
   - [Get All Bookings](#17-get-all-bookings)
7. [Data Models](#data-models)

---

## Overview

This API provides comprehensive passenger ticket booking functionality for Sri Lanka Railway system, including train search, seat availability checking, ticket booking, and booking management. It also includes administrative endpoints for managing train routes and viewing all bookings.

### Features
- Search trains by source, destination, and travel date
- View real-time seat availability for all classes (1st, 2nd, 3rd)
- Book tickets for multiple passengers
- View booking history by NIC/email
- Cancel bookings
- Admin route and booking management

---

## Common Response Format

All API endpoints return responses in the following format:

### Success Response
```json
{
  "code": "SUCCESS",
  "message": "Operation completed successfully",
  "data": { /* Response data object */ }
}
```

### Error Response
```json
{
  "code": "FAILED",
  "message": "Error description",
  "data": null
}
```

---

## Error Codes

| Code | Description |
|------|-------------|
| SUCCESS | Operation completed successfully |
| FAILED | Operation failed with validation or business logic error |
| INTERNAL_SERVER_ERROR | Server-side error occurred |

### HTTP Status Codes
- **200 OK** - Successful operation
- **400 Bad Request** - Invalid request or validation error
- **404 Not Found** - Resource not found
- **500 Internal Server Error** - Server error

---

## Passenger Ticket Booking APIs

### 1. Search Trains

Search for available trains based on source station, destination station, and travel date.

**Endpoint:** `POST /api/tickets/search`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "sourceStation": "Colombo Fort",
  "destinationStation": "Kandy",
  "travelDate": "2024-12-31"
}
```

**Field Descriptions:**

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| sourceStation | String | Yes | Not blank | Starting station name |
| destinationStation | String | Yes | Not blank | Destination station name |
| travelDate | Date | Yes | ISO date format (YYYY-MM-DD) | Travel date |

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Trains retrieved successfully",
  "data": [
    {
      "trainRouteId": 1,
      "trainId": 101,
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "departureTime": "15:30:00",
      "arrivalTime": "18:45:00",
      "classAvailabilities": [
        {
          "className": "FIRST_CLASS",
          "availableSeats": 45,
          "totalSeats": 50,
          "price": 500.00,
          "available": true
        },
        {
          "className": "SECOND_CLASS",
          "availableSeats": 85,
          "totalSeats": 100,
          "price": 300.00,
          "available": true
        },
        {
          "className": "THIRD_CLASS",
          "availableSeats": 120,
          "totalSeats": 150,
          "price": 150.00,
          "available": true
        }
      ],
      "hasAvailability": true
    }
  ]
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Source station is required",
  "data": null
}
```

---

### 2. Get Train Availability

Get detailed availability information for a specific train route.

**Endpoint:** `GET /api/tickets/availability/{trainRouteId}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| trainRouteId | Long | Yes | Train route ID |

**Request Headers:**
```
Content-Type: application/json
```

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train availability retrieved successfully",
  "data": {
    "trainRouteId": 1,
    "trainId": 101,
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "departureTime": "15:30:00",
    "arrivalTime": "18:45:00",
    "classAvailabilities": [
      {
        "className": "FIRST_CLASS",
        "availableSeats": 45,
        "totalSeats": 50,
        "price": 500.00,
        "available": true
      },
      {
        "className": "SECOND_CLASS",
        "availableSeats": 85,
        "totalSeats": 100,
        "price": 300.00,
        "available": true
      },
      {
        "className": "THIRD_CLASS",
        "availableSeats": 120,
        "totalSeats": 150,
        "price": 150.00,
        "available": true
      }
    ],
    "hasAvailability": true
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Train route not found",
  "data": null
}
```

---

### 3. Get Trains by Date

Get all trains scheduled for a specific date.

**Endpoint:** `GET /api/tickets/trains?date={date}`

**Query Parameters:**

| Parameter | Type | Required | Format | Description |
|-----------|------|----------|--------|-------------|
| date | String | Yes | YYYY-MM-DD | Travel date |

**Request Headers:**
```
Content-Type: application/json
```

**Example Request:**
```
GET /api/tickets/trains?date=2024-12-31
```

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Trains retrieved successfully",
  "data": [
    {
      "trainRouteId": 1,
      "trainId": 101,
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "departureTime": "15:30:00",
      "arrivalTime": "18:45:00",
      "classAvailabilities": [
        {
          "className": "FIRST_CLASS",
          "availableSeats": 45,
          "totalSeats": 50,
          "price": 500.00,
          "available": true
        }
      ],
      "hasAvailability": true
    }
  ]
}
```

---

### 4. Book Ticket

Create a new ticket booking for passengers.

**Endpoint:** `POST /api/tickets/book`

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {token} (Optional - if user is logged in)
```

**Request Body:**
```json
{
  "trainRouteId": 1,
  "ticketClass": "FIRST_CLASS",
  "numberOfSeats": 2,
  "passengers": [
    {
      "fullName": "John Doe",
      "nicOrPassport": "123456789V",
      "age": 30,
      "gender": "MALE"
    },
    {
      "fullName": "Jane Doe",
      "nicOrPassport": "987654321V",
      "age": 28,
      "gender": "FEMALE"
    }
  ],
  "contactEmail": "john.doe@example.com",
  "contactPhone": "0771234567",
  "bookedByName": "John Doe",
  "bookedByNic": "123456789V",
  "remarks": "Window seats preferred"
}
```

**Field Descriptions:**

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| trainRouteId | Long | Yes | Must exist | Train route ID |
| ticketClass | String | Yes | FIRST_CLASS, SECOND_CLASS, THIRD_CLASS | Ticket class |
| numberOfSeats | Integer | Yes | Min: 1, Max: 10 | Number of seats to book |
| passengers | Array | Yes | Min: 1, Max: 10 | List of passengers |
| passengers[].fullName | String | Yes | 2-100 characters | Passenger full name |
| passengers[].nicOrPassport | String | Yes | Valid NIC or passport format | NIC (9 digits + V/X or 12 digits) or Passport |
| passengers[].age | Integer | Yes | Min: 1, Max: 120 | Passenger age |
| passengers[].gender | String | No | MALE, FEMALE, OTHER | Passenger gender |
| contactEmail | String | Yes | Valid email format | Contact email address |
| contactPhone | String | Yes | 10 digits | Contact phone number |
| bookedByName | String | Yes | 2-100 characters | Name of person booking |
| bookedByNic | String | No | Valid NIC format | NIC of person booking |
| remarks | String | No | Max 500 characters | Additional remarks |

**Validation Rules:**
- Number of passengers must match number of seats
- All passengers must have unique NIC/Passport numbers
- Phone number must be exactly 10 digits
- Sufficient seats must be available in the selected class

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Ticket booked successfully",
  "data": {
    "id": 1,
    "bookingReference": "TKT2401210AB3C9E8F",
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "departureTime": "15:30:00",
    "arrivalTime": "18:45:00",
    "ticketClass": "FIRST_CLASS",
    "numberOfSeats": 2,
    "totalPrice": 1000.00,
    "status": "BOOKED",
    "passengers": [
      {
        "id": 1,
        "fullName": "John Doe",
        "nicOrPassport": "123456789V",
        "age": 30,
        "gender": "MALE"
      },
      {
        "id": 2,
        "fullName": "Jane Doe",
        "nicOrPassport": "987654321V",
        "age": 28,
        "gender": "FEMALE"
      }
    ],
    "contactEmail": "john.doe@example.com",
    "contactPhone": "0771234567",
    "bookedByName": "John Doe",
    "bookedByNic": "123456789V",
    "bookedAt": "2024-01-21T10:30:00",
    "cancelledAt": null,
    "cancellationReason": null,
    "remarks": "Window seats preferred"
  }
}
```

**Error Responses:**

**400 Bad Request - Insufficient Seats:**
```json
{
  "code": "FAILED",
  "message": "Insufficient seats available for 1st Class",
  "data": null
}
```

**400 Bad Request - Validation Error:**
```json
{
  "code": "FAILED",
  "message": "Number of passengers must match number of seats",
  "data": null
}
```

**404 Not Found:**
```json
{
  "code": "FAILED",
  "message": "Train route not found",
  "data": null
}
```

---

### 5. Get Booking by Reference

Retrieve booking details using the booking reference number.

**Endpoint:** `GET /api/tickets/booking/{reference}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| reference | String | Yes | Booking reference number (e.g., TKT2401210AB3C9E8F) |

**Request Headers:**
```
Content-Type: application/json
```

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Booking retrieved successfully",
  "data": {
    "id": 1,
    "bookingReference": "TKT2401210AB3C9E8F",
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "departureTime": "15:30:00",
    "arrivalTime": "18:45:00",
    "ticketClass": "FIRST_CLASS",
    "numberOfSeats": 2,
    "totalPrice": 1000.00,
    "status": "BOOKED",
    "passengers": [
      {
        "id": 1,
        "fullName": "John Doe",
        "nicOrPassport": "123456789V",
        "age": 30,
        "gender": "MALE"
      }
    ],
    "contactEmail": "john.doe@example.com",
    "contactPhone": "0771234567",
    "bookedByName": "John Doe",
    "bookedByNic": "123456789V",
    "bookedAt": "2024-01-21T10:30:00",
    "cancelledAt": null,
    "cancellationReason": null,
    "remarks": "Window seats preferred"
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Booking not found",
  "data": null
}
```

---

### 6. Get Bookings by NIC

Retrieve all bookings associated with a specific NIC number.

**Endpoint:** `GET /api/tickets/bookings/nic/{nic}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| nic | String | Yes | National Identity Card number |

**Request Headers:**
```
Content-Type: application/json
```

**Example Request:**
```
GET /api/tickets/bookings/nic/123456789V
```

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Bookings retrieved successfully",
  "data": [
    {
      "id": 1,
      "bookingReference": "TKT2401210AB3C9E8F",
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "departureTime": "15:30:00",
      "arrivalTime": "18:45:00",
      "ticketClass": "FIRST_CLASS",
      "numberOfSeats": 2,
      "totalPrice": 1000.00,
      "status": "BOOKED",
      "passengers": [],
      "contactEmail": "john.doe@example.com",
      "contactPhone": "0771234567",
      "bookedByName": "John Doe",
      "bookedByNic": "123456789V",
      "bookedAt": "2024-01-21T10:30:00",
      "cancelledAt": null,
      "cancellationReason": null,
      "remarks": null
    }
  ]
}
```

---

### 7. Get Bookings by Email

Retrieve all bookings associated with a specific email address.

**Endpoint:** `GET /api/tickets/bookings/email/{email}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| email | String | Yes | Contact email address |

**Request Headers:**
```
Content-Type: application/json
```

**Example Request:**
```
GET /api/tickets/bookings/email/john.doe@example.com
```

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Bookings retrieved successfully",
  "data": [
    {
      "id": 1,
      "bookingReference": "TKT2401210AB3C9E8F",
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "departureTime": "15:30:00",
      "arrivalTime": "18:45:00",
      "ticketClass": "FIRST_CLASS",
      "numberOfSeats": 2,
      "totalPrice": 1000.00,
      "status": "BOOKED",
      "passengers": [],
      "contactEmail": "john.doe@example.com",
      "contactPhone": "0771234567",
      "bookedByName": "John Doe",
      "bookedByNic": "123456789V",
      "bookedAt": "2024-01-21T10:30:00",
      "cancelledAt": null,
      "cancellationReason": null,
      "remarks": null
    }
  ]
}
```

---

### 8. Cancel Booking

Cancel an existing ticket booking.

**Endpoint:** `POST /api/tickets/cancel`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "bookingReference": "TKT2401210AB3C9E8F",
  "cancellationReason": "Travel plans changed due to emergency",
  "cancelledBy": "John Doe"
}
```

**Field Descriptions:**

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| bookingReference | String | Yes | Not blank | Booking reference number |
| cancellationReason | String | Yes | 10-500 characters | Reason for cancellation |
| cancelledBy | String | No | - | Name of person cancelling |

**Validation Rules:**
- Booking must exist
- Booking must not already be cancelled
- Cannot cancel completed bookings

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Booking cancelled successfully",
  "data": {
    "id": 1,
    "bookingReference": "TKT2401210AB3C9E8F",
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "departureTime": "15:30:00",
    "arrivalTime": "18:45:00",
    "ticketClass": "FIRST_CLASS",
    "numberOfSeats": 2,
    "totalPrice": 1000.00,
    "status": "CANCELLED",
    "passengers": [],
    "contactEmail": "john.doe@example.com",
    "contactPhone": "0771234567",
    "bookedByName": "John Doe",
    "bookedByNic": "123456789V",
    "bookedAt": "2024-01-21T10:30:00",
    "cancelledAt": "2024-01-21T12:00:00",
    "cancellationReason": "Travel plans changed due to emergency",
    "remarks": null
  }
}
```

**Error Responses:**

**400 Bad Request - Already Cancelled:**
```json
{
  "code": "FAILED",
  "message": "Booking is already cancelled",
  "data": null
}
```

**400 Bad Request - Cannot Cancel:**
```json
{
  "code": "FAILED",
  "message": "Cannot cancel completed booking",
  "data": null
}
```

**404 Not Found:**
```json
{
  "code": "FAILED",
  "message": "Booking not found",
  "data": null
}
```

---

### 9. Get My Bookings

Get all bookings for the authenticated user.

**Endpoint:** `GET /api/tickets/my-bookings`

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {token}
```

**Authentication:** Required

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Bookings retrieved successfully",
  "data": [
    {
      "id": 1,
      "bookingReference": "TKT2401210AB3C9E8F",
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "departureTime": "15:30:00",
      "arrivalTime": "18:45:00",
      "ticketClass": "FIRST_CLASS",
      "numberOfSeats": 2,
      "totalPrice": 1000.00,
      "status": "BOOKED",
      "passengers": [],
      "contactEmail": "john.doe@example.com",
      "contactPhone": "0771234567",
      "bookedByName": "John Doe",
      "bookedByNic": "123456789V",
      "bookedAt": "2024-01-21T10:30:00",
      "cancelledAt": null,
      "cancellationReason": null,
      "remarks": null
    }
  ]
}
```

---

## Admin - Train Route Management APIs

### 10. Create Train Route

Create a new train route with seat configuration and pricing (Admin only).

**Endpoint:** `POST /api/admin/train-routes`

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Request Body:**
```json
{
  "trainId": 101,
  "sourceStation": "Colombo Fort",
  "destinationStation": "Kandy",
  "travelDate": "2024-12-31",
  "firstClassTotalSeats": 50,
  "secondClassTotalSeats": 100,
  "thirdClassTotalSeats": 150,
  "firstClassPrice": 500.00,
  "secondClassPrice": 300.00,
  "thirdClassPrice": 150.00,
  "active": true
}
```

**Field Descriptions:**

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| trainId | Long | Yes | Must exist | Train ID |
| sourceStation | String | Yes | Not null | Starting station |
| destinationStation | String | Yes | Not null | Ending station |
| travelDate | Date | Yes | ISO date format | Route travel date |
| firstClassTotalSeats | Integer | Yes | Min: 1 | Total first class seats |
| secondClassTotalSeats | Integer | Yes | Min: 1 | Total second class seats |
| thirdClassTotalSeats | Integer | Yes | Min: 1 | Total third class seats |
| firstClassPrice | Double | Yes | Min: 0 | First class ticket price |
| secondClassPrice | Double | Yes | Min: 0 | Second class ticket price |
| thirdClassPrice | Double | Yes | Min: 0 | Third class ticket price |
| active | Boolean | Yes | - | Whether route is active |

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train route created successfully",
  "data": {
    "id": 1,
    "trainId": 101,
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "firstClassTotalSeats": 50,
    "firstClassAvailableSeats": 50,
    "secondClassTotalSeats": 100,
    "secondClassAvailableSeats": 100,
    "thirdClassTotalSeats": 150,
    "thirdClassAvailableSeats": 150,
    "firstClassPrice": 500.00,
    "secondClassPrice": 300.00,
    "thirdClassPrice": 150.00,
    "active": true,
    "createdDateTime": "2024-01-21T10:30:00",
    "updatedDateTime": "2024-01-21T10:30:00"
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Train route already exists for this train, date, and stations",
  "data": null
}
```

---

### 11. Get All Train Routes

Retrieve all train routes (Admin only).

**Endpoint:** `GET /api/admin/train-routes`

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train routes retrieved successfully",
  "data": [
    {
      "id": 1,
      "trainId": 101,
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "firstClassTotalSeats": 50,
      "firstClassAvailableSeats": 45,
      "secondClassTotalSeats": 100,
      "secondClassAvailableSeats": 85,
      "thirdClassTotalSeats": 150,
      "thirdClassAvailableSeats": 120,
      "firstClassPrice": 500.00,
      "secondClassPrice": 300.00,
      "thirdClassPrice": 150.00,
      "active": true,
      "createdDateTime": "2024-01-21T10:30:00",
      "updatedDateTime": "2024-01-21T10:30:00"
    }
  ]
}
```

---

### 12. Get Train Route by ID

Retrieve a specific train route by its ID (Admin only).

**Endpoint:** `GET /api/admin/train-routes/{id}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | Train route ID |

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train route retrieved successfully",
  "data": {
    "id": 1,
    "trainId": 101,
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "firstClassTotalSeats": 50,
    "firstClassAvailableSeats": 45,
    "secondClassTotalSeats": 100,
    "secondClassAvailableSeats": 85,
    "thirdClassTotalSeats": 150,
    "thirdClassAvailableSeats": 120,
    "firstClassPrice": 500.00,
    "secondClassPrice": 300.00,
    "thirdClassPrice": 150.00,
    "active": true,
    "createdDateTime": "2024-01-21T10:30:00",
    "updatedDateTime": "2024-01-21T10:30:00"
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Train route not found",
  "data": null
}
```

---

### 13. Update Train Route

Update an existing train route (Admin only).

**Endpoint:** `POST /api/admin/train-routes/{id}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | Train route ID |

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Request Body:**
```json
{
  "trainId": 101,
  "sourceStation": "Colombo Fort",
  "destinationStation": "Kandy",
  "travelDate": "2024-12-31",
  "firstClassTotalSeats": 60,
  "secondClassTotalSeats": 110,
  "thirdClassTotalSeats": 160,
  "firstClassPrice": 550.00,
  "secondClassPrice": 350.00,
  "thirdClassPrice": 180.00,
  "active": true
}
```

**Validation Rules:**
- Cannot reduce total seats below already booked seats
- All field validations same as Create Train Route

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train route updated successfully",
  "data": {
    "id": 1,
    "trainId": 101,
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "firstClassTotalSeats": 60,
    "firstClassAvailableSeats": 55,
    "secondClassTotalSeats": 110,
    "secondClassAvailableSeats": 95,
    "thirdClassTotalSeats": 160,
    "thirdClassAvailableSeats": 130,
    "firstClassPrice": 550.00,
    "secondClassPrice": 350.00,
    "thirdClassPrice": 180.00,
    "active": true,
    "createdDateTime": "2024-01-21T10:30:00",
    "updatedDateTime": "2024-01-21T14:00:00"
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Cannot reduce first class seats below already booked: 5",
  "data": null
}
```

---

### 14. Change Train Route Status

Activate or deactivate a train route (Admin only).

**Endpoint:** `GET /api/admin/train-routes/{id}/status?active={true|false}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | Train route ID |

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| active | Boolean | Yes | New status (true or false) |

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Example Request:**
```
GET /api/admin/train-routes/1/status?active=false
```

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train route status updated successfully",
  "data": {
    "id": 1,
    "trainId": 101,
    "trainNumber": "T001",
    "trainName": "Udarata Menike",
    "sourceStation": "Colombo Fort",
    "destinationStation": "Kandy",
    "travelDate": "2024-12-31",
    "firstClassTotalSeats": 50,
    "firstClassAvailableSeats": 45,
    "secondClassTotalSeats": 100,
    "secondClassAvailableSeats": 85,
    "thirdClassTotalSeats": 150,
    "thirdClassAvailableSeats": 120,
    "firstClassPrice": 500.00,
    "secondClassPrice": 300.00,
    "thirdClassPrice": 150.00,
    "active": false,
    "createdDateTime": "2024-01-21T10:30:00",
    "updatedDateTime": "2024-01-21T15:00:00"
  }
}
```

---

### 15. Delete Train Route

Delete a train route (Admin only).

**Endpoint:** `GET /api/admin/train-routes/delete/{id}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | Train route ID |

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Validation Rules:**
- Cannot delete train route with existing bookings

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train route deleted successfully",
  "data": null
}
```

**Error Response (400 Bad Request):**
```json
{
  "code": "FAILED",
  "message": "Cannot delete train route with existing bookings",
  "data": null
}
```

---

### 16. Get Routes by Train

Get all routes for a specific train (Admin only).

**Endpoint:** `GET /api/admin/train-routes/train/{trainId}`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| trainId | Long | Yes | Train ID |

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "Train routes retrieved successfully",
  "data": [
    {
      "id": 1,
      "trainId": 101,
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "firstClassTotalSeats": 50,
      "firstClassAvailableSeats": 45,
      "secondClassTotalSeats": 100,
      "secondClassAvailableSeats": 85,
      "thirdClassTotalSeats": 150,
      "thirdClassAvailableSeats": 120,
      "firstClassPrice": 500.00,
      "secondClassPrice": 300.00,
      "thirdClassPrice": 150.00,
      "active": true,
      "createdDateTime": "2024-01-21T10:30:00",
      "updatedDateTime": "2024-01-21T10:30:00"
    }
  ]
}
```

---

## Admin - Booking Management APIs

### 17. Get All Bookings

Retrieve all ticket bookings in the system (Admin only).

**Endpoint:** `GET /api/admin/bookings`

**Request Headers:**
```
Content-Type: application/json
Authorization: Bearer {admin_token}
```

**Authentication:** Admin role required

**Success Response (200 OK):**
```json
{
  "code": "SUCCESS",
  "message": "All bookings retrieved successfully",
  "data": [
    {
      "id": 1,
      "bookingReference": "TKT2401210AB3C9E8F",
      "trainNumber": "T001",
      "trainName": "Udarata Menike",
      "sourceStation": "Colombo Fort",
      "destinationStation": "Kandy",
      "travelDate": "2024-12-31",
      "departureTime": "15:30:00",
      "arrivalTime": "18:45:00",
      "ticketClass": "FIRST_CLASS",
      "numberOfSeats": 2,
      "totalPrice": 1000.00,
      "status": "BOOKED",
      "passengers": [
        {
          "id": 1,
          "fullName": "John Doe",
          "nicOrPassport": "123456789V",
          "age": 30,
          "gender": "MALE"
        }
      ],
      "contactEmail": "john.doe@example.com",
      "contactPhone": "0771234567",
      "bookedByName": "John Doe",
      "bookedByNic": "123456789V",
      "bookedAt": "2024-01-21T10:30:00",
      "cancelledAt": null,
      "cancellationReason": null,
      "remarks": "Window seats preferred"
    }
  ]
}
```

---

## Data Models

### TrainAvailabilityResponse

```typescript
{
  trainRouteId: number;           // Train route ID
  trainId: number;                // Train ID
  trainNumber: string;            // Train number (e.g., "T001")
  trainName: string;              // Train name (e.g., "Udarata Menike")
  sourceStation: string;          // Starting station
  destinationStation: string;     // Ending station
  travelDate: string;             // ISO date (YYYY-MM-DD)
  departureTime: string;          // Time (HH:mm:ss)
  arrivalTime: string;            // Time (HH:mm:ss)
  classAvailabilities: [          // Array of class availability
    {
      className: string;          // FIRST_CLASS, SECOND_CLASS, THIRD_CLASS
      availableSeats: number;     // Number of available seats
      totalSeats: number;         // Total seats in class
      price: number;              // Price per seat
      available: boolean;         // Whether seats are available
    }
  ];
  hasAvailability: boolean;       // Overall availability flag
}
```

### TicketBookingResponse

```typescript
{
  id: number;                     // Booking ID
  bookingReference: string;       // Unique booking reference
  trainNumber: string;            // Train number
  trainName: string;              // Train name
  sourceStation: string;          // Starting station
  destinationStation: string;     // Ending station
  travelDate: string;             // ISO date (YYYY-MM-DD)
  departureTime: string;          // Time (HH:mm:ss)
  arrivalTime: string;            // Time (HH:mm:ss)
  ticketClass: string;            // FIRST_CLASS, SECOND_CLASS, THIRD_CLASS
  numberOfSeats: number;          // Number of seats booked
  totalPrice: number;             // Total price
  status: string;                 // BOOKED, CANCELLED, EXPIRED, COMPLETED
  passengers: [                   // Array of passengers
    {
      id: number;                 // Passenger ID
      fullName: string;           // Passenger name
      nicOrPassport: string;      // NIC or Passport
      age: number;                // Age
      gender: string;             // MALE, FEMALE, OTHER
    }
  ];
  contactEmail: string;           // Contact email
  contactPhone: string;           // Contact phone
  bookedByName: string;           // Name of person who booked
  bookedByNic: string;            // NIC of person who booked
  bookedAt: string;               // ISO datetime
  cancelledAt: string | null;    // ISO datetime or null
  cancellationReason: string | null; // Cancellation reason or null
  remarks: string | null;         // Additional remarks or null
}
```

### TrainRouteResponse

```typescript
{
  id: number;                     // Route ID
  trainId: number;                // Train ID
  trainNumber: string;            // Train number
  trainName: string;              // Train name
  sourceStation: string;          // Starting station
  destinationStation: string;     // Ending station
  travelDate: string;             // ISO date (YYYY-MM-DD)
  firstClassTotalSeats: number;   // Total first class seats
  firstClassAvailableSeats: number; // Available first class seats
  secondClassTotalSeats: number;  // Total second class seats
  secondClassAvailableSeats: number; // Available second class seats
  thirdClassTotalSeats: number;   // Total third class seats
  thirdClassAvailableSeats: number; // Available third class seats
  firstClassPrice: number;        // First class price
  secondClassPrice: number;       // Second class price
  thirdClassPrice: number;        // Third class price
  active: boolean;                // Route status
  createdDateTime: string;        // ISO datetime
  updatedDateTime: string;        // ISO datetime
}
```

### PassengerRequest

```typescript
{
  fullName: string;               // 2-100 characters
  nicOrPassport: string;          // Valid NIC or Passport format
  age: number;                    // 1-120
  gender: string;                 // MALE, FEMALE, OTHER (optional)
}
```

### Ticket Status Enum

- **BOOKED** - Ticket is active and booked
- **CANCELLED** - Ticket has been cancelled
- **EXPIRED** - Ticket has expired (travel date passed)
- **COMPLETED** - Journey completed

### Ticket Class Enum

- **FIRST_CLASS** - First class seats
- **SECOND_CLASS** - Second class seats
- **THIRD_CLASS** - Third class seats

---

## Notes for Frontend Implementation

### Authentication
- Most ticket booking endpoints can work without authentication
- Admin endpoints require authentication with admin role
- User-specific endpoints (my-bookings) require user authentication
- Implement JWT token handling in Authorization header

### Date/Time Formats
- All dates: ISO 8601 format (YYYY-MM-DD)
- All times: HH:mm:ss format
- All datetimes: ISO 8601 format (YYYY-MM-DDTHH:mm:ss)

### Validation
- Implement client-side validation matching server-side rules
- Display validation errors clearly to users
- NIC format: 9 digits + V/X or 12 digits
- Phone format: 10 digits

### Error Handling
- Check response.code for SUCCESS/FAILED
- Display response.message to users
- Handle 400, 404, 500 status codes appropriately

### Booking Flow
1. Search trains → Display availability
2. Select train and class → Show passenger form
3. Fill passenger details → Validate
4. Submit booking → Display confirmation with reference
5. Email confirmation sent automatically

### Real-time Updates
- Seat availability changes as bookings are made
- Refresh availability before confirming booking
- Display "seats filling fast" warnings

### Cancellation Policy
- Implement cancellation deadline (e.g., 24 hours before departure)
- Show refund information
- Require cancellation reason

---

**End of Documentation**

For any questions or clarifications, please contact the backend development team.

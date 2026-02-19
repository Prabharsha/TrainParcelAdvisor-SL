# Train Parcel Advisor SL - Backend

A comprehensive Spring Boot backend application for Sri Lankan Railway parcel and passenger ticket management system.

## 🚀 Project Overview

**Project Name**: train-parcel-advisor-sl  
**Version**: 1.0.0  
**Group ID**: com.trainadvisor  
**Java Version**: 21  
**Spring Boot Version**: 3.3.4

This application provides:
- **Parcel Management**: Book, track, and manage railway parcel deliveries
- **Passenger Ticket Booking**: Search trains, check availability, and book tickets
- **Station Master Dashboard**: Manage parcels at station level
- **Admin Panel**: Comprehensive system administration

---

## 📋 Features

### Passenger Ticket Booking System (NEW)
✅ Search trains by source, destination, and date  
✅ Real-time seat availability (1st, 2nd, 3rd class)  
✅ Multi-passenger ticket booking  
✅ Booking management (view, cancel)  
✅ Email notifications for bookings  
✅ Booking history by NIC/Email  

### Parcel Management System
✅ Parcel booking with QR code generation  
✅ Real-time parcel tracking  
✅ Price calculation based on weight and distance  
✅ Status updates and notifications  
✅ Station-wise parcel management  

### Administration
✅ User management (Admin, Station Master, Customer)  
✅ Train management  
✅ Station/Destination management  
✅ Train route management with seat inventory  
✅ Dashboard with statistics  

---

## 🛠️ Tech Stack

- **Framework**: Spring Boot 3.3.4
- **Language**: Java 21
- **Database**: MySQL
- **ORM**: JPA/Hibernate
- **Security**: Spring Security with JWT
- **Email**: JavaMail
- **Build Tool**: Gradle
- **Libraries**:
  - Lombok (boilerplate reduction)
  - Apache POI (Excel operations)
  - ZXing (QR code generation)
  - Jakarta Validation (input validation)
  - JWT (authentication)

---

## 📁 Project Structure

```
Backend/
├── src/main/java/org/slrparcelwebbe/
│   ├── config/              # Configuration classes
│   │   ├── SecurityConfig.java
│   │   ├── CorsConfig.java
│   │   └── AuthUser.java
│   ├── controllers/         # REST controllers
│   │   ├── AdminController.java
│   │   ├── TicketController.java
│   │   ├── ParcelController.java
│   │   ├── UserController.java
│   │   └── ...
│   ├── entities/            # JPA entities
│   │   ├── User.java
│   │   ├── Train.java
│   │   ├── TrainRoute.java
│   │   ├── TicketBooking.java
│   │   ├── Passenger.java
│   │   ├── Parcel.java
│   │   └── ...
│   ├── enums/              # Enum types
│   │   ├── UserRole.java
│   │   ├── TicketStatus.java
│   │   ├── TicketClass.java
│   │   └── ...
│   ├── repository/         # Data repositories
│   │   ├── TrainRouteRepository.java
│   │   ├── TicketBookingRepository.java
│   │   └── ...
│   ├── service/            # Business logic
│   │   ├── TrainSearchService.java
│   │   ├── TicketBookingService.java
│   │   └── ...
│   ├── dto/                # Data transfer objects
│   │   ├── request/
│   │   └── response/
│   ├── exceptions/         # Custom exceptions
│   ├── filter/             # Security filters
│   └── utils/              # Utility classes
├── src/main/resources/
│   ├── application.properties
│   └── logback-spring.xml
├── API_DOCUMENTATION.md    # Complete API documentation
├── DATABASE_SCHEMA_UPDATED.md  # Database schema
└── build.gradle
```

---

## 🚦 Getting Started

### Prerequisites

- Java 21 or higher
- MySQL 8.0 or higher
- Gradle 8.x
- IDE (IntelliJ IDEA recommended)

### Database Setup

1. Create MySQL database:
```sql
CREATE DATABASE slr_web;
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/slr_web
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Email Configuration

Update email settings in `application.properties`:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

### Running the Application

#### Using Gradle
```bash
./gradlew bootRun
```

#### Using IDE
Run `SlrParcelWebBeApplication.java` main method

The application will start on: `http://localhost:8082`

---

## 📚 API Documentation

Complete API documentation is available in [API_DOCUMENTATION.md](API_DOCUMENTATION.md)

### Base URL
```
http://localhost:8082/api
```

### Main Endpoints

#### Passenger Ticket Booking
- `POST /tickets/search` - Search available trains
- `GET /tickets/availability/{id}` - Get train availability
- `POST /tickets/book` - Book tickets
- `GET /tickets/booking/{reference}` - Get booking details
- `POST /tickets/cancel` - Cancel booking

#### Admin - Train Routes
- `POST /admin/train-routes` - Create train route
- `GET /admin/train-routes` - Get all routes
- `POST /admin/train-routes/{id}` - Update route
- `GET /admin/bookings` - Get all bookings

#### Parcel Management
- `POST /parcel/book` - Book parcel
- `GET /parcel/track/{trackingNumber}` - Track parcel
- `POST /parcel/calculate` - Calculate charges

See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for complete details.

---

## 🗄️ Database Schema

Complete database schema is available in [DATABASE_SCHEMA_UPDATED.md](DATABASE_SCHEMA_UPDATED.md)

### Key Tables

#### Ticket Booking System
- `train_routes` - Train schedules with seat availability
- `ticket_bookings` - Passenger bookings
- `passengers` - Passenger information

#### Parcel System
- `parcel` - Parcel bookings and tracking
- `parcel_types` - Parcel type configurations

#### Core System
- `user` - User accounts
- `trains` - Train information
- `destinations` - Railway stations
- `price_configs` - Pricing configurations

---

## 🔐 Security

### Authentication
- JWT-based authentication
- Role-based access control (ADMIN, STATION_MASTER, CUSTOMER)
- Password encryption using BCrypt

### Authorization
- Admin endpoints: `/api/admin/**`
- Customer endpoints: `/api/tickets/**`, `/api/parcel/**`
- Station Master endpoints: `/api/station-master/**`

### CORS
Configured to allow requests from frontend applications.

---

## 📧 Email Notifications

### Ticket Booking
- Booking confirmation email sent automatically
- Cancellation notification email
- Includes booking reference, train details, passenger information

### Parcel
- Booking confirmation with QR code
- Status update notifications
- Delivery notifications

---

## 🧪 Testing

Run tests:
```bash
./gradlew test
```

Build without tests:
```bash
./gradlew clean build -x test
```

---

## 📦 Building for Production

### Create JAR file
```bash
./gradlew clean build
```

JAR file will be created at: `build/libs/train-parcel-advisor-sl-1.0.0.jar`

### Run JAR
```bash
java -jar build/libs/train-parcel-advisor-sl-1.0.0.jar
```

---

## 🔧 Configuration

### Application Properties

Key configurations in `application.properties`:

```properties
# Server
server.port=8082
spring.application.name=train-parcel-advisor-sl

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/slr_web
spring.jpa.hibernate.ddl-auto=update

# Email
spring.mail.host=smtp.gmail.com
spring.mail.port=587

# Security
jwt.secret=your_secret_key
jwt.expiration=86400000
```

---

## 🆕 Recent Updates (Version 1.0.0)

### Project Refactoring
✅ Renamed from "SLR-Parcel-Web-BE" to "train-parcel-advisor-sl"  
✅ Updated group ID to "com.trainadvisor"  
✅ Updated version to 1.0.0  

### New Features - Passenger Ticket Booking
✅ Complete ticket booking system  
✅ Train route management  
✅ Seat inventory management  
✅ Real-time availability checking  
✅ Multi-passenger booking support  
✅ Booking cancellation with seat release  
✅ Email notifications  

### New Entities
- `TrainRoute` - Train schedules with seat configurations
- `TicketBooking` - Passenger bookings
- `Passenger` - Passenger information

### New Enums
- `TicketStatus` - BOOKED, CANCELLED, EXPIRED, COMPLETED
- `TicketClass` - FIRST_CLASS, SECOND_CLASS, THIRD_CLASS

### New Services
- `TrainSearchService` - Train search functionality
- `TicketBookingService` - Booking management
- `TrainRouteService` - Route administration

### New Controllers
- `TicketController` - Customer ticket booking APIs
- Enhanced `AdminController` - Train route and booking management

---

## 🐛 Known Issues

None currently reported.

---

## 📈 Future Enhancements

- [ ] Payment gateway integration
- [ ] SMS notifications
- [ ] Seat selection (specific seat numbers)
- [ ] Loyalty program
- [ ] Mobile app APIs
- [ ] Analytics dashboard
- [ ] Train delay notifications
- [ ] Multiple language support

---

## 👥 Team

- Backend Development Team
- Database Administration Team
- QA Team

---

## 📞 Support

For issues or questions:
- Create an issue in the project repository
- Contact the development team
- Email: support@trainadvisor.lk

---

## 📄 License

Proprietary - All rights reserved

---

## 🙏 Acknowledgments

- Spring Boot Framework
- Sri Lanka Railways Department
- All contributors and testers

---

**Version**: 1.0.0  
**Last Updated**: January 21, 2026  
**Status**: Production Ready

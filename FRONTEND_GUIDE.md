# Frontend Implementation Guide - Train Parcel Advisor SL

## 📋 Quick Start Guide for Frontend Development

This document provides everything needed to implement the frontend application for the Train Parcel Advisor SL system.

---

## 🎯 Overview

### System Purpose
A web application for Sri Lankan Railway that manages:
1. **Passenger Ticket Booking** - Search trains, book tickets, manage bookings
2. **Parcel Services** - Book and track parcel deliveries
3. **Administration** - Manage trains, routes, users, and system configuration

### Backend Details
- **Base URL**: `http://localhost:8082/api`
- **Technology**: Spring Boot 3.3.4, Java 21
- **Database**: MySQL
- **Authentication**: JWT-based

---

## 📚 Essential Documentation

### 1. API Documentation
**File**: `API_DOCUMENTATION.md`
- Complete API endpoint specifications
- Request/response examples
- Validation rules
- Error handling
- All data models

### 2. Database Schema
**File**: `DATABASE_SCHEMA_UPDATED.md`
- Complete entity relationships
- Field descriptions
- Business logic constraints

### 3. Project README
**File**: `README.md`
- Project overview
- Architecture details
- Setup instructions

---

## 🚀 Key Features to Implement

### 1. Passenger Ticket Booking (Priority 1)

#### User Journey
```
Home → Search Trains → View Results → Select Train/Class → 
Enter Passenger Details → Confirm Booking → Receive Confirmation
```

#### Required Pages

**a) Train Search Page**
- Form: Source Station, Destination Station, Travel Date
- API: `POST /api/tickets/search`
- Display: List of available trains with class-wise availability

**b) Train Details/Booking Page**
- Show selected train details
- Display seat availability per class
- Show pricing per class
- Passenger information form (multiple passengers)
- API: `POST /api/tickets/book`

**c) Booking Confirmation Page**
- Display booking reference (prominently)
- Show all booking details
- Print/Download option
- Email confirmation sent automatically

**d) Booking Management**
- Search booking by reference: `GET /api/tickets/booking/{reference}`
- View booking history by NIC: `GET /api/tickets/bookings/nic/{nic}`
- View booking history by Email: `GET /api/tickets/bookings/email/{email}`
- Cancel booking: `POST /api/tickets/cancel`

**e) My Bookings (Authenticated Users)**
- API: `GET /api/tickets/my-bookings`
- List all user's bookings
- Filter by status (Booked, Cancelled, Completed)

---

### 2. Admin Panel (Priority 2)

#### Train Route Management

**a) Create Train Route**
- Form with all required fields
- API: `POST /api/admin/train-routes`
- Fields: Train, Stations, Date, Seat Configuration, Pricing

**b) Manage Train Routes**
- List all routes: `GET /api/admin/train-routes`
- Edit route: `POST /api/admin/train-routes/{id}`
- Change status: `GET /api/admin/train-routes/{id}/status`
- Delete route: `GET /api/admin/train-routes/delete/{id}`

**c) View All Bookings**
- API: `GET /api/admin/bookings`
- Display table with filters (date, status, train)
- Export functionality

---

### 3. Parcel Management (Existing - Integrate)

The existing parcel management APIs remain unchanged. Integrate with frontend as needed.

---

## 🎨 UI/UX Recommendations

### Design Principles
1. **Mobile-First**: Responsive design for all screen sizes
2. **Accessibility**: WCAG 2.1 AA compliance
3. **Performance**: Fast loading, optimized images
4. **User-Friendly**: Clear CTAs, helpful error messages

### Color Scheme (Sri Lanka Railways)
- Primary: #0066CC (Railway Blue)
- Secondary: #FF6600 (Orange)
- Success: #28A745 (Green)
- Warning: #FFC107 (Amber)
- Danger: #DC3545 (Red)

### Key Components to Build

1. **Train Search Component**
   - Station dropdown (autocomplete)
   - Date picker (with validation)
   - Search button

2. **Train Card Component**
   - Train details (number, name, times)
   - Availability badges per class
   - Price display
   - "Book Now" button

3. **Passenger Form Component**
   - Dynamic fields (add/remove passengers)
   - Validation (NIC/Passport format)
   - Age and gender fields

4. **Booking Summary Component**
   - Train details
   - Passenger list
   - Total price calculation
   - Terms acceptance

5. **Booking Confirmation Component**
   - Large booking reference display
   - QR code (future enhancement)
   - Print functionality
   - Email resend option

---

## 🔐 Authentication & Authorization

### User Roles
1. **Guest** - Can search and book tickets (no login required)
2. **Customer** - Registered user with booking history
3. **Station Master** - Manage parcels at station level
4. **Admin** - Full system access

### Implementation
```javascript
// Store JWT token after login
localStorage.setItem('token', response.data.token);

// Add to request headers
headers: {
  'Authorization': `Bearer ${token}`,
  'Content-Type': 'application/json'
}

// Protected routes
<ProtectedRoute role="ADMIN" component={AdminPanel} />
```

---

## 📋 Form Validations

### Passenger Booking Form

```javascript
const validations = {
  fullName: {
    required: true,
    minLength: 2,
    maxLength: 100
  },
  nicOrPassport: {
    required: true,
    pattern: /^[0-9]{9}[vVxX]?$|^[0-9]{12}$|^[A-Z]{1,2}[0-9]{7}$/,
    message: "Invalid NIC or Passport format"
  },
  age: {
    required: true,
    min: 1,
    max: 120
  },
  contactEmail: {
    required: true,
    pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  },
  contactPhone: {
    required: true,
    pattern: /^[0-9]{10}$/,
    message: "Phone must be 10 digits"
  }
};
```

---

## 🌐 API Integration Examples

### 1. Search Trains

```javascript
async function searchTrains(searchData) {
  try {
    const response = await axios.post(
      'http://localhost:8082/api/tickets/search',
      {
        sourceStation: searchData.from,
        destinationStation: searchData.to,
        travelDate: searchData.date // Format: YYYY-MM-DD
      }
    );
    
    if (response.data.code === 'SUCCESS') {
      return response.data.data; // Array of trains
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('Search failed:', error);
    throw error;
  }
}
```

### 2. Book Ticket

```javascript
async function bookTicket(bookingData) {
  try {
    const response = await axios.post(
      'http://localhost:8082/api/tickets/book',
      {
        trainRouteId: bookingData.trainRouteId,
        ticketClass: bookingData.class, // 'FIRST_CLASS', 'SECOND_CLASS', 'THIRD_CLASS'
        numberOfSeats: bookingData.passengers.length,
        passengers: bookingData.passengers.map(p => ({
          fullName: p.name,
          nicOrPassport: p.nic,
          age: p.age,
          gender: p.gender
        })),
        contactEmail: bookingData.email,
        contactPhone: bookingData.phone,
        bookedByName: bookingData.bookerName,
        bookedByNic: bookingData.bookerNic,
        remarks: bookingData.remarks || ''
      }
    );
    
    if (response.data.code === 'SUCCESS') {
      return response.data.data; // Booking details with reference
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('Booking failed:', error);
    throw error;
  }
}
```

### 3. Get Booking Details

```javascript
async function getBooking(reference) {
  try {
    const response = await axios.get(
      `http://localhost:8082/api/tickets/booking/${reference}`
    );
    
    if (response.data.code === 'SUCCESS') {
      return response.data.data;
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('Fetch booking failed:', error);
    throw error;
  }
}
```

### 4. Cancel Booking

```javascript
async function cancelBooking(reference, reason) {
  try {
    const response = await axios.post(
      'http://localhost:8082/api/tickets/cancel',
      {
        bookingReference: reference,
        cancellationReason: reason,
        cancelledBy: 'Customer' // Or user name
      }
    );
    
    if (response.data.code === 'SUCCESS') {
      return response.data.data;
    } else {
      throw new Error(response.data.message);
    }
  } catch (error) {
    console.error('Cancellation failed:', error);
    throw error;
  }
}
```

---

## ⚠️ Error Handling

### Common Error Scenarios

```javascript
function handleApiError(error) {
  if (error.response) {
    // Server responded with error
    const { status, data } = error.response;
    
    switch (status) {
      case 400:
        // Validation or business logic error
        showError(data.message);
        break;
      case 404:
        // Resource not found
        showError('Resource not found');
        break;
      case 500:
        // Server error
        showError('Server error. Please try again later.');
        break;
      default:
        showError('An error occurred');
    }
  } else if (error.request) {
    // Request made but no response
    showError('Network error. Please check your connection.');
  } else {
    // Something else happened
    showError('An unexpected error occurred');
  }
}
```

---

## 🎯 User Experience Guidelines

### Booking Flow UX

1. **Search Results**
   - Show "No trains available" message if empty
   - Display availability badges (Available/Limited/Sold Out)
   - Sort options (time, price, availability)

2. **Passenger Entry**
   - Pre-fill booker details in first passenger
   - Copy details button for multiple bookings
   - Real-time validation feedback
   - Character counters where applicable

3. **Confirmation**
   - Success animation
   - Prominent booking reference
   - Clear next steps
   - Option to book another ticket

4. **Loading States**
   - Show loading spinner during API calls
   - Disable submit buttons during processing
   - Progress indicators for multi-step forms

5. **Error Handling**
   - Clear, user-friendly error messages
   - Suggestions for resolution
   - Retry options where applicable

---

## 📱 Responsive Design Breakpoints

```css
/* Mobile First */
@media (min-width: 576px) { /* Small devices */ }
@media (min-width: 768px) { /* Tablets */ }
@media (min-width: 992px) { /* Desktops */ }
@media (min-width: 1200px) { /* Large desktops */ }
```

---

## 🔍 Testing Checklist

### Functionality Testing
- [ ] Search trains with valid data
- [ ] Handle no results scenario
- [ ] Book single passenger ticket
- [ ] Book multiple passenger tickets
- [ ] Validate all form fields
- [ ] Cancel booking
- [ ] View booking history
- [ ] Admin route management

### Edge Cases
- [ ] Search for past dates (should error)
- [ ] Book with insufficient seats
- [ ] Duplicate NIC in passengers
- [ ] Cancel already cancelled booking
- [ ] Invalid booking reference lookup

### Browser Testing
- [ ] Chrome
- [ ] Firefox
- [ ] Safari
- [ ] Edge

### Device Testing
- [ ] Mobile phones
- [ ] Tablets
- [ ] Desktops

---

## 📦 Recommended Tech Stack

### Frontend Framework Options
1. **Next.js** (Recommended)
   - Server-side rendering
   - Great performance
   - SEO friendly

2. **React.js**
   - Large ecosystem
   - Component reusability
   - Good for SPAs

3. **Vue.js**
   - Easy learning curve
   - Good documentation
   - Flexible

### Essential Libraries

```json
{
  "axios": "^1.6.0",           // HTTP client
  "react-hook-form": "^7.49.0", // Form handling
  "yup": "^1.3.3",             // Validation
  "react-query": "^3.39.3",     // Data fetching
  "date-fns": "^2.30.0",        // Date manipulation
  "react-toastify": "^9.1.3",   // Notifications
  "react-router-dom": "^6.20.0" // Routing
}
```

---

## 🚀 Getting Started - Quick Steps

1. **Setup Development Environment**
   ```bash
   npx create-next-app@latest train-advisor-frontend
   cd train-advisor-frontend
   npm install axios react-hook-form yup
   ```

2. **Create API Service**
   ```javascript
   // services/api.js
   import axios from 'axios';
   
   const API_BASE_URL = 'http://localhost:8082/api';
   
   export const api = axios.create({
     baseURL: API_BASE_URL,
     headers: {
       'Content-Type': 'application/json'
     }
   });
   ```

3. **Implement First Feature**
   - Start with train search page
   - Test with API
   - Build incrementally

4. **Refer to Documentation**
   - API_DOCUMENTATION.md for all endpoints
   - Test each API as you implement
   - Handle errors gracefully

---

## 📞 Support & Communication

### Questions?
- Review API_DOCUMENTATION.md thoroughly
- Check DATABASE_SCHEMA_UPDATED.md for data relationships
- Test APIs using Postman/Thunder Client

### Backend Team Contact
- For API issues or clarifications
- For adding new endpoints if needed
- For understanding business logic

---

## ✅ Implementation Checklist

### Phase 1: Core Booking (Week 1-2)
- [ ] Train search page
- [ ] Search results display
- [ ] Booking form
- [ ] Booking confirmation
- [ ] View booking details

### Phase 2: Booking Management (Week 3)
- [ ] Booking history (NIC/Email)
- [ ] Cancel booking
- [ ] My bookings (authenticated)
- [ ] Print booking

### Phase 3: Admin Panel (Week 4)
- [ ] Login/Authentication
- [ ] Train route management
- [ ] View all bookings
- [ ] Dashboard

### Phase 4: Polish (Week 5)
- [ ] Error handling
- [ ] Loading states
- [ ] Responsive design
- [ ] Testing
- [ ] Documentation

---

## 🎓 Best Practices

1. **State Management**
   - Use React Context or Redux for global state
   - Keep component state local when possible

2. **Code Organization**
   - Separate components, services, utilities
   - Use consistent naming conventions
   - Comment complex logic

3. **Performance**
   - Lazy load components
   - Optimize images
   - Minimize API calls
   - Cache where appropriate

4. **Security**
   - Never store sensitive data in localStorage (except JWT)
   - Validate all inputs
   - Use HTTPS in production
   - Implement CSRF protection

---

## 📈 Success Metrics

Track these metrics in your implementation:
- Search to booking conversion rate
- Average booking time
- Error rate
- Page load times
- User satisfaction scores

---

**Ready to Start!**

You have everything needed:
✅ Complete API documentation  
✅ Database schema  
✅ Example code snippets  
✅ Validation rules  
✅ Error handling guidelines  

**Next Steps:**
1. Read API_DOCUMENTATION.md completely
2. Test all APIs with Postman
3. Design your UI/UX
4. Start implementation!

Good luck! 🚀

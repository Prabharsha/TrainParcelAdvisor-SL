# 🚀 Quick Reference - Train Parcel Advisor SL

## 📌 Essential Information

**Project Name:** train-parcel-advisor-sl  
**Version:** 1.0.0  
**Base URL:** http://localhost:8082/api  
**Port:** 8082  

---

## 🔑 Key Endpoints

### Ticket Booking (Customer)
```
POST   /api/tickets/search              - Search trains
GET    /api/tickets/availability/{id}   - Get availability
POST   /api/tickets/book                - Book ticket
GET    /api/tickets/booking/{ref}       - Get booking
POST   /api/tickets/cancel              - Cancel booking
GET    /api/tickets/bookings/nic/{nic}  - Get by NIC
```

### Admin Routes
```
POST   /api/admin/train-routes          - Create route
GET    /api/admin/train-routes          - Get all routes
POST   /api/admin/train-routes/{id}     - Update route
GET    /api/admin/bookings              - Get all bookings
```

---

## 📋 Request Examples

### Search Trains
```json
POST /api/tickets/search
{
  "sourceStation": "Colombo Fort",
  "destinationStation": "Kandy",
  "travelDate": "2024-12-31"
}
```

### Book Ticket
```json
POST /api/tickets/book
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
    }
  ],
  "contactEmail": "john@example.com",
  "contactPhone": "0771234567",
  "bookedByName": "John Doe",
  "bookedByNic": "123456789V"
}
```

---

## 🎨 Ticket Classes

```
FIRST_CLASS   - 1st Class
SECOND_CLASS  - 2nd Class
THIRD_CLASS   - 3rd Class
```

---

## 📊 Ticket Status

```
BOOKED      - Active booking
CANCELLED   - Cancelled by user
EXPIRED     - Past travel date
COMPLETED   - Journey completed
```

---

## ✅ Validation Rules

**NIC Format:**
- 9 digits + V/X (old format)
- 12 digits (new format)
- Pattern: `^[0-9]{9}[vVxX]?$|^[0-9]{12}$`

**Phone Format:**
- Exactly 10 digits
- Pattern: `^[0-9]{10}$`

**Email Format:**
- Standard email validation

**Age:**
- Min: 1, Max: 120

**Seats:**
- Min: 1, Max: 10 per booking

**Passenger Count:**
- Must match number of seats

---

## 🔐 Response Format

### Success
```json
{
  "code": "SUCCESS",
  "message": "Operation successful",
  "data": { /* response data */ }
}
```

### Error
```json
{
  "code": "FAILED",
  "message": "Error description",
  "data": null
}
```

---

## 🗂️ File Structure

```
Backend/
├── API_DOCUMENTATION.md          ← Complete API specs
├── DATABASE_SCHEMA_UPDATED.md    ← Database schema
├── FRONTEND_GUIDE.md             ← Frontend integration
├── PROJECT_SUMMARY.md            ← Enhancement summary
├── README.md                     ← Project overview
└── src/main/java/org/slrparcelwebbe/
    ├── controllers/
    │   ├── TicketController.java
    │   └── AdminController.java
    ├── entities/
    │   ├── TrainRoute.java
    │   ├── TicketBooking.java
    │   └── Passenger.java
    ├── services/
    │   ├── TrainSearchService.java
    │   ├── TicketBookingService.java
    │   └── TrainRouteService.java
    └── repository/
        ├── TrainRouteRepository.java
        ├── TicketBookingRepository.java
        └── PassengerRepository.java
```

---

## 🎯 Implementation Priority

### Phase 1 (Week 1-2)
1. Train search page
2. Search results display
3. Booking form
4. Confirmation page

### Phase 2 (Week 3)
1. Booking lookup
2. Booking history
3. Cancel booking

### Phase 3 (Week 4)
1. Admin login
2. Route management
3. Booking list

---

## 📧 Email Notifications

**Sent Automatically:**
- Booking confirmation (with details)
- Cancellation notification

**Template:**
```
Subject: Booking Confirmation - {REFERENCE}

Your ticket has been booked!
Reference: {REFERENCE}
Train: {NAME} ({NUMBER})
From: {SOURCE}
To: {DESTINATION}
Date: {DATE}
Time: {TIME}
Class: {CLASS}
Seats: {COUNT}
Price: LKR {AMOUNT}
```

---

## 🐛 Common Issues & Solutions

**Issue:** Insufficient seats
**Solution:** Check availability before showing booking form

**Issue:** Validation errors
**Solution:** Match frontend validation with backend rules

**Issue:** NIC format error
**Solution:** Support both old (9+V) and new (12 digit) formats

**Issue:** Email not sending
**Solution:** Check SMTP configuration in application.properties

---

## 🔧 Configuration

### Database
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/slr_web
spring.datasource.username=root
spring.datasource.password=password
```

### Email
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

---

## 📱 Testing Checklist

### Happy Path
- [ ] Search trains
- [ ] View results
- [ ] Book ticket
- [ ] View booking
- [ ] Cancel booking

### Edge Cases
- [ ] No trains found
- [ ] Insufficient seats
- [ ] Invalid NIC format
- [ ] Duplicate passengers
- [ ] Past date booking

---

## 🚀 Quick Start

### Backend
```bash
cd Backend
./gradlew bootRun
```
Server starts at: http://localhost:8082

### Test API
```bash
# Search trains
curl -X POST http://localhost:8082/api/tickets/search \
  -H "Content-Type: application/json" \
  -d '{"sourceStation":"Colombo","destinationStation":"Kandy","travelDate":"2024-12-31"}'
```

---

## 📚 Documentation Map

| File | Purpose |
|------|---------|
| **API_DOCUMENTATION.md** | All API endpoints, requests, responses |
| **DATABASE_SCHEMA_UPDATED.md** | Database structure, relationships |
| **FRONTEND_GUIDE.md** | Frontend implementation guide |
| **PROJECT_SUMMARY.md** | What was built and why |
| **README.md** | Project setup and overview |
| **QUICK_REFERENCE.md** | This file - quick lookups |

---

## 💡 Pro Tips

1. **Always validate on frontend** - Match backend rules
2. **Handle loading states** - Show spinners during API calls
3. **Cache wisely** - Cache train lists, not availability
4. **Error messages** - Use response.message from API
5. **Test edge cases** - Not just happy path
6. **Mobile first** - Design for mobile, scale up
7. **Booking reference** - Make it prominent and copyable

---

## 🎨 UI Element Suggestions

**Search Form:**
- Station autocomplete dropdowns
- Date picker (min: today)
- Large search button

**Train Card:**
- Train number & name prominent
- Departure/arrival times
- Class availability badges
- Price per class
- "Book Now" CTA

**Booking Form:**
- Passenger fields (dynamic add/remove)
- Real-time validation
- Summary sidebar with price
- Clear terms & conditions

**Confirmation:**
- Large booking reference
- Print button
- "Book another" button
- Share/email option

---

## 🔍 Debug Checklist

Problem solving steps:

1. **Check API response**
   - Is response.code = "SUCCESS"?
   - What's in response.data?
   - Any error in response.message?

2. **Verify request**
   - Correct endpoint?
   - Correct HTTP method?
   - Valid JSON format?
   - All required fields present?

3. **Check validation**
   - NIC format correct?
   - Phone 10 digits?
   - Valid email?
   - Date not in past?

4. **Review logs**
   - Backend console logs
   - Browser console errors
   - Network tab in DevTools

---

## 📞 Need Help?

1. **Read docs first:**
   - API_DOCUMENTATION.md for endpoints
   - FRONTEND_GUIDE.md for implementation

2. **Test with Postman:**
   - Verify API works independently
   - Check exact error messages

3. **Contact backend team:**
   - For API issues
   - For business logic questions
   - For new endpoint requests

---

## ✅ Pre-Launch Checklist

- [ ] All APIs tested
- [ ] Error handling complete
- [ ] Loading states implemented
- [ ] Responsive on all devices
- [ ] Form validations match backend
- [ ] Email notifications working
- [ ] Booking reference easy to copy
- [ ] Print functionality works
- [ ] Cancel booking works
- [ ] Admin panel secured

---

## 🎯 Success Metrics

Track these:
- Booking completion rate
- Average booking time
- Search to booking conversion
- Error rate per endpoint
- User satisfaction score

---

**Ready to Build! 🚀**

Everything you need is documented.
Start with train search, test thoroughly, iterate quickly.

Good luck! 🎉

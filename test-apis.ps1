# Step 1: Register Admin
Write-Host "=== 1. Register Admin ===" -ForegroundColor Cyan
$body = '{"username":"admin","password":"Admin@123","email":"admin@trainparcel.lk","fullName":"System Admin","nic":"200012345678","mobileNumber":"0771234567","role":"ADMIN","station":"COLOMBO_FORT"}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/admin/register" -Method POST -ContentType "application/json" -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
}

# Step 2: Login
Write-Host "`n=== 2. Login ===" -ForegroundColor Cyan
$body = '{"username":"admin","password":"Admin@123"}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/user/login" -Method POST -ContentType "application/json" -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
    $token = $r.data.token
    Write-Host "Token: $($token.Substring(0,30))..." -ForegroundColor Yellow
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
    $token = $null
}

$authHeader = @{ "Content-Type" = "application/json" }
if ($token) { $authHeader["Authorization"] = "Bearer $token" }

# Step 3: Public Endpoints
Write-Host "`n=== 3. Get Trains (public) ===" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/user/trains" -Method GET
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== 4. Get Destinations (public) ===" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/user/destinations" -Method GET
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== 5. Get Parcel Types (public) ===" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/user/parcel-types" -Method GET
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 4: Add Stations (Admin)
Write-Host "`n=== 6. Add Station: Colombo ===" -ForegroundColor Cyan
$body = '{"code":"CMB","name":"Colombo Fort","distanceMultiplier":1.0,"description":"Main station","active":true}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/admin/stations" -Method POST -Headers $authHeader -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
}

Write-Host "`n=== 7. Add Station: Kandy ===" -ForegroundColor Cyan
$body = '{"code":"KDY","name":"Kandy","distanceMultiplier":3.5,"description":"Central province","active":true}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/admin/stations" -Method POST -Headers $authHeader -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
}

# Step 5: Add Trains (Admin)
Write-Host "`n=== 8. Add Train: Udarata Menike ===" -ForegroundColor Cyan
$body = '{"trainNumber":"T001","name":"Udarata Menike","departureTime":"06:00:00","arrivalTime":"10:30:00","departureStation":"CMB","destinationStation":"KDY","active":true}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/admin/trains" -Method POST -Headers $authHeader -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
}

# Step 6: Admin Dashboard
Write-Host "`n=== 9. Admin Dashboard ===" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/admin/dashboard" -Method GET -Headers $authHeader
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== 10. Get Users ===" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/admin/users" -Method GET -Headers $authHeader
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
}

# Step 7: Ticket Calculate
Write-Host "`n=== 11. Calculate Ticket Fare ===" -ForegroundColor Cyan
$body = '{"originStation":"CMB","destinationStation":"KDY","numberOfPassengers":2,"seatClass":"SECOND"}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/ticket/calculate" -Method POST -ContentType "application/json" -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
}

# Step 8: Ticket Book
Write-Host "`n=== 12. Book Ticket ===" -ForegroundColor Cyan
$body = '{"passengerName":"John Silva","passengerNic":"200012345678","passengerMobile":"0771234567","passengerEmail":"john@example.com","originStation":"CMB","destinationStation":"KDY","trainNumber":"T001","travelDate":"2026-03-20","numberOfPassengers":2,"seatClass":"SECOND"}'
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/ticket/book" -Method POST -ContentType "application/json" -Body $body
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
    $bookingRef = $r.data.bookingReference
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
    $bookingRef = $null
}

# Step 9: Track Ticket
if ($bookingRef) {
    Write-Host "`n=== 13. Track Ticket ===" -ForegroundColor Cyan
    try {
        $r = Invoke-RestMethod -Uri "http://localhost:8082/api/ticket/track/$bookingRef" -Method GET
        Write-Host "PASS" -ForegroundColor Green
        Write-Host ($r | ConvertTo-Json -Depth 3)
    } catch {
        Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    }

    Write-Host "`n=== 14. My Bookings ===" -ForegroundColor Cyan
    try {
        $r = Invoke-RestMethod -Uri "http://localhost:8082/api/ticket/my-bookings/200012345678" -Method GET
        Write-Host "PASS" -ForegroundColor Green
        Write-Host ($r | ConvertTo-Json -Depth 3)
    } catch {
        Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Step 10: Station Master
Write-Host "`n=== 15. Station Master Dashboard ===" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8082/api/station-master/dashboard/CMB" -Method GET -Headers $authHeader
    Write-Host "PASS" -ForegroundColor Green
    Write-Host ($r | ConvertTo-Json -Depth 3)
} catch {
    Write-Host "FAIL: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n========== ALL TESTS COMPLETE ==========" -ForegroundColor Cyan

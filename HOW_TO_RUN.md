# How to Run the Project

## ✅ You Have Java and Maven Installed!

But they're not in your system PATH. Here's how to run the project:

## Option 1: Use the PowerShell Script (EASIEST)

1. **Open PowerShell** in the project root directory
2. **Run this command:**
   ```powershell
   powershell -ExecutionPolicy Bypass -File start-services.ps1
   ```
3. **Wait** for 6 PowerShell windows to open (one for each service)
4. **Wait** for all services to start (look for "Started [ServiceName]Application")
5. **Test** the booking endpoint

## Option 2: Manual Start (6 Separate Windows)

Open 6 PowerShell windows and run these commands:

### Window 1 - User Service
```powershell
cd F:\Academic\Projects\smart_travel_booking_platform\user-service
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$env:Path = "C:\Program Files\Apache\maven\bin;$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

### Window 2 - Flight Service
```powershell
cd F:\Academic\Projects\smart_travel_booking_platform\flight-service
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$env:Path = "C:\Program Files\Apache\maven\bin;$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

### Window 3 - Hotel Service
```powershell
cd F:\Academic\Projects\smart_travel_booking_platform\hotel-service
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$env:Path = "C:\Program Files\Apache\maven\bin;$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

### Window 4 - Notification Service
```powershell
cd F:\Academic\Projects\smart_travel_booking_platform\notification-service
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$env:Path = "C:\Program Files\Apache\maven\bin;$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

### Window 5 - Payment Service
```powershell
cd F:\Academic\Projects\smart_travel_booking_platform\payment-service
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$env:Path = "C:\Program Files\Apache\maven\bin;$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

### Window 6 - Booking Service
```powershell
cd F:\Academic\Projects\smart_travel_booking_platform\booking-service
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
$env:Path = "C:\Program Files\Apache\maven\bin;$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

## Option 3: Fix PATH Permanently (RECOMMENDED)

To avoid setting paths every time:

1. **Open System Properties**:
   - Press `Win + X` → System → Advanced system settings
   - Click "Environment Variables"

2. **Add JAVA_HOME** (System Variables):
   - Click "New"
   - Variable name: `JAVA_HOME`
   - Variable value: `C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot`
   - Click OK

3. **Edit Path** (System Variables):
   - Select "Path" → Click "Edit"
   - Click "New" and add: `C:\Program Files\Apache\maven\bin`
   - Click "New" and add: `%JAVA_HOME%\bin`
   - Click OK on all windows

4. **Restart PowerShell/IDE**

5. **Then you can simply run:**
   ```powershell
   cd user-service
   mvn spring-boot:run
   ```

## Testing the Services

Once all services are running, test with:

### Test Individual Services
```powershell
# User Service
curl http://localhost:8081/api/users/1

# Flight Service
curl http://localhost:8082/api/flights/200

# Hotel Service
curl http://localhost:8083/api/hotels/55
```

### Test Complete Booking Flow
```powershell
curl -X POST http://localhost:8084/api/bookings `
  -H "Content-Type: application/json" `
  -d '{\"userId\":1,\"flightId\":200,\"hotelId\":55,\"travelDate\":\"2025-01-10\"}'
```

Or use Postman:
1. Import `postman-collection.json`
2. Run "Create Booking (Full Flow)"

## What to Look For

When services start successfully, you'll see:
```
Started UserServiceApplication in X.XXX seconds
Started FlightServiceApplication in X.XXX seconds
Started HotelServiceApplication in X.XXX seconds
Started NotificationServiceApplication in X.XXX seconds
Started PaymentServiceApplication in X.XXX seconds
Started BookingServiceApplication in X.XXX seconds
```

## Troubleshooting

### Services won't start
- Make sure no other application is using ports 8081-8086
- Check if Java and Maven paths are correct
- Try closing and reopening PowerShell

### "Port already in use"
```powershell
# Find and kill process using port 8081
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### Maven build errors
```powershell
# Clean and rebuild
mvn clean install
```

## Quick Commands Reference

```powershell
# Check Java
java -version

# Check Maven
mvn --version

# Build without running
mvn clean install

# Run a single service
mvn spring-boot:run

# Stop a service
Ctrl + C in the terminal
```

---

**Ready to run? Use Option 1 (PowerShell script) - it's the easiest!**

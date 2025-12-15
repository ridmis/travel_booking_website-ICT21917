# Installation Guide - Prerequisites

Before running the Smart Travel Booking Platform, you need to install Java and Maven.

## Step 1: Install Java 17 or Higher

### Option A: Using Chocolatey (Recommended for Windows)

1. **Install Chocolatey** (if not already installed):
   - Open PowerShell as Administrator
   - Run:
   ```powershell
   Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
   ```

2. **Install Java 17**:
   ```powershell
   choco install openjdk17 -y
   ```

3. **Verify Installation**:
   ```powershell
   java -version
   ```
   Should show: `openjdk version "17.x.x"`

### Option B: Manual Installation

1. **Download Java 17**:
   - Go to: https://adoptium.net/temurin/releases/
   - Select: Version 17 (LTS), Windows, x64
   - Download the .msi installer

2. **Install**:
   - Run the downloaded .msi file
   - Follow the installation wizard
   - Make sure "Set JAVA_HOME variable" is checked
   - Make sure "Add to PATH" is checked

3. **Verify Installation**:
   - Open a NEW PowerShell window
   - Run: `java -version`

### Option C: Using Scoop

1. **Install Scoop** (if not already installed):
   ```powershell
   Set-ExecutionPolicy RemoteSigned -Scope CurrentUser
   irm get.scoop.sh | iex
   ```

2. **Install Java 17**:
   ```powershell
   scoop bucket add java
   scoop install openjdk17
   ```

3. **Verify**:
   ```powershell
   java -version
   ```

## Step 2: Install Maven

### Option A: Using Chocolatey (Recommended)

```powershell
choco install maven -y
```

### Option B: Manual Installation

1. **Download Maven**:
   - Go to: https://maven.apache.org/download.cgi
   - Download: apache-maven-3.9.x-bin.zip

2. **Extract**:
   - Extract to: `C:\Program Files\Apache\maven`

3. **Set Environment Variables**:
   - Open System Properties → Environment Variables
   - Add System Variable:
     - Name: `MAVEN_HOME`
     - Value: `C:\Program Files\Apache\maven`
   - Edit System Variable `Path`:
     - Add: `%MAVEN_HOME%\bin`

4. **Verify Installation**:
   - Open a NEW PowerShell window
   - Run: `mvn --version`

### Option C: Using Scoop

```powershell
scoop install maven
```

## Step 3: Verify Both Installations

Open a NEW PowerShell window and run:

```powershell
java -version
mvn --version
```

You should see:
```
openjdk version "17.x.x"
...
Apache Maven 3.9.x
```

## Step 4: Run the Project

Once Java and Maven are installed, you can run the services:

### Option A: Run All Services Automatically

```powershell
.\RUN_ALL_SERVICES.bat
```

### Option B: Run Services Manually

Open 6 PowerShell windows and run:

**Window 1 - User Service:**
```powershell
cd user-service
mvn spring-boot:run
```

**Window 2 - Flight Service:**
```powershell
cd flight-service
mvn spring-boot:run
```

**Window 3 - Hotel Service:**
```powershell
cd hotel-service
mvn spring-boot:run
```

**Window 4 - Notification Service:**
```powershell
cd notification-service
mvn spring-boot:run
```

**Window 5 - Payment Service:**
```powershell
cd payment-service
mvn spring-boot:run
```

**Window 6 - Booking Service:**
```powershell
cd booking-service
mvn spring-boot:run
```

## Step 5: Test the Services

Wait for all services to start (you'll see "Started [ServiceName]Application" in each window).

Then test:

```powershell
# Test User Service
curl http://localhost:8081/api/users/1

# Test Flight Service
curl http://localhost:8082/api/flights/200

# Test Hotel Service
curl http://localhost:8083/api/hotels/55

# Create a booking (full flow)
curl -X POST http://localhost:8084/api/bookings -H "Content-Type: application/json" -d '{\"userId\":1,\"flightId\":200,\"hotelId\":55,\"travelDate\":\"2025-01-10\"}'
```

## Troubleshooting

### Issue: "mvn is not recognized"
**Solution:** 
- Maven is not installed or not in PATH
- Close and reopen PowerShell after installation
- Verify with: `mvn --version`

### Issue: "java is not recognized"
**Solution:**
- Java is not installed or not in PATH
- Close and reopen PowerShell after installation
- Verify with: `java -version`

### Issue: "JAVA_HOME is not set"
**Solution:**
- Set JAVA_HOME environment variable
- Point it to your Java installation directory
- Example: `C:\Program Files\Eclipse Adoptium\jdk-17.0.x`

### Issue: Port already in use
**Solution:**
```powershell
# Find process using port 8081
netstat -ano | findstr :8081

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### Issue: Maven build fails
**Solution:**
```powershell
# Clean and rebuild
mvn clean install -U
```

## Quick Installation Commands (Summary)

If you have Chocolatey installed:

```powershell
# Install both Java and Maven
choco install openjdk17 maven -y

# Verify
java -version
mvn --version

# Run the project
.\RUN_ALL_SERVICES.bat
```

## Alternative: Use Maven Wrapper (No Maven Installation Required)

If you don't want to install Maven globally, you can use Maven Wrapper:

1. **Generate Maven Wrapper** (run once in project root):
```powershell
mvn -N wrapper:wrapper
```

2. **Run services using wrapper**:
```powershell
# Windows
cd user-service
.\mvnw.cmd spring-boot:run
```

## Need Help?

- Java Installation: https://adoptium.net/installation/
- Maven Installation: https://maven.apache.org/install.html
- Chocolatey: https://chocolatey.org/install
- Scoop: https://scoop.sh/

---

**After installation, return to QUICK_START.md to run the project!**

# ParkSmart - Smart Parking Management System

**Course:** Java and Web Programming Practical (26MCA1L211)  
**Student:** Arya T C (26MCAD10)

ParkSmart is a Java web application prototype for managing parking users, spaces, bookings, tickets, and checkout. It demonstrates all four practical phases: Java entities and validation, packages/interfaces/exceptions, HTML/CSS/JavaScript/JSON, and server-side Java web request and session handling.

## Features

- Driver registration and login, plus sample driver and administrator accounts.
- A 21-spot sample facility with three floors, vehicle categories, hourly rates, and EV charging spaces.
- Live spot availability, floor filters, reservation, digital ticket history, and checkout fee calculation.
- JSON spot endpoint at `/api/slots`.
- Server-side validation, custom exceptions, and protection for dashboard, parking, and ticket pages.
- Logout, session expiry after 30 minutes of inactivity, and cache prevention on private pages.
- Responsive pages with keyboard-friendly demo account buttons and show/hide password control.

## Requirements

- JDK 17 or newer, available on `PATH` or configured with `JAVA_HOME`.
- Windows for the included `.bat` launch scripts.
- A modern browser.
- Apache Tomcat 8.5 or 9 is optional for the WAR deployment path. The Servlet code uses `javax.servlet` APIs.

The demo stores users, parking spaces, tickets, and sessions in memory. The data resets when the server stops. There is no database connection or real payment service in this course prototype. Demo passwords are for local classroom use only.

## Run the project

1. Extract `SmartParkingSystem.zip` to a folder.
2. Open the `SmartParkingSystem` folder.
3. Double-click `run.bat`, or open Command Prompt in the folder and run `run.bat`.
4. Keep the command window open and visit the browser address printed by Java (usually **http://localhost:8080**).
5. Use the navigation to sign in, inspect parking, book a spot, and view tickets.
6. Press **Ctrl+C** in the server window when finished.

If port 8080 is already in use, the app automatically tries ports 8081 through 8090. The server prints the exact address to open. If all of those ports are busy, set another port before starting: in PowerShell use `$env:SMART_PARKING_PORT='8091'`, or in Command Prompt use `set SMART_PARKING_PORT=8091`.

The launcher compiles the Java sources before starting the server. If it reports that the JDK is missing, install JDK 17 or newer, set `JAVA_HOME` (or add the JDK `bin` folder to `PATH`), then reopen the command window.

## Demo accounts

| Role | Username | Password | Demo detail |
|---|---|---|---|
| Driver | `sarah` | `sarah123` | Sedan, active ticket at A-102 |
| Driver | `alex_ev` | `alex123` | EV, active ticket at EV-201 |
| Administrator | `admin` | `admin123` | SUV, active ticket at B-101 |

The login page also has buttons that fill these demo credentials. For a fresh booking demonstration, register a new driver account or check out the active ticket for the selected demo account first.

## Project layout

```text
src/com/smartparking/model       User, ParkingSpot, ParkingTicket
src/com/smartparking/service     UserService and ParkingService
src/com/smartparking/servlet     Servlet login, registration, booking, checkout, logout, API
src/com/smartparking/exception   Custom validation, authentication, and availability errors
src/com/smartparking/util        ValidationUtil and JsonUtil
src/com/smartparking/server      Standalone local demo server
web                              Browser pages, CSS, JavaScript, JSP, and web.xml
lib/servlet-api.jar              Compile-time Servlet API for the Servlet classes
```

## Two supported run paths

### One-click local demo

`run.bat` compiles the project and launches `SmartParkingServer` using Java's built-in HTTP server. It provides the browser workflow with a JSESSIONID cookie and an in-memory session store that expires after 30 minutes of inactivity. This is the easiest path for a practical demonstration.

### Servlet-container deployment

Run `package-war.bat` to compile and create `SmartParkingSystem.war`, then deploy it to a compatible Tomcat installation. The Servlet classes use `HttpSession`. The provided deployment descriptor uses the `javax.servlet` namespace; use Tomcat 8.5/9 unless you migrate the application to Jakarta Servlet APIs.

## Suggested viva demonstration

1. Open the home page and sign in using a demo account or register a new user.
2. Show the dashboard and explain the active session.
3. Open the parking lot, filter by floor, and book an available spot.
4. Show the new ticket, then check out and explain the hourly fee calculation.
5. Log out and show that protected pages redirect to sign-in.
6. Explain that persistent database storage, physical sensors, and real payment processing are future enhancements.

## Future enhancements

- MySQL persistence and a data access layer.
- Secure password hashing and stronger production session controls.
- Physical parking sensors and automatic number-plate recognition.
- Real online payment processing and booking notifications.
- Multi-facility support and a mobile-friendly application.


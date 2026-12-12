# CineBook — Movie Ticket & Seat Booking System

**Course:** Object Oriented Programming with Java (`1BCS302`, Semester III)  
**Student:** Akash Katageri (`1CE25IS002`)  
**Institution:** City Engineering College, Bengaluru  

## Overview
CineBook is a pure Java 21 OOP microproject with an interactive HTML/CSS/JavaScript web interface served by JDK's built-in `HttpServer` (`http://localhost:8080`).

## OOP Concepts Used
- **Abstraction & Inheritance:** `abstract class Ticket` (`src/com/cinebook/model/Ticket.java`) extended by `RegularTicket`, `VIPTicket`, and `StudentTicket`
- **Polymorphism:** Overridden `calculateFare()` pricing across ticket categories
- **Interfaces:** `Bookable` (`src/com/cinebook/Bookable.java`) and `HttpHandler`
- **Encapsulation:** Private fields on `Show` and `Ticket`
- **Custom Exception Handling:** `BookingException` (`src/com/cinebook/BookingException.java`) for duplicate seat bookings and invalid input
- **Collections & File I/O:** `ArrayList`, `HashSet`, and persistent file storage (`data/bookings.txt`) via `FileWriter` and `Scanner`

## How to Run
1. Ensure **JDK 21** (or JDK 17+) is installed.
2. Double-click `run.bat` (or run `run.bat` in terminal).
3. Open `http://localhost:8080` in your browser.

## Tests
```bat
javac -encoding UTF-8 -d out src\com\cinebook\model\*.java src\com\cinebook\*.java
java -cp out com.cinebook.CineBookTest
```

## Report
- Printable PDF report: `report/CineBook_Report.pdf`
- Editable HTML source: `report/CineBook_Report.html`

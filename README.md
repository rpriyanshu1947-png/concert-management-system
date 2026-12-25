# Concert Management System — Java OOP Project

## Objective

Build a menu-driven Java application that manages concerts, books and cancels tickets, tracks availability, and displays sales summaries while demonstrating core object-oriented programming principles.

## Requirements

- Java Development Kit (JDK) 8 or newer.
- Any Java IDE (VS Code with Java Extension Pack, IntelliJ IDEA, Eclipse) or a terminal.
- No database or external dependencies.

## How to run

1. Extract the ZIP archive.
2. Open the `concert-management` folder.
3. Open a terminal in that folder.
4. Compile and run:

   ```sh
   javac ConcertManagement.java
   java ConcertManagement
   ```

   With Java 11 or newer, you can also run the source file directly:

   ```sh
   java ConcertManagement.java
   ```

5. To execute the automated tests:

   ```sh
   java ConcertManagement --test
   ```

   Or use Java 11+ source mode: `java ConcertManagement.java --test`.

All classes are placed in a single source file for convenient compilation and student submission. Only the entry-point class is public.

## Main features

1. List all concerts, venues, dates, ticket price and available seats.
2. Add new concerts with artist, capacity and ticket price.
3. Book regular or VIP tickets, with a unique booking ID.
4. Display all confirmed and cancelled bookings.
5. Cancel an existing booking and release its reserved tickets.
6. Display sales totals and per-concert booked ticket totals.
7. Reject invalid input, unknown IDs, overbooking, duplicate cancellations and past concert dates.

## Main classes

| Class | Responsibility |
| --- | --- |
| ConcertManagement | Entry point, console menu and input validation. |
| Event (abstract) | Common event details and abstract getDetails() method. |
| Concert | Extends Event, adds artist, capacity, prices and availability. |
| Ticket (abstract) | Common ticket abstraction and required pricing methods. |
| RegularTicket | Calculates regular price. |
| VIPTicket | Calculates VIP price. |
| Customer | Stores validated customer name. |
| Booking | Connects a customer with a ticket type and quantity, and tracks status. |
| ConcertManager | Manages concerts and bookings, cancellation and sales. |
| Money | Formats integer rupee prices. |
| ProjectTests | Automated tests for core booking logic and validation. |

## Four OOP principles implemented

- **Encapsulation:** private fields in Event, Concert, Booking and Customer. Methods such as reserveSeats() and releaseSeats() enforce capacity constraints.
- **Abstraction:** abstract classes Event and Ticket declare common operations while hiding details of concrete implementations.
- **Inheritance:** Concert extends Event. RegularTicket and VIPTicket extend Ticket, sharing the parent class's concert reference.
- **Polymorphism:** a Ticket reference can hold a RegularTicket or VIPTicket. Calling getPrice() runs the appropriate overridden implementation at runtime.

Other concepts: constructors, method overriding, HAS-A associations, ArrayList, exception handling, enums-free beginner-friendly menu logic, and Java Streams for reporting.

## Simplified class diagram

```text
                  Event (abstract)
                        ▲
                        │ extends
                     Concert
                        │
                        │ referenced by
                  Ticket (abstract)
                    ▲           ▲
                    │           │
              RegularTicket   VIPTicket

  Customer ──────── Booking ──────── Ticket
                       │
                       │ managed by
                ConcertManager
                       │
                       │ used by
               ConcertManagement
```

## Booking example

The three sample concerts have fictional names and dates relative to the current day.

```text
1. View all concerts
2. Add a concert
3. Book tickets
4. View all bookings
5. Cancel a booking
6. View sales summary
7. Exit

Enter your choice: 3
Enter concert ID: 1
Customer name: Alex
1. Regular ticket (Rs. 800)
2. VIP ticket (Rs. 1,600)
Choose ticket type: 2
Number of tickets: 2
Total price: Rs. 3,200
Confirm booking? (y/n): y

Booking successful!
Booking ID: 1001
Customer: Alex | Concert: Sunset Sessions
Ticket type: VIP | Quantity: 2 | Total: Rs. 3,200
Status: CONFIRMED
```

## Project assumptions and limitations

- This is a console-based educational application, not a real payment or ticketing system.
- Records are stored in ArrayLists and reset when the program closes.
- All prices are whole Indian rupees. VIP tickets cost twice the regular ticket price.
- Regular and VIP tickets use the same venue capacity. Seats are counted rather than individually assigned.
- Cancellation changes booking status and simulated sales totals; no payment is collected or refunded.
- No authentication, GUI, database or external APIs are required.

## Possible future improvements

- Swing or JavaFX graphical interface.
- Database persistence using JDBC and MySQL.
- Separate administrator and customer roles.
- Assigned seat numbers, separate VIP capacity, and ticket receipt export.

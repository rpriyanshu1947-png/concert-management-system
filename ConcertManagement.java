import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Concert Management System
 * A console-based Java OOP project. No external dependencies.
 *
 * Compile: javac ConcertManagement.java
 * Run:     java ConcertManagement
 * Test:    java ConcertManagement --test
 */
public class ConcertManagement {
    private final Scanner input = new Scanner(System.in);
    private final ConcertManager manager = new ConcertManager();

    public static void main(String[] args) {
        if (args.length > 0 && "--test".equals(args[0])) {
            ProjectTests.run();
            return;
        }
        new ConcertManagement().run();
    }

    private void run() {
        loadSampleConcerts();
        System.out.println("==========================================");
        System.out.println("       CONCERT MANAGEMENT SYSTEM");
        System.out.println("==========================================");

        try {
            while (true) {
                System.out.println("\n1. View all concerts");
                System.out.println("2. Add a concert");
                System.out.println("3. Book tickets");
                System.out.println("4. View all bookings");
                System.out.println("5. Cancel a booking");
                System.out.println("6. View sales summary");
                System.out.println("7. Exit");
                int choice = readInt("Enter your choice: ", 1, 7);
                try {
                    switch (choice) {
                        case 1: showConcerts(); break;
                        case 2: addConcert(); break;
                        case 3: bookTickets(); break;
                        case 4: showBookings(); break;
                        case 5: cancelBooking(); break;
                        case 6: showSales(); break;
                        case 7:
                            System.out.println("Thank you for using the Concert Management System.");
                            return;
                        default: break;
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        } catch (NoSuchElementException ex) {
            System.out.println("\nInput ended. Goodbye!");
        } finally {
            input.close();
        }
    }

    private void loadSampleConcerts() {
        // Fictional demo events, scheduled relative to the current date.
        manager.addConcert("Sunset Sessions", "The Amber Lights", "City Auditorium",
                LocalDate.now().plusDays(14), 200, 800);
        manager.addConcert("Electric Evening", "Neon Horizon", "Open Air Arena",
                LocalDate.now().plusDays(30), 500, 1200);
        manager.addConcert("Acoustic Night", "River Strings", "Harmony Hall",
                LocalDate.now().plusDays(45), 100, 500);
    }

    private void showConcerts() {
        System.out.println("\n--- AVAILABLE CONCERTS AND TICKET PRICES ---");
        if (manager.getConcerts().isEmpty()) {
            System.out.println("No concerts found.");
            return;
        }
        for (Concert concert : manager.getConcerts()) {
            System.out.println(concert.getDetails());
            System.out.println("------------------------------------------");
        }
    }

    private void addConcert() {
        System.out.println("\n--- ADD CONCERT ---");
        String name = readText("Concert name: ");
        String artist = readText("Artist / band: ");
        String venue = readText("Venue: ");
        LocalDate date = readDate("Date (YYYY-MM-DD): ");
        int capacity = readInt("Total ticket capacity: ", 1, 100000);
        int price = readInt("Regular ticket price (whole rupees): ", 1, 1000000);
        Concert concert = manager.addConcert(name, artist, venue, date, capacity, price);
        System.out.println("Concert created successfully! ID: " + concert.getId());
    }

    private void bookTickets() {
        showConcerts();
        if (manager.getConcerts().isEmpty()) {
            return;
        }
        int eventId = readInt("Enter concert ID: ", 1, Integer.MAX_VALUE);
        Concert concert = manager.findConcert(eventId);
        if (concert.getAvailableSeats() == 0) {
            System.out.println("Sorry, this concert is sold out.");
            return;
        }
        if (concert.getDate().isBefore(LocalDate.now())) {
            System.out.println("This concert has already taken place.");
            return;
        }
        String name = readText("Customer name: ");
        System.out.println("1. Regular ticket (" + Money.format(concert.getRegularPrice()) + ")");
        System.out.println("2. VIP ticket (" + Money.format(concert.getRegularPrice() * 2) + ")");
        int type = readInt("Choose ticket type: ", 1, 2);
        int quantity = readInt("Number of tickets: ", 1, concert.getAvailableSeats());

        // Polymorphism: both ticket types use the Ticket reference.
        Ticket ticket;
        if (type == 1) {
            ticket = new RegularTicket(concert);
        } else {
            ticket = new VIPTicket(concert);
        }
        long amount = ticket.getPrice() * quantity;
        System.out.println("Total price: " + Money.format(amount));
        if (!readConfirmation("Confirm booking? (y/n): ")) {
            System.out.println("Booking not completed.");
            return;
        }
        Booking booking = manager.bookTickets(new Customer(name), ticket, quantity);
        System.out.println("\nBooking successful!");
        System.out.println(booking.getDetails());
    }

    private void showBookings() {
        System.out.println("\n--- ALL BOOKINGS ---");
        if (manager.getBookings().isEmpty()) {
            System.out.println("No bookings yet.");
            return;
        }
        for (Booking booking : manager.getBookings()) {
            System.out.println(booking.getDetails());
            System.out.println("------------------------------------------");
        }
    }

    private void cancelBooking() {
        showBookings();
        if (manager.getBookings().isEmpty()) {
            return;
        }
        int bookingId = readInt("Enter booking ID to cancel: ", 1, Integer.MAX_VALUE);
        Booking booking = manager.findBooking(bookingId);
        if (booking.isCancelled()) {
            System.out.println("This booking has already been cancelled.");
            return;
        }
        if (!readConfirmation("Confirm cancellation of booking " + bookingId + "? (y/n): ")) {
            System.out.println("Cancellation aborted.");
            return;
        }
        manager.cancelBooking(bookingId);
        System.out.println("Booking cancelled. " + booking.getQuantity() + " ticket(s) returned to availability.");
    }

    private void showSales() {
        System.out.println("\n--- SALES SUMMARY ---");
        System.out.println("Total concerts       : " + manager.getConcerts().size());
        System.out.println("Confirmed bookings   : " + manager.getConfirmedBookings());
        System.out.println("Cancelled bookings   : " + manager.getCancelledBookings());
        System.out.println("Tickets booked       : " + manager.getTicketsSold());
        System.out.println("Active booking value : " + Money.format(manager.getRevenue()));
        System.out.println("\nPer concert:");
        for (Concert concert : manager.getConcerts()) {
            System.out.printf("%-24s %d/%d tickets booked | %s%n",
                    concert.getName(), concert.getCapacity() - concert.getAvailableSeats(),
                    concert.getCapacity(), Money.format(manager.getConcertRevenue(concert)));
        }
    }

    // Read complete lines instead of mixing nextInt() and nextLine().
    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Please enter a value.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ex) {
                // Invalid numbers are handled by prompting again.
            }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String value = readText(prompt);
            try {
                LocalDate date = LocalDate.parse(value);
                if (!date.isBefore(LocalDate.now())) return date;
                System.out.println("The concert date cannot be in the past.");
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private boolean readConfirmation(String prompt) {
        while (true) {
            String answer = readText(prompt);
            if (answer.equalsIgnoreCase("y")) return true;
            if (answer.equalsIgnoreCase("n")) return false;
            System.out.println("Enter y or n.");
        }
    }
}

/** ABSTRACTION: common properties of any event. */
abstract class Event {
    // ENCAPSULATION: fields are private and exposed through methods.
    private final int id;
    private final String name;
    private final String venue;
    private final LocalDate date;

    protected Event(int id, String name, String venue, LocalDate date) {
        if (id <= 0 || name == null || name.trim().isEmpty()
                || venue == null || venue.trim().isEmpty() || date == null) {
            throw new IllegalArgumentException("Invalid event details.");
        }
        this.id = id;
        this.name = name.trim();
        this.venue = venue.trim();
        this.date = date;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getVenue() { return venue; }
    public LocalDate getDate() { return date; }

    public abstract String getDetails();
}

/** INHERITANCE: Concert is a specialized Event. */
class Concert extends Event {
    private final String artist;
    private final int capacity;
    private final long regularPrice;
    private int availableSeats;

    public Concert(int id, String name, String artist, String venue,
                   LocalDate date, int capacity, long regularPrice) {
        super(id, name, venue, date);
        if (artist == null || artist.trim().isEmpty()) {
            throw new IllegalArgumentException("Artist is required.");
        }
        if (capacity < 1 || capacity > 100000) {
            throw new IllegalArgumentException("Capacity must be between 1 and 100000.");
        }
        if (regularPrice < 1 || regularPrice > 1000000) {
            throw new IllegalArgumentException("Ticket price must be between 1 and 1000000 rupees.");
        }
        this.artist = artist.trim();
        this.capacity = capacity;
        this.availableSeats = capacity;
        this.regularPrice = regularPrice;
    }

    public String getArtist() { return artist; }
    public int getCapacity() { return capacity; }
    public int getAvailableSeats() { return availableSeats; }
    public long getRegularPrice() { return regularPrice; }

    // The seat count cannot be modified directly from outside the class.
    void reserveSeats(int quantity) {
        if (quantity <= 0 || quantity > availableSeats) {
            throw new IllegalArgumentException("Not enough tickets available or invalid quantity.");
        }
        availableSeats -= quantity;
    }

    void releaseSeats(int quantity) {
        if (quantity <= 0 || quantity > capacity - availableSeats) {
            throw new IllegalArgumentException("Invalid ticket cancellation quantity.");
        }
        availableSeats += quantity;
    }

    @Override
    public String getDetails() {
        return "ID: " + getId() + " | " + getName()
                + "\nArtist: " + artist + " | Venue: " + getVenue()
                + "\nDate: " + getDate()
                + "\nSeats available: " + availableSeats + "/" + capacity
                + "\nRegular: " + Money.format(regularPrice)
                + " | VIP: " + Money.format(regularPrice * 2);
    }
}

/** ABSTRACTION: every ticket type must provide its price and type. */
abstract class Ticket {
    private final Concert concert;

    protected Ticket(Concert concert) {
        if (concert == null) throw new IllegalArgumentException("Concert is required.");
        this.concert = concert;
    }

    public Concert getConcert() { return concert; }
    public abstract long getPrice();
    public abstract String getType();
}

/** INHERITANCE and method overriding. */
class RegularTicket extends Ticket {
    public RegularTicket(Concert concert) { super(concert); }

    @Override
    public long getPrice() { return getConcert().getRegularPrice(); }

    @Override
    public String getType() { return "Regular"; }
}

/** POLYMORPHISM: same getPrice() method, different implementation. */
class VIPTicket extends Ticket {
    public VIPTicket(Concert concert) { super(concert); }

    @Override
    public long getPrice() { return getConcert().getRegularPrice() * 2; }

    @Override
    public String getType() { return "VIP"; }
}

/** ENCAPSULATION: customer details are read-only after construction. */
class Customer {
    private final String name;

    public Customer(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        this.name = name.trim();
    }

    public String getName() { return name; }
}

/** HAS-A ASSOCIATION: a booking references a Customer and a Ticket. */
class Booking {
    private final int id;
    private final Customer customer;
    private final Ticket ticket;
    private final int quantity;
    private final long total;
    private boolean cancelled;

    Booking(int id, Customer customer, Ticket ticket, int quantity) {
        if (id <= 0 || customer == null || ticket == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid booking details.");
        }
        this.id = id;
        this.customer = customer;
        this.ticket = ticket;
        this.quantity = quantity;
        // Dynamic dispatch invokes the price calculation for the selected ticket type.
        this.total = Math.multiplyExact(ticket.getPrice(), quantity);
        this.cancelled = false;
    }

    public int getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Ticket getTicket() { return ticket; }
    public int getQuantity() { return quantity; }
    public long getTotal() { return total; }
    public boolean isCancelled() { return cancelled; }

    void cancel() {
        if (cancelled) throw new IllegalArgumentException("Booking already cancelled.");
        cancelled = true;
    }

    public String getDetails() {
        return "Booking ID: " + id
                + "\nCustomer: " + customer.getName()
                + " | Concert: " + ticket.getConcert().getName()
                + "\nTicket type: " + ticket.getType() + " | Quantity: " + quantity
                + " | Total: " + Money.format(total)
                + "\nStatus: " + (cancelled ? "CANCELLED" : "CONFIRMED");
    }
}

/** SERVICE CLASS: manages all records and applies booking rules. */
class ConcertManager {
    private final List<Concert> concerts = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private int nextConcertId = 1;
    private int nextBookingId = 1001;

    public Concert addConcert(String name, String artist, String venue, LocalDate date,
                              int capacity, long price) {
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Concert date must be today or in the future.");
        }
        Concert concert = new Concert(nextConcertId, name, artist, venue, date, capacity, price);
        concerts.add(concert);
        nextConcertId++;
        return concert;
    }

    public Concert findConcert(int id) {
        for (Concert concert : concerts) {
            if (concert.getId() == id) return concert;
        }
        throw new IllegalArgumentException("Concert ID not found.");
    }

    public Booking findBooking(int id) {
        for (Booking booking : bookings) {
            if (booking.getId() == id) return booking;
        }
        throw new IllegalArgumentException("Booking ID not found.");
    }

    public List<Concert> getConcerts() {
        return Collections.unmodifiableList(concerts);
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public Booking bookTickets(Customer customer, Ticket ticket, int quantity) {
        if (customer == null || ticket == null) {
            throw new IllegalArgumentException("Customer and ticket are required.");
        }
        Concert concert = ticket.getConcert();
        if (!concerts.contains(concert)) {
            throw new IllegalArgumentException("Concert is not managed by this system.");
        }
        if (concert.getDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book a past concert.");
        }
        // Validate the booking before reducing ticket availability.
        Booking booking = new Booking(nextBookingId, customer, ticket, quantity);
        concert.reserveSeats(quantity);
        bookings.add(booking);
        nextBookingId++;
        return booking;
    }

    public void cancelBooking(int bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking.isCancelled()) {
            throw new IllegalArgumentException("Booking already cancelled.");
        }
        booking.getTicket().getConcert().releaseSeats(booking.getQuantity());
        booking.cancel();
    }

    public long getConfirmedBookings() {
        return bookings.stream().filter(b -> !b.isCancelled()).count();
    }

    public long getCancelledBookings() {
        return bookings.stream().filter(Booking::isCancelled).count();
    }

    public long getTicketsSold() {
        return bookings.stream().filter(b -> !b.isCancelled()).mapToLong(Booking::getQuantity).sum();
    }

    public long getRevenue() {
        return bookings.stream().filter(b -> !b.isCancelled()).mapToLong(Booking::getTotal).sum();
    }

    public long getConcertRevenue(Concert concert) {
        return bookings.stream().filter(b -> !b.isCancelled())
                .filter(b -> b.getTicket().getConcert() == concert)
                .mapToLong(Booking::getTotal).sum();
    }
}

/** Helper: whole-rupee integer prices, avoiding floating-point arithmetic. */
final class Money {
    private Money() {}
    static String format(long amount) {
        return "Rs. " + String.format(Locale.ROOT, "%,d", amount);
    }
}

/** Dependency-free automated checks: java ConcertManagement --test */
class ProjectTests {
    static void run() {
        ConcertManager manager = new ConcertManager();
        Concert concert = manager.addConcert("Test Show", "Test Artist", "Hall",
                LocalDate.now().plusDays(1), 5, 500);
        Customer customer = new Customer("Test Customer");

        check(concert.getAvailableSeats() == 5, "initial seats");
        Ticket regular = new RegularTicket(concert);
        Ticket vip = new VIPTicket(concert);
        check(regular.getPrice() == 500 && vip.getPrice() == 1000, "polymorphic pricing");
        Booking first = manager.bookTickets(customer, regular, 2);
        Booking second = manager.bookTickets(customer, vip, 3);
        check(first.getTotal() == 1000 && second.getTotal() == 3000, "booking totals");
        check(concert.getAvailableSeats() == 0, "sold out");
        check(manager.getRevenue() == 4000 && manager.getTicketsSold() == 5, "sales totals");
        expectError(() -> manager.bookTickets(customer, regular, 1), "overbooking");
        expectError(() -> manager.bookTickets(customer, regular, 0), "zero quantity");
        check(concert.getAvailableSeats() == 0 && manager.getBookings().size() == 2,
                "failed bookings leave state unchanged");
        manager.cancelBooking(first.getId());
        check(concert.getAvailableSeats() == 2 && first.isCancelled(), "cancellation restores seats");
        check(manager.getRevenue() == 3000 && manager.getCancelledBookings() == 1,
                "cancelled booking excluded from revenue");
        expectError(() -> manager.cancelBooking(first.getId()), "double cancellation");
        check(concert.getAvailableSeats() == 2, "double cancellation leaves seats unchanged");
        expectError(() -> manager.findConcert(9999), "unknown concert");
        expectError(() -> manager.findBooking(9999), "unknown booking");
        expectError(() -> manager.addConcert("Past", "Artist", "Hall",
                LocalDate.now().minusDays(1), 1, 100), "past concert");
        expectError(() -> new Customer(" "), "blank customer");
        check(manager.getConcertRevenue(concert) == 3000, "per-concert sales");
        System.out.println("PASS: All concert management tests passed.");
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError("Failed: " + name);
    }

    private static void expectError(Runnable action, String name) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            return;
        }
        throw new AssertionError("Expected validation error: " + name);
    }
}

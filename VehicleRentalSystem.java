package practice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class VehicleRentalSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static Map<String, Vehicle> vehicles = new LinkedHashMap<>();
    private static Map<String, Customer> customers = new LinkedHashMap<>();
    private static Map<String, RentalTransaction> rentals = new LinkedHashMap<>();
    private static int vehicleCounter = 1, customerCounter = 1, rentalCounter = 1;

    public static void main(String[] args) {
        seedDemoData(); // optional demo data
        boolean exit = false;

        while (!exit) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addVehicle(); break;
                case "2": addCustomer(); break;
                case "3": rentVehicle(); break;
                case "4": returnVehicle(); break;
                case "5": displayVehicles(); break;
                case "6": displayActiveRentals(); break;
                case "7": exit = true; System.out.println("Exiting. Goodbye!"); break;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Vehicle Rental System ===");
        System.out.println("1. Add Vehicle");
        System.out.println("2. Add Customer");
        System.out.println("3. Rent Vehicle");
        System.out.println("4. Return Vehicle");
        System.out.println("5. Display Vehicles");
        System.out.println("6. Display Active Rentals");
        System.out.println("7. Exit");
        System.out.print("Choose: ");
    }

    private static void addVehicle() {
        System.out.print("Vehicle type (1.Car 2.Bike): "); String t = scanner.nextLine().trim();
        System.out.print("Make: "); String make = scanner.nextLine().trim();
        System.out.print("Model: "); String model = scanner.nextLine().trim();
        System.out.print("Year: "); int year = readIntWithDefault(2024);
        String id = String.format("V%03d", vehicleCounter++);
        if ("1".equals(t)) {
            System.out.print("Number of seats: "); int seats = readIntWithDefault(4);
            Car car = new Car(id, make, model, year, seats); vehicles.put(id, car);
            System.out.println("Added Car with ID " + id);
        } else {
            System.out.print("Bike type (e.g., Sports, Cruiser): "); String btype = scanner.nextLine().trim();
            Bike bike = new Bike(id, make, model, year, btype); vehicles.put(id, bike);
            System.out.println("Added Bike with ID " + id);
        }
    }

    private static void addCustomer() {
        System.out.print("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Premium? (y/n): ");
        String p = scanner.nextLine().trim().toLowerCase();
        String id = String.format("C%03d", customerCounter++);
        if ("y".equals(p)) {
            System.out.print("Discount percent (e.g., 10 for 10%): ");
            double disc = readDoubleWithDefault(10.0);
            System.out.print("Free km allowance per rental: ");
            int freeKm = readIntWithDefault(100);
            PremiumCustomer pc = new PremiumCustomer(id, name, disc, freeKm);
            customers.put(id, pc);
            System.out.println("Added PremiumCustomer with ID " + id);
        } else {
            Customer c = new Customer(id, name);
            customers.put(id, c);
            System.out.println("Added Customer with ID " + id);
        }
    } // <-- Missing closing brace in original, now added

    private static void rentVehicle() {
        System.out.println("Available vehicles:");
        vehicles.values().stream().filter(Vehicle::isAvailable).forEach(v -> {
            System.out.println(v.getId() + " | " + v.getShortDescription());
        });
        System.out.print("Vehicle ID to rent: ");
        String vid = scanner.nextLine().trim(); Vehicle v = vehicles.get(vid);
        if (v == null) { System.out.println("Invalid vehicle ID."); return; }
        if (!v.isAvailable()) { System.out.println("Vehicle not available."); return; }
        System.out.println("Customers:");
        customers.values().forEach(c -> System.out.println(c.getId() + " | " + c.getName()));
        System.out.print("Customer ID: ");
        String cid = scanner.nextLine().trim(); Customer c = customers.get(cid);
        if (c == null) { System.out.println("Invalid customer ID."); return; }
        System.out.print("Expected rental days (integer): "); int expDays = readIntWithDefault(1);
        LocalDateTime now = LocalDateTime.now();
        String rid = String.format("R%04d", rentalCounter++);
        RentalTransaction rental = new RentalTransaction(rid, v, c, now, expDays); rentals.put(rid, rental);
        v.setAvailable(false);
        System.out.println("Rental created. Rental ID: " + rid);
        // Print rental receipt
        System.out.println("\n--- Rental Receipt ---");
        System.out.println("Rental ID: " + rental.getId());
        System.out.println("Vehicle: " + v.getShortDescription());
        System.out.println("Customer: " + c.getName());
        System.out.println("Rent Date: " +
            rental.getRentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        System.out.println("Expected Days: " + expDays);
        System.out.println("");
    }

    private static void returnVehicle() {
        System.out.print("Enter Rental ID being returned: ");
        String rid = scanner.nextLine().trim();
        RentalTransaction rental = rentals.get(rid);
        if (rental == null) { System.out.println("Rental not found."); return; }
        if (rental.isReturned()) {
            System.out.println("This rental is already returned.");
            return;
        }
        System.out.print("Actual days used (integer): ");
        int actualDays = readIntWithDefault(rental.getExpectedDays());
        System.out.print("Total kilometers driven during this rental (integer km): ");
        int kmUsed = readIntWithDefault(0);
        LocalDateTime retTime = LocalDateTime.now();
        ReturnTransaction ret = new ReturnTransaction(rental, retTime, actualDays, kmUsed);
        // Create bill and print
        Bill bill = Bill.generateForReturn(ret);
        // Mark vehicle available and rental returned
        rental.setReturned(true);
        rental.getVehicle().setAvailable(true);
        rental.setReturnTransaction(ret);

        System.out.println("\n=== Return Receipt ===");
        System.out.println("Rental ID: " + rental.getId());
        System.out.println("Vehicle: " + rental.getVehicle().getShortDescription());
        System.out.println("Customer: " + rental.getCustomer().getName());
        System.out.println("Rent Date: " +
            rental.getRentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        System.out.println("Return Date: " +
            ret.getReturnDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        System.out.println();
        System.out.println(bill.getFormattedBill());
        System.out.println("======================");
    }

    private static void displayVehicles() {
        System.out.println("\nAll vehicles:");
        for (Vehicle v : vehicles.values()) {
            System.out.printf("%s | %s | Year:%d | Available:%s\n",
                v.getId(), v.getShortDescription(), v.getYear(), v.isAvailable() ? "Yes" : "No");
        }
    }

    private static void displayActiveRentals() {
        System.out.println("\nActive rentals:");
        rentals.values().stream().filter(r -> !r.isReturned()).forEach(r -> {
            System.out.printf("%s | Vehicle:%s | Customer:%s | RentDate:%s | ExpectedDays:%d\n",
                    r.getId(),
                    r.getVehicle().getId(),
                    r.getCustomer().getName(),
                    r.getRentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    r.getExpectedDays());
        });
    }

    // small helpers
    private static int readIntWithDefault(int def) {
        try {
            String s = scanner.nextLine().trim(); if (s.isEmpty()) return def;
            return Integer.parseInt(s);
        } catch (Exception e) { return def; }
    }

    private static double readDoubleWithDefault(double def) {
        try {
            String s = scanner.nextLine().trim(); if (s.isEmpty()) return def;
            return Double.parseDouble(s);
        } catch (Exception e) { return def; }
    }

    private static void seedDemoData() {
        Car car1 = new Car("V001", "Toyota", "Corolla", 2020, 5);
        Car car2 = new Car("V002", "Hyundai", "Creta", 2022, 5);
        Bike b1 = new Bike("V003", "Yamaha", "R15", 2021, "Sports");
        vehicles.put(car1.getId(), car1); vehicles.put(car2.getId(), car2); vehicles.put(b1.getId(), b1);

        Customer c1 = new Customer("C001", "Alice");
        PremiumCustomer p1 = new PremiumCustomer("C002", "Bob", 12.0, 150);
        customers.put(c1.getId(), c1); customers.put(p1.getId(), p1);
    }
}

// Vehicle classes
abstract class Vehicle {
    private String id;
    private String make;
    private String model;
    private int year;
    private boolean available = true;

    // Rental pricing defaults (per vehicle category override)
    public static final double DEFAULT_DAY_RATE = 500.0;
    public static final double DEFAULT_PER_KM_RATE = 5.0;
    public static final double DEFAULT_LATE_PENALTY_PER_DAY = 100.0;

    public Vehicle(String id, String make, String model, int year) {
        this.id = id; this.make = make; this.model = model; this.year = year;
    }
    public String getId() { return id; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getShortDescription() {
        return String.format("%s %s (%s)", make, model, id);
    }
    // rates to be provided by subclass
    public abstract double getDayRate();
    public abstract double getPerKmRate();
    public abstract double getLatePenaltyPerDay();
}

class Car extends Vehicle {
    private int seats;
    public Car(String id, String make, String model, int year, int seats) {
        super(id, make, model, year);
        this.seats = seats;
    }
    public int getSeats() { return seats; }
    @Override public double getDayRate() { return 1000.0; }
    @Override public double getPerKmRate() { return 10.0; }
    @Override public double getLatePenaltyPerDay() { return 300.0; }
}

class Bike extends Vehicle {
    private String bikeType;
    public Bike(String id, String make, String model, int year, String bikeType) {
        super(id, make, model, year);
        this.bikeType = bikeType;
    }
    public String getBikeType() { return bikeType; }
    @Override public double getDayRate() { return 500.0; }
    @Override public double getPerKmRate() { return 5.0; }
    @Override public double getLatePenaltyPerDay() { return 150.0; }
}

// Customers
class Customer {
    private String id; private String name;
    public Customer(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public boolean isPremium() { return false; }
}

class PremiumCustomer extends Customer {
    private double discountPercent;
    private int freeKmAllowance;
    public PremiumCustomer(String id, String name, double discountPercent, int freeKmAllowance) {
        super(id, name);
        this.discountPercent = discountPercent; this.freeKmAllowance = freeKmAllowance;
    }
    public double getDiscountPercent() { return discountPercent; }
    public int getFreeKmAllowance() { return freeKmAllowance; }
    @Override public boolean isPremium() { return true; }
}

// Transactions
class RentalTransaction {
    private String id;
    private Vehicle vehicle;
    private Customer customer;
    private LocalDateTime rentDate;
    private int expectedDays;
    private boolean returned = false;
    private ReturnTransaction returnTransaction;

    public RentalTransaction(String id, Vehicle vehicle, Customer customer, LocalDateTime rentDate, int expectedDays) {
        this.id = id; this.vehicle = vehicle; this.customer = customer; this.rentDate = rentDate; this.expectedDays = expectedDays;
    }
    public String getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public Customer getCustomer() { return customer; }
    public LocalDateTime getRentDate() { return rentDate; }
    public int getExpectedDays() { return expectedDays; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean r) { this.returned = r; }
    public void setReturnTransaction(ReturnTransaction rt) { this.returnTransaction = rt; }
    public ReturnTransaction getReturnTransaction() { return returnTransaction; }
}

class ReturnTransaction {
    private RentalTransaction rental; private LocalDateTime returnDate; private int actualDays;
    private int kmUsed;

    public ReturnTransaction(RentalTransaction rental, LocalDateTime returnDate, int actualDays, int kmUsed) {
        this.rental = rental; this.returnDate = returnDate; this.actualDays = actualDays; this.kmUsed = kmUsed;
    }
    public RentalTransaction getRental() { return rental; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public int getActualDays() { return actualDays; }
    public int getKmUsed() { return kmUsed; }
}

// Billing
class Bill {
    private double baseCharge; private double kmCharge; private double discountAmount; private double latePenalty; private double total;
    private StringBuilder breakdown = new StringBuilder();

    private Bill() {}
    public static Bill generateForReturn(ReturnTransaction ret) {
        Bill b = new Bill();
        RentalTransaction r = ret.getRental(); Vehicle v = r.getVehicle();
        Customer c = r.getCustomer();
        // charge by actual days
        int days = Math.max(1, ret.getActualDays());
        double dayRate = v.getDayRate();
        b.baseCharge = days * dayRate;
        b.breakdown.append(String.format("Days charged: %d x %.2f = %.2f\n", days, dayRate, b.baseCharge));

        int km = Math.max(0, ret.getKmUsed());
        double perKm = v.getPerKmRate();
        if (c.isPremium()) {
            PremiumCustomer pc = (PremiumCustomer) c; int free = pc.getFreeKmAllowance();
            int chargeable = Math.max(0, km - free); b.kmCharge = chargeable * perKm;
            b.breakdown.append(String.format("Km driven: %d, free allowance: %d, chargeable km: %d x %.2f = %.2f\n",
                km, free, chargeable, perKm, b.kmCharge));
            b.discountAmount = (pc.getDiscountPercent() / 100.0) * (b.baseCharge + b.kmCharge);
            b.breakdown.append(String.format("Premium discount: %.2f%% -> -%.2f\n", pc.getDiscountPercent(), b.discountAmount));
        } else {
            b.kmCharge = km * perKm;
            b.breakdown.append(String.format("Km driven: %d x %.2f = %.2f\n", km, perKm, b.kmCharge));
            b.discountAmount = 0.0;
        }
        // late penalty if actualDays > expectedDays
        int lateDays = Math.max(0, ret.getActualDays() - r.getExpectedDays());
        if (lateDays > 0) {
            double penaltyPerDay = v.getLatePenaltyPerDay(); b.latePenalty = lateDays * penaltyPerDay;
            b.breakdown.append(String.format("Late by %d day(s): penalty %d x %.2f = %.2f\n", lateDays, lateDays, penaltyPerDay, b.latePenalty));
        } else {
            b.latePenalty = 0;
        }

        b.total = b.baseCharge + b.kmCharge + b.latePenalty - b.discountAmount;
        if (b.total < 0) b.total = 0;
        return b;
    }

    public String getFormattedBill() {
        StringBuilder sb = new StringBuilder(); sb.append(breakdown.toString());
        sb.append(String.format("Subtotal: %.2f\n", baseCharge + kmCharge));
        if (discountAmount > 0) sb.append(String.format("Discount: -%.2f\n", discountAmount));
        if (latePenalty > 0) sb.append(String.format("Penalty: +%.2f\n", latePenalty));
        sb.append("\n");
        sb.append(String.format("TOTAL DUE: %.2f\n", total));
        return sb.toString();
    }
}

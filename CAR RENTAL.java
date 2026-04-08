import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Main {
    // ---------------- DATABASE ----------------
    static ArrayList<String> carNames = new ArrayList<>(
            Arrays.asList("Toyota Vios", "Honda City", "Mitsubishi Mirage"));
    static ArrayList<String> carPlates = new ArrayList<>(Arrays.asList("ABC-1234", "XYZ-5678", "GHI-9012"));
    static ArrayList<String> carStatus = new ArrayList<>(Arrays.asList("Available", "Available", "Available"));
    static ArrayList<Integer> pricePerDay = new ArrayList<>(Arrays.asList(1000, 1200, 900));
    static ArrayList<Integer> pricePerHour = new ArrayList<>(Arrays.asList(350, 380, 300));

    // ---------------- RECORDS ----------------
    static ArrayList<String> recNames = new ArrayList<>();
    static ArrayList<String> recPlates = new ArrayList<>();
    static ArrayList<String> recStatus = new ArrayList<>();
    static ArrayList<Long> recBills = new ArrayList<>();
    static ArrayList<String> recSchedules = new ArrayList<>();

    static Scanner sc = new Scanner(System.in);
    static DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    static DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a");

    private static void main(String[] args) {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("   AUTOMATED CAR RENTAL SYSTEM 2026   ");
            System.out.println("========================================");
            System.out.println("1. [CLIENT] Rent a Car");
            System.out.println("2. [ADMIN] Management");
            System.out.println("3. Exit");
            System.out.print("Select System: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1"))
                clientMenu();
            else if (choice.equals("2"))
                adminLogin();
            else if (choice.equals("3"))
                break;
            else
                System.out.println("❌ Choice 1 to 3 only.");
        }
    }

    // ---------------- ADMIN LOGIN (STAYS UNTIL CORRECT) ----------------
    static void adminLogin() {
        while (true) {
            System.out.println("\n---- ADMIN LOGIN ----");
            System.out.print("Username (or type 'back'): ");
            String u = sc.nextLine().trim();
            if (u.equalsIgnoreCase("back"))
                break;

            System.out.print("Password: ");
            String p = sc.nextLine().trim();

            if (u.equals("jasmine") && p.equals("gwapa")) {
                adminDashboard();
                break;
            } else {
                System.out.println("❌ Access Denied: Incorrect Username or Password.");
            }
        }
    }

    // ---------------- CLIENT SIDE ----------------
    static void clientMenu() {
        while (true) {
            System.out.println("\n--- CLIENT DASHBOARD ---");
            System.out.println("1. View Cars & Rent\n2. View My Status\n3. Back");
            System.out.print("Select: ");
            String sub = sc.nextLine().trim();
            if (sub.equals("1"))
                startRental();
            else if (sub.equals("2"))
                viewStatus();
            else if (sub.equals("3"))
                break;
        }
    }

    static void startRental() {
        System.out.println("\n--- AVAILABLE CARS ---");
        System.out.println("ID | CAR MODEL       | PLATE      | DAY RATE | HOUR RATE");
        System.out.println("---------------------------------------------------------");
        boolean found = false;
        for (int i = 0; i < carNames.size(); i++)
            if (carStatus.get(i).equals("Available")) {
                System.out.printf("%-2d | %-15s | %-10s | P%-7d | P%-8d\n",
                        (i + 1), carNames.get(i), carPlates.get(i), pricePerDay.get(i), pricePerHour.get(i));
                found = true;
            }

        if (!found) {
            System.out.println("[ No cars currently available ]");

        }

        int idx;
        while (true) {
            idx = getSafeInt("\nEnter ID Number to Rent: ") - 1;
            if (idx >= 0 && idx < carNames.size() && carStatus.get(idx).equals("Available"))
                break;
            System.out.println("❌ Error: Invalid ID or car is occupied.");
        }

        System.out.print("Rental Mode: (1) Daily (2) Hourly: ");
        String mode = sc.nextLine().trim();
        long totalBill = 0;
        String schedule = "";

        if (mode.equals("1")) {
            LocalDate d1 = getSafeDate("Pickup Date (MM/DD/YYYY): ");
            LocalTime t1 = getSafeTime("Pickup Time (Ex: 08:00 AM): ", d1);
            LocalDate d2;
            while (true) {
                d2 = getSafeDate("Return Date (MM/DD/YYYY): ");
                if (d2.isBefore(d1))
                    break;
                System.out.println("❌ Error: Return date cannot be before pickup date.");
            }
            LocalTime t2 = getSafeTime("Return Time (Ex: 08:00 AM): ", d2);
            long days = ChronoUnit.DAYS.between(t1, d2);
            totalBill = (days <= 0 ? 1 : days) * pricePerDay.get(idx);
            schedule = t1.format(dateFmt) + " " + t1.format(timeFmt) + " to " + d2.format(dateFmt) + " "
                    + t2.format(timeFmt);
        } else {
            LocalDate rDate = getSafeDate("Rental Date (MM/DD/YYYY): ");
            LocalTime t1 = getSafeTime("Pickup Time (Ex: 08:00 AM): ", rDate);
            while (true) {
                LocalTime t2 = getSafeTime("Return Time (Ex: 05:00 PM): ", rDate);
                if (t2.isAfter(t1)) {
                    long hours = ChronoUnit.HOURS.between(t1, t2);
                    totalBill = (hours <= 0 ? 1 : hours) * pricePerHour.get(idx);
                    schedule = rDate.format(dateFmt) + " [" + t1.format(timeFmt) + " - " + t2.format(timeFmt);
                    break;
                }
                System.out.println("❌ Error: Return time must be after pickup time.");
            }
        }

        String name;
        while (true) {
            System.out.print("Full Name: ");
            name = sc.nextLine().trim();
            if (name.matches("[a-zA-Z\\s]{3,}"))
                break;
            System.out.println("❌ Error: Letters only (min 3 characters).");
        }

        String contact;
        while (true) {
            System.out.print("Phone Number (09XXXXXXXXX): ");
            contact = sc.nextLine().trim();
            if (contact.matches("09\\d{9}"))
                break;
            System.out.println("❌ Error: 11-digits starting with 09.");
        }

        recNames.add(name);
        recPlates.add(carPlates.get(idx));
        recStatus.add("Pending Approval");
        recBills.add(totalBill);
        recSchedules.add(schedule);
        carStatus.set(idx, "Occupied");

        System.out.println("\n✅ RENTAL REQUEST SENT! Total Bill: P" + totalBill);
    }

    // ---------------- ADMIN DASHBOARD ----------------
    static void adminDashboard() {
        while (true) {
            System.out.println("\n--- ADMIN CONTROL PANEL ---");
            System.out.println("1. View Reservations\n2. Approve/Decline Request\n3. Cancel/Delete Record\n4. Logout");
            System.out.print("Select Action: ");
            String act = sc.nextLine().trim();

            if (act.equals("1"))
                viewStatus();
            else if (act.equals("2")) {
                viewStatus();
                if (recNames.isEmpty())
                    continue;
                int rIdx = getSafeInt("Select Record ID: ") - 1;
                if (rIdx >= 0 && rIdx < recNames.size()) {
                    System.out.print("1. Approve, 2. Decline: ");
                    String res = sc.nextLine();
                    if (res.equals("1"))
                        recStatus.set(rIdx, "Approved");
                    else {
                        recStatus.set(rIdx, "Declined");
                        resetCarStatus(recPlates.get(rIdx));
                    }
                    System.out.println("✅ Status updated.");
                }
            } else if (act.equals("3")) {
                viewStatus();
                if (recNames.isEmpty())
                    continue;
                int dIdx = getSafeInt("Select Record ID to Delete: ") - 1;
                if (dIdx >= 0 && dIdx < recNames.size()) {
                    // Logic: Must be Approved to delete
                    if (!recStatus.get(dIdx).equalsIgnoreCase("Approved")) {
                        System.out.println("❌ Error: Only 'Approved' records can be deleted for clearing.");
                        continue;
                    }
                    System.out.print("Did you contact the client about cancellation? (yes/no): ");
                    if (sc.nextLine().trim().toLowerCase().equals("yes")) {
                        resetCarStatus(recPlates.get(dIdx));
                        recNames.remove(dIdx);
                        recPlates.remove(dIdx);
                        recStatus.remove(dIdx);
                        recBills.remove(dIdx);
                        recSchedules.remove(dIdx);
                        System.out.println("✅ Record deleted successfully.");
                    } else {
                        System.out.println("⚠️ Deletion Cancelled. Please contact the client first.");
                    }
                }
            } else if (act.equals("4"))
                break;
        }
    }

    static void viewStatus() {
        if (recNames.isEmpty()) {
            System.out.println("\n[ No records found ]");
            return;
        }
        System.out.println(
                "\nID | CUSTOMER NAME    | SCHEDULE                                      | PLATE      | BILL   | STATUS");
        System.out.println(
                "-------------------------------------------------------------------------------------------------------");
        for (int i = 0; i < recNames.size(); i++) {
            System.out.printf("%-2d | %-16s | %-45s | %-10s | P%-6d | %s\n",
                    (i + 1), recNames.get(i), recSchedules.get(i), recPlates.get(i), recBills.get(i), recStatus.get(i));
        }
    }

    // ---------------- HELPERS ----------------
    static int getSafeInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("❌ Error: Numbers only.");
            }
        }
    }

    static LocalDate getSafeDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                LocalDate date = LocalDate.parse(sc.nextLine().trim(), dateFmt);
                if (!date.isBefore(LocalDate.now()))
                    return date;
                System.out.println("❌ Error: Past date not allowed.");
            } catch (Exception e) {
                System.out.println("❌ Error: Use MM/DD/YYYY.");
            }
        }
    }

    static LocalTime getSafeTime(String prompt, LocalDate chosenDate) {
        while (true) {
            System.out.print(prompt);
            try {
                LocalTime time = LocalTime.parse(sc.nextLine().toUpperCase().trim(), timeFmt);
                if (chosenDate.equals(LocalDate.now()) && time.isBefore(LocalTime.now())) {
                    System.out.println("❌ Error: This time has passed.");
                    continue;
                }
                return time;
            } catch (Exception e) {
                System.out.println("❌ Error: Use h:mm AM/PM.");
            }
        }
    }

    static void resetCarStatus(String plate) {
        for (int i = 0; i < carPlates.size(); i++) {
            if (carPlates.get(i).equals(plate)) {
                carStatus.set(i, "Available");
                break;
            }
        }
    }
}
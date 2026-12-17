package com.canteen.system;

import com.canteen.admin.Admin;
import com.canteen.admin.Staff;
import com.canteen.customer.CustomerConsole;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class CanteenSystem {
    private Scanner scanner;
    private Admin admin;
    private MenuManager menuManager;
    private OrderManager orderManager;
    private CustomerConsole customerConsole;
    private boolean systemRunning;

    public CanteenSystem() {
        this.scanner = new Scanner(System.in);
        this.admin = new Admin();
        this.menuManager = new MenuManager();
        this.orderManager = new OrderManager();
        this.customerConsole = new CustomerConsole(menuManager, orderManager, admin, scanner);
        this.systemRunning = true;
    }

    public void start() {
        while (systemRunning && scanner.hasNextLine()) {
            System.out.println("\n====================================");
            System.out.println("  COLLEGE CANTEEN MANAGEMENT SYSTEM  ");
            System.out.println("====================================");
            System.out.println("1. Admin Login");
            System.out.println("2. Customer Access");
            System.out.println("3. Exit System");
            System.out.print("Enter your choice (1-3): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleSession(this::adminLogin);
                    break;
                case "2":
                    handleSession(customerConsole::showWelcome);
                    break;
                case "3":
                    systemRunning = false;
                    System.out.println("System shutting down...");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private void handleSession(Runnable session) {
        try {
            session.run();
        } catch (NoSuchElementException e) {
            if (scanner.hasNextLine()) throw e;
            systemRunning = false;
        }
    }

    private void adminLogin() {
        System.out.print("\nEnter admin username: ");
        String username = scanner.nextLine();
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        if (admin.login(username, password)) {
            try {
                adminMenu();
            } finally {
                admin.logout();
            }
        } else {
            System.out.println("Invalid credentials. Access denied.");
        }
    }

    private void adminMenu() {
        boolean loggedIn = true;
        while (loggedIn && scanner.hasNextLine()) {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Manage Staff");
            System.out.println("2. View Financial Reports");
            System.out.println("3. View All Orders");
            System.out.println("4. Logout");
            System.out.print("Enter your choice (1-4): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    runAdminAction(this::manageStaff);
                    break;
                case "2":
                    runAdminAction(this::viewFinancialReports);
                    break;
                case "3":
                    viewAllOrders();
                    break;
                case "4":
                    loggedIn = false;
                    admin.logout();
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void runAdminAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void printStaff(List<Staff> staff) {
        System.out.printf("%-8s %-20s %-12s %-15s %-10s %s%n",
            "ID", "NAME", "SHIFT", "CANTEEN", "ROLE", "DAILY WAGE");
        for (Staff member : staff) {
            System.out.printf("%-8s %-20s %-12s %-15s %-10s %.2f%n",
                member.getId(), member.getName(), member.getWorkingHours(),
                member.getCanteen(), member.getRole(), member.getDailyWage());
        }
    }

    private void manageStaff() {
        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("            STAFF MANAGEMENT");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("1. View All Staff");
        System.out.println("2. View Main Canteen Staff");
        System.out.println("3. View MBA Canteen Staff");
        System.out.println("4. View IT Canteen Staff");
        System.out.println("5. Add New Staff Member");
        System.out.println("6. Back");
        System.out.print("Enter choice: ");
        
        int choice = Integer.parseInt(scanner.nextLine().trim());
        
        switch(choice) {
            case 1:
                printStaff(admin.getAllStaff());
                break;
            case 2:
                printStaff(admin.getStaffByCanteen("Main Canteen"));
                break;
            case 3:
                printStaff(admin.getStaffByCanteen("MBA Canteen"));
                break;
            case 4:
                printStaff(admin.getStaffByCanteen("IT Canteen"));
                break;
            case 5:
                addNewStaff();
                break;
        }
    }

    private void addNewStaff() {
        System.out.println("\nADD NEW STAFF MEMBER");
        System.out.println("──────────────────────");
        
        System.out.print("Enter staff name: ");
        String name = scanner.nextLine();
        
        System.out.print("Select canteen (1-Main, 2-MBA, 3-IT): ");
        int canteenChoice = Integer.parseInt(scanner.nextLine().trim());
        String prefix = "";
        String canteen = "";
        switch(canteenChoice) {
            case 1: prefix = "MC"; canteen = "Main Canteen"; break;
            case 2: prefix = "MBA"; canteen = "MBA Canteen"; break;
            case 3: prefix = "IT"; canteen = "IT Canteen"; break;
            default: 
                System.out.println("Invalid choice, defaulting to Main Canteen");
                prefix = "MC";
                canteen = "Main Canteen";
        }
        
        List<String> existingIds = admin.getAllStaff().stream().map(Staff::getId).toList();
        int sequence = 1;
        String newId = prefix + String.format("%03d", sequence);
        while (existingIds.contains(newId)) {
            newId = prefix + String.format("%03d", ++sequence);
        }
        
        System.out.print("Enter shift (e.g., 7:00-15:00): ");
        String shift = scanner.nextLine();
        
        System.out.print("Enter daily wage: ₹");
        double wage = Double.parseDouble(scanner.nextLine().trim());
        
        System.out.print("Enter role (Manager/Cashier/Cook/etc.): ");
        String role = scanner.nextLine();
        
        admin.addStaff(new Staff(name, newId, shift, wage, role, canteen));
        System.out.printf("%nSuccessfully added %s (%s) to %s staff!%n", 
            name, newId, canteen);
    }

    private void viewFinancialReports() {
        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("           FINANCIAL MANAGEMENT");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("1. Daily Financial Summary");
        System.out.println("2. Staff Wages Breakdown");
        System.out.println("3. Add Other Expense");
        System.out.println("4. View Revenue Details");
        System.out.println("5. Back");
        System.out.print("Enter choice: ");
        
        int choice = Integer.parseInt(scanner.nextLine().trim());
        
        switch(choice) {
            case 1:
                System.out.println("\nDAILY FINANCIAL SUMMARY");
                System.out.println("──────────────────────────────────────");
                System.out.printf("%-25s ₹%10.2f%n", "Total Revenue:", admin.getTotalRevenue());
                System.out.printf("%-25s ₹%10.2f%n", "Staff Wages:", admin.getDailyWages());
                System.out.printf("%-25s ₹%10.2f%n", "Other Expenses:", admin.getOtherExpenses());
                System.out.println("──────────────────────────────────────");
                System.out.printf("%-25s ₹%10.2f%n", "Total Expenditure:", admin.getTotalExpenses());
                System.out.printf("%-25s ₹%10.2f%n", "Daily Profit/Loss:", admin.getProfit());
                System.out.println("──────────────────────────────────────");
                break;
                
            case 2:
                System.out.println("\nSTAFF WAGES BREAKDOWN");
                System.out.println("──────────────────────────────────────");
                System.out.printf("%-15s %12s%n", "CANTEEN", "DAILY WAGES");
                System.out.println("──────────────────────────────────────");
                System.out.printf("%-15s ₹%10.2f%n", "Main Canteen", 
                    admin.getAllStaff().stream()
                        .filter(s -> s.getCanteen().equals("Main Canteen"))
                        .mapToDouble(Staff::getDailyWage)
                        .sum());
                System.out.printf("%-15s ₹%10.2f%n", "MBA Canteen", 
                    admin.getAllStaff().stream()
                        .filter(s -> s.getCanteen().equals("MBA Canteen"))
                        .mapToDouble(Staff::getDailyWage)
                        .sum());
                System.out.printf("%-15s ₹%10.2f%n", "IT Canteen", 
                    admin.getAllStaff().stream()
                        .filter(s -> s.getCanteen().equals("IT Canteen"))
                        .mapToDouble(Staff::getDailyWage)
                        .sum());
                System.out.println("──────────────────────────────────────");
                System.out.printf("%-15s ₹%10.2f%n", "TOTAL", admin.getDailyWages());
                break;
                
            case 3:
                System.out.print("Enter expense amount: ₹");
                double amount = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Enter expense description: ");
                String description = scanner.nextLine();
                admin.addExpense(amount, description);
                System.out.printf("Added ₹%.2f for '%s' to expenses%n", amount, description);
                break;
                
            case 4:
                System.out.println("\nREVENUE DETAILS");
                System.out.println("──────────────────────────────────────");
                System.out.printf("%-25s %10d%n", "Total Orders:", admin.getAllOrderRecords().size());
                System.out.printf("%-25s ₹%10.2f%n", "Total Revenue:", admin.getTotalRevenue());
                System.out.println("──────────────────────────────────────");
                break;
        }
    }
    
    private void viewAllOrders() {
        System.out.println("\n--- All Orders ---");
        orderManager.displayAllOrders();
    }
}
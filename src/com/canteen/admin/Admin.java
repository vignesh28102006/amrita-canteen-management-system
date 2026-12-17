package com.canteen.admin;

import com.canteen.models.*;
import com.canteen.system.Authenticable;
import java.util.*;

public final class Admin implements AdminOperations, Authenticable {
    private final List<Staff> staffList;
    private double totalDailyWages;
    private double otherExpenses;
    private double totalRevenue;
    private final List<OrderRecord> orderRecords;
    private boolean loggedIn;
    private final Map<String, String> expenseDescriptions;

    public Admin() {
        this.staffList = new ArrayList<>();
        this.orderRecords = new ArrayList<>();
        this.expenseDescriptions = new HashMap<>();
        initializeStaff();
    }

    private void initializeStaff() {
        registerStaff(new Staff("Ramesh Kumar", "MC001", "7:00-15:00", 1000, "Manager", "Main Canteen"));
        registerStaff(new Staff("Suresh Patel", "MC002", "7:00-15:00", 900, "Asst. Manager", "Main Canteen"));
        registerStaff(new Staff("Priya Sharma", "MC003", "15:00-22:00", 850, "Head Chef", "Main Canteen"));
        registerStaff(new Staff("Anjali Gupta", "MC004", "15:00-22:00", 800, "Sous Chef", "Main Canteen"));
        registerStaff(new Staff("Vikram Singh", "MC005", "10:00-18:00", 750, "Cashier", "Main Canteen"));
        registerStaff(new Staff("Neha Joshi", "MC006", "10:00-18:00", 700, "Cashier", "Main Canteen"));
        registerStaff(new Staff("Rajesh Iyer", "MC007", "8:00-16:00", 650, "Cook", "Main Canteen"));
        registerStaff(new Staff("Deepa Nair", "MC008", "12:00-20:00", 650, "Cook", "Main Canteen"));
        registerStaff(new Staff("Arun Malik", "MC009", "9:00-17:00", 600, "Cleaner", "Main Canteen"));
        registerStaff(new Staff("Meena Chopra", "MC010", "11:00-19:00", 600, "Cleaner", "Main Canteen"));
        registerStaff(new Staff("Sanjay Verma", "MBA001", "7:00-15:00", 1100, "Manager", "MBA Canteen"));
        registerStaff(new Staff("Kavita Reddy", "MBA002", "7:00-15:00", 950, "Asst. Manager", "MBA Canteen"));
        registerStaff(new Staff("Alok Mishra", "MBA003", "15:00-22:00", 900, "Head Chef", "MBA Canteen"));
        registerStaff(new Staff("Pooja Desai", "MBA004", "15:00-22:00", 850, "Sous Chef", "MBA Canteen"));
        registerStaff(new Staff("Rahul Bose", "MBA005", "10:00-18:00", 800, "Cashier", "MBA Canteen"));
        registerStaff(new Staff("Swati Kapoor", "MBA006", "10:00-18:00", 750, "Cashier", "MBA Canteen"));
        registerStaff(new Staff("Manoj Tiwari", "MBA007", "8:00-16:00", 700, "Cook", "MBA Canteen"));
        registerStaff(new Staff("Anita Rao", "MBA008", "12:00-20:00", 700, "Cook", "MBA Canteen"));
        registerStaff(new Staff("Vishal Khanna", "MBA009", "9:00-17:00", 650, "Cleaner", "MBA Canteen"));
        registerStaff(new Staff("Divya Menon", "MBA010", "11:00-19:00", 650, "Cleaner", "MBA Canteen"));
        registerStaff(new Staff("Amit Trivedi", "IT001", "7:00-15:00", 1200, "Manager", "IT Canteen"));
        registerStaff(new Staff("Shweta Nair", "IT002", "7:00-15:00", 1000, "Asst. Manager", "IT Canteen"));
        registerStaff(new Staff("Nitin Joshi", "IT003", "15:00-22:00", 950, "Head Chef", "IT Canteen"));
        registerStaff(new Staff("Tanvi Malhotra", "IT004", "15:00-22:00", 900, "Sous Chef", "IT Canteen"));
        registerStaff(new Staff("Rohit Shetty", "IT005", "10:00-18:00", 850, "Cashier", "IT Canteen"));
        registerStaff(new Staff("Ananya Das", "IT006", "10:00-18:00", 800, "Cashier", "IT Canteen"));
        registerStaff(new Staff("Karan Mehta", "IT007", "8:00-16:00", 750, "Cook", "IT Canteen"));
        registerStaff(new Staff("Ishaani Roy", "IT008", "12:00-20:00", 750, "Cook", "IT Canteen"));
        registerStaff(new Staff("Varun Kapoor", "IT009", "9:00-17:00", 700, "Cleaner", "IT Canteen"));
        registerStaff(new Staff("Dia Mirza", "IT010", "11:00-19:00", 700, "Cleaner", "IT Canteen"));
    }

    // ================== STAFF MANAGEMENT ==================
    @Override
    public void addStaff(Staff staff) {
        requireAdminLogin();
        registerStaff(staff);
    }

    private void registerStaff(Staff staff) {
        validateStaff(staff);
        if (staffList.stream().anyMatch(existing -> existing.getId().equals(staff.getId()))) {
            throw new IllegalArgumentException("Staff ID already exists");
        }
        staffList.add(staff);
        totalDailyWages += staff.getDailyWage();
    }

    @Override
    public void removeStaff(String staffId) {
        requireAdminLogin();
        Staff staff = findStaffById(staffId);
        
        staffList.remove(staff);
        totalDailyWages -= staff.getDailyWage();
    }

    @Override
    public void updateStaff(String staffId, Staff updatedStaff) {
        requireAdminLogin();
        Staff existing = findStaffById(staffId);
        
        validateStaff(updatedStaff);
        if (staffList.stream().anyMatch(staff -> staff != existing && staff.getId().equals(updatedStaff.getId()))) {
            throw new IllegalArgumentException("Staff ID already exists");
        }
        totalDailyWages -= existing.getDailyWage();
        staffList.remove(existing);
        staffList.add(updatedStaff);
        totalDailyWages += updatedStaff.getDailyWage();
    }

    @Override
    public List<Staff> getAllStaff() {
        return Collections.unmodifiableList(staffList);
    }

    @Override
    public List<Staff> getStaffByCanteen(String canteen) {
        return staffList.stream()
            .filter(s -> s.getCanteen().equalsIgnoreCase(canteen))
            .toList();
    }

    // ================== ORDER MANAGEMENT ==================
    @Override
    public void addOrderRecord(OrderRecord record) {
        requireAdminLogin();
        storeOrder(record);
    }

    public void recordCustomerOrder(Order order, double amount) {
        storeOrder(new OrderRecord(order, amount));
    }

    private void storeOrder(OrderRecord record) {
        validateOrderRecord(record);
        orderRecords.add(record);
        totalRevenue += record.getAmount();
    }

    @Override
    public List<OrderRecord> getAllOrderRecords() {
        return Collections.unmodifiableList(orderRecords);
    }

    // ================== FINANCIAL MANAGEMENT ==================
    @Override
    public double getTotalRevenue() {
        return totalRevenue;
    }

    @Override
    public double getTotalExpenses() {
        return totalDailyWages + otherExpenses;
    }

    public double getDailyWages() { return totalDailyWages; }

    public double getOtherExpenses() { return otherExpenses; }

    @Override
    public double getProfit() {
        return totalRevenue - getTotalExpenses();
    }

    @Override
    public void addExpense(double amount, String description) {
        requireAdminLogin();
        if (!Double.isFinite(amount) || amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description required");
        }
        
        otherExpenses += amount;
        expenseDescriptions.put(UUID.randomUUID().toString(), 
            String.format("[₹%.2f] %s", amount, description));
    }

    // ================== AUTHENTICATION ==================
    @Override
    public boolean login(String username, String password) {
        if (username == null || password == null) return false;
        this.loggedIn = "admin".equals(username.trim()) && "admin123".equals(password);
        return loggedIn;
    }

    @Override
    public void logout() {
        this.loggedIn = false;
    }

    @Override
    public boolean isLoggedIn() {
        return loggedIn;
    }

    // ================== HELPER METHODS ==================
    private void requireAdminLogin() {
        if (!isLoggedIn()) {
            throw new SecurityException("Admin authentication required");
        }
    }

    private Staff findStaffById(String staffId) {
        return staffList.stream()
            .filter(s -> s.getId().equals(staffId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Staff not found"));
    }

    private void validateStaff(Staff staff) {
        if (staff == null) throw new IllegalArgumentException("Staff cannot be null");
        if (!Double.isFinite(staff.getDailyWage()) || staff.getDailyWage() <= 0) {
            throw new IllegalArgumentException("Wage must be positive");
        }
        // Add other validations as needed
    }

    private void validateOrderRecord(OrderRecord record) {
        if (record == null) throw new IllegalArgumentException("Record cannot be null");
        if (!Double.isFinite(record.getAmount()) || record.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    public void printFinancialReport() {
        System.out.println("\n=== FINANCIAL REPORT ===");
        System.out.printf("Total Revenue: ₹%.2f%n", totalRevenue);
        System.out.printf("Staff Wages: ₹%.2f%n", totalDailyWages);
        System.out.printf("Other Expenses: ₹%.2f%n", otherExpenses);
        System.out.printf("Total Profit: ₹%.2f%n", getProfit());
        
        if (!expenseDescriptions.isEmpty()) {
            System.out.println("\nExpense Details:");
            expenseDescriptions.forEach((id, desc) -> 
                System.out.printf("- %s%n", desc));
        }
    }
}
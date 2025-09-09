import java.sql.*;
import java.util.Scanner;

public class ReportsInventory {
    
    public void handleReportsMenu(Scanner scanner) {
        System.out.println("\nREPORTS & INVENTORY");
        System.out.println("1. Patient Statistics");
        System.out.println("2. Doctor Performance");
        System.out.println("3. Revenue Summary");
        System.out.println("4. View Inventory");
        System.out.println("5. Add Inventory Item");
        System.out.print("Choose option (1-5): ");
        
        int choice = scanner.nextInt();
        switch (choice) {
            case 1: patientStatistics(); break;
            case 2: doctorPerformance(); break;
            case 3: revenueSummary(); break;
            case 4: viewInventory(); break;
            case 5: addInventoryItem(scanner); break;
            default: System.out.println("Invalid option!");
        }
    }
    
    private void patientStatistics() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) as total_patients, " +
                        "AVG(age) as avg_age, " +
                        "COUNT(CASE WHEN gender = 'Male' THEN 1 END) as male_count, " +
                        "COUNT(CASE WHEN gender = 'Female' THEN 1 END) as female_count " +
                        "FROM patients";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nPATIENT STATISTICS");
            System.out.println("=".repeat(40));
            
            if (rs.next()) {
                System.out.println("Total Patients: " + rs.getInt("total_patients"));
                System.out.printf("Average Age: %.1f years%n", rs.getDouble("avg_age"));
                System.out.println("Male Patients: " + rs.getInt("male_count"));
                System.out.println("Female Patients: " + rs.getInt("female_count"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void doctorPerformance() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT d.name, d.specialization, COUNT(a.appointment_id) as total_appointments " +
                        "FROM doctors d " +
                        "LEFT JOIN appointments a ON d.doctor_id = a.doctor_id " +
                        "GROUP BY d.doctor_id " +
                        "ORDER BY total_appointments DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nDOCTOR PERFORMANCE");
            System.out.println("=".repeat(60));
            System.out.printf("%-25s %-20s %-15s%n", "Doctor", "Specialization", "Appointments");
            System.out.println("-".repeat(60));
            
            while (rs.next()) {
                System.out.printf("%-25s %-20s %-15d%n",
                    rs.getString("name"),
                    rs.getString("specialization"),
                    rs.getInt("total_appointments"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void revenueSummary() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) as total_bills, " +
                        "SUM(final_amount) as total_revenue, " +
                        "SUM(CASE WHEN payment_status = 'Paid' THEN final_amount ELSE 0 END) as paid_amount, " +
                        "SUM(CASE WHEN payment_status = 'Pending' THEN final_amount ELSE 0 END) as pending_amount " +
                        "FROM billing";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nREVENUE SUMMARY");
            System.out.println("=".repeat(40));
            
            if (rs.next()) {
                System.out.println("Total Bills: " + rs.getInt("total_bills"));
                System.out.printf("Total Revenue: Rs.%.2f%n", rs.getDouble("total_revenue"));
                System.out.printf("Paid Amount: Rs.%.2f%n", rs.getDouble("paid_amount"));
                System.out.printf("Pending Amount: Rs.%.2f%n", rs.getDouble("pending_amount"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void viewInventory() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM inventory ORDER BY category, item_name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nINVENTORY");
            System.out.println("=".repeat(80));
            System.out.printf("%-5s %-20s %-12s %-8s %-12s%n", 
                            "ID", "Item Name", "Category", "Qty", "Unit Price");
            System.out.println("-".repeat(80));
            
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-12s %-8d Rs.%-9.2f%n",
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getString("category"),
                    rs.getInt("quantity"),
                    rs.getDouble("unit_price"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void addInventoryItem(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("\nADD INVENTORY ITEM");
            
            System.out.print("Enter Item Name: ");
            scanner.nextLine();
            String itemName = scanner.nextLine();
            
            System.out.print("Enter Category (Medicine/Equipment/Supplies): ");
            String category = scanner.nextLine();
            
            System.out.print("Enter Quantity: ");
            int quantity = scanner.nextInt();
            
            System.out.print("Enter Unit Price: ");
            double unitPrice = scanner.nextDouble();
            scanner.nextLine();
            
            System.out.print("Enter Supplier: ");
            String supplier = scanner.nextLine();
            
            String sql = "INSERT INTO inventory (item_name, category, quantity, unit_price, supplier) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            pst.setString(1, itemName);
            pst.setString(2, category);
            pst.setInt(3, quantity);
            pst.setDouble(4, unitPrice);
            pst.setString(5, supplier);
            
            int result = pst.executeUpdate();
            if (result > 0) {
                System.out.println("SUCCESS: Inventory item added!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}

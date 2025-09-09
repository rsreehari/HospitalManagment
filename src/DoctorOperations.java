import java.sql.*;
import java.util.Scanner;

public class DoctorOperations {
    
    public void handleDoctorMenu(Scanner scanner) {
        System.out.println("\nDOCTOR & BILLING MANAGEMENT");
        System.out.println("1. View All Doctors");
        System.out.println("2. Search Doctor");
        System.out.println("3. Generate Bill");
        System.out.println("4. View Bills");
        System.out.println("5. Process Payment");
        System.out.print("Choose option (1-5): ");
        
        int choice = scanner.nextInt();
        switch (choice) {
            case 1: viewAllDoctors(); break;
            case 2: searchDoctor(scanner); break;
            case 3: generateBill(scanner); break;
            case 4: viewBills(); break;
            case 5: processPayment(scanner); break;
            default: System.out.println("Invalid option!");
        }
    }
    
    private void viewAllDoctors() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM doctors ORDER BY doctor_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nALL DOCTORS");
            System.out.println("=".repeat(120));
            System.out.printf("%-8s %-20s %-20s %-15s %-25s %-8s %-8s%n", 
                            "ID", "Name", "Specialization", "Phone", "Email", "Exp", "Fee");
            System.out.println("-".repeat(120));
            
            while (rs.next()) {
                System.out.printf("%-8s %-20s %-20s %-15s %-25s %-8d Rs.%-6.0f%n",
                    rs.getString("doctor_id"),
                    rs.getString("name"),
                    rs.getString("specialization"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getInt("experience_years"),
                    rs.getDouble("consultation_fee"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void searchDoctor(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.print("Enter Doctor ID: ");
            String doctorId = scanner.next();
            
            String sql = "SELECT * FROM doctors WHERE doctor_id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, doctorId);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                System.out.println("\nDOCTOR FOUND");
                System.out.println("=============");
                System.out.println("ID: " + rs.getString("doctor_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Specialization: " + rs.getString("specialization"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Experience: " + rs.getInt("experience_years") + " years");
                System.out.println("Consultation Fee: Rs." + rs.getDouble("consultation_fee"));
            } else {
                System.out.println("Doctor not found!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void generateBill(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("\nGENERATE BILL");
            
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();
            
            System.out.print("Enter Consultation Fee: ");
            double consultationFee = scanner.nextDouble();
            
            System.out.print("Enter Medicine Cost: ");
            double medicineCost = scanner.nextDouble();
            
            System.out.print("Enter Test Cost: ");
            double testCost = scanner.nextDouble();
            
            double totalAmount = consultationFee + medicineCost + testCost;
            
            System.out.print("Enter Payment Method (Cash/Card/UPI): ");
            String paymentMethod = scanner.next();
            
            String sql = "INSERT INTO billing (patient_id, consultation_fee, medicine_cost, test_cost, total_amount, final_amount, payment_method, bill_date) VALUES (?, ?, ?, ?, ?, ?, ?, CURDATE())";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            pst.setInt(1, patientId);
            pst.setDouble(2, consultationFee);
            pst.setDouble(3, medicineCost);
            pst.setDouble(4, testCost);
            pst.setDouble(5, totalAmount);
            pst.setDouble(6, totalAmount);
            pst.setString(7, paymentMethod);
            
            int result = pst.executeUpdate();
            if (result > 0) {
                System.out.println("SUCCESS: Bill generated!");
                System.out.println("Total Amount: Rs." + totalAmount);
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void viewBills() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT b.bill_id, p.name AS patient_name, b.final_amount, " +
                        "b.payment_status, b.bill_date, b.payment_method " +
                        "FROM billing b " +
                        "JOIN patients p ON b.patient_id = p.patient_id " +
                        "ORDER BY b.bill_date DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nALL BILLS");
            System.out.println("=".repeat(90));
            System.out.printf("%-8s %-20s %-12s %-12s %-12s %-15s%n", 
                            "Bill ID", "Patient", "Amount", "Status", "Date", "Method");
            System.out.println("-".repeat(90));
            
            while (rs.next()) {
                System.out.printf("%-8d %-20s Rs.%-9.2f %-12s %-12s %-15s%n",
                    rs.getInt("bill_id"),
                    rs.getString("patient_name"),
                    rs.getDouble("final_amount"),
                    rs.getString("payment_status"),
                    rs.getString("bill_date"),
                    rs.getString("payment_method"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void processPayment(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.print("Enter Bill ID: ");
            int billId = scanner.nextInt();
            
            String sql = "UPDATE billing SET payment_status = 'Paid' WHERE bill_id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, billId);
            
            int result = pst.executeUpdate();
            if (result > 0) {
                System.out.println("SUCCESS: Payment processed!");
            } else {
                System.out.println("Bill not found!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}

import java.sql.*;
import java.util.Scanner;

public class PatientOperations {
    
    public void handlePatientMenu(Scanner scanner) {
        System.out.println("\nPATIENT & APPOINTMENT MANAGEMENT");
        System.out.println("1. Add New Patient");
        System.out.println("2. View All Patients");
        System.out.println("3. Search Patient");
        System.out.println("4. Book Appointment");
        System.out.println("5. View Appointments");
        System.out.println("6. Update Appointment Status");
        System.out.println("7. Delete Patient");
        System.out.print("Choose option (1-7): ");
        
        int choice = scanner.nextInt();
        switch (choice) {
            case 1: addPatient(scanner); break;
            case 2: viewAllPatients(); break;
            case 3: searchPatient(scanner); break;
            case 4: bookAppointment(scanner); break;
            case 5: viewAppointments(); break;
            case 6: updateAppointmentStatus(scanner); break;
            case 7: deletePatient(scanner); break;
            default: System.out.println("Invalid option!");
        }
    }
    
    private void addPatient(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("\nADD NEW PATIENT");
            
            System.out.print("Enter Name: ");
            scanner.nextLine();
            String name = scanner.nextLine();
            
            System.out.print("Enter Age: ");
            int age = scanner.nextInt();
            
            System.out.print("Enter Gender (Male/Female/Other): ");
            String gender = scanner.next();
            
            System.out.print("Enter Phone: ");
            String phone = scanner.next();
            scanner.nextLine();
            
            System.out.print("Enter Address: ");
            String address = scanner.nextLine();
            
            System.out.print("Enter Blood Group: ");
            String bloodGroup = scanner.next();
            
            String sql = "INSERT INTO patients (name, age, gender, phone, address, blood_group, registration_date) VALUES (?, ?, ?, ?, ?, ?, CURDATE())";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            pst.setString(1, name);
            pst.setInt(2, age);
            pst.setString(3, gender);
            pst.setString(4, phone);
            pst.setString(5, address);
            pst.setString(6, bloodGroup);
            
            int result = pst.executeUpdate();
            if (result > 0) {
                System.out.println("SUCCESS: Patient added successfully!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void viewAllPatients() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM patients ORDER BY patient_id DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nALL PATIENTS");
            System.out.println("=".repeat(100));
            System.out.printf("%-5s %-20s %-5s %-10s %-15s %-10s %-12s%n", 
                            "ID", "Name", "Age", "Gender", "Phone", "Blood", "Reg Date");
            System.out.println("-".repeat(100));
            
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-5d %-10s %-15s %-10s %-12s%n",
                    rs.getInt("patient_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("blood_group"),
                    rs.getString("registration_date"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void searchPatient(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();
            
            String sql = "SELECT * FROM patients WHERE patient_id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, patientId);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                System.out.println("\nPATIENT FOUND");
                System.out.println("================");
                System.out.println("ID: " + rs.getInt("patient_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Gender: " + rs.getString("gender"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Address: " + rs.getString("address"));
                System.out.println("Blood Group: " + rs.getString("blood_group"));
                System.out.println("Registration Date: " + rs.getString("registration_date"));
            } else {
                System.out.println("Patient not found!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void bookAppointment(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("\nBOOK APPOINTMENT");
            System.out.println("Available Doctors:");
            System.out.println("D001 - R SREEHARI (Cardiology)");
            System.out.println("D002 - Rebin Jamshir (Orthopedic)");
            System.out.println("D003 - Favas (General Medicine)");
            System.out.println("D004 - Nakshatra (Gynecologist)");
            
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();
            
            System.out.print("Enter Doctor ID: ");
            String doctorId = scanner.next();
            
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.next();
            
            System.out.print("Enter Time (HH:MM): ");
            String time = scanner.next();
            scanner.nextLine();
            
            System.out.print("Enter Symptoms: ");
            String symptoms = scanner.nextLine();
            
            String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, symptoms, status) VALUES (?, ?, ?, ?, ?, 'Scheduled')";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            pst.setInt(1, patientId);
            pst.setString(2, doctorId);
            pst.setString(3, date);
            pst.setString(4, time);
            pst.setString(5, symptoms);
            
            int result = pst.executeUpdate();
            if (result > 0) {
                System.out.println("SUCCESS: Appointment booked successfully!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void viewAppointments() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT a.appointment_id, p.name AS patient_name, d.name AS doctor_name, " +
                        "a.appointment_date, a.appointment_time, a.status " +
                        "FROM appointments a " +
                        "JOIN patients p ON a.patient_id = p.patient_id " +
                        "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                        "ORDER BY a.appointment_date DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\nALL APPOINTMENTS");
            System.out.println("=".repeat(90));
            System.out.printf("%-5s %-20s %-20s %-12s %-10s %-12s%n", 
                            "ID", "Patient", "Doctor", "Date", "Time", "Status");
            System.out.println("-".repeat(90));
            
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-20s %-12s %-10s %-12s%n",
                    rs.getInt("appointment_id"),
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("status"));
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void updateAppointmentStatus(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.print("Enter Appointment ID: ");
            int appointmentId = scanner.nextInt();
            
            System.out.println("Select status: 1.Scheduled 2.Completed 3.Cancelled");
            System.out.print("Choose: ");
            int statusChoice = scanner.nextInt();
            
            String status = "";
            switch (statusChoice) {
                case 1: status = "Scheduled"; break;
                case 2: status = "Completed"; break;
                case 3: status = "Cancelled"; break;
                default: System.out.println("Invalid choice!"); return;
            }
            
            String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, status);
            pst.setInt(2, appointmentId);
            
            int result = pst.executeUpdate();
            if (result > 0) {
                System.out.println("SUCCESS: Appointment status updated!");
            } else {
                System.out.println("Appointment not found!");
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    private void deletePatient(Scanner scanner) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("\nDELETE PATIENT");
            
            System.out.print("Enter Patient ID to delete: ");
            int patientId = scanner.nextInt();
            
            // First check if patient exists
            String checkSql = "SELECT name FROM patients WHERE patient_id = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setInt(1, patientId);
            ResultSet rs = checkPst.executeQuery();
            
            if (rs.next()) {
                String patientName = rs.getString("name");
                System.out.println("Patient found: " + patientName);
                System.out.print("Are you sure you want to delete this patient? (y/n): ");
                String confirm = scanner.next();
                
                if (confirm.equalsIgnoreCase("y")) {
                    // Delete patient
                    String deleteSql = "DELETE FROM patients WHERE patient_id = ?";
                    PreparedStatement deletePst = conn.prepareStatement(deleteSql);
                    deletePst.setInt(1, patientId);
                    
                    int result = deletePst.executeUpdate();
                    if (result > 0) {
                        System.out.println("SUCCESS: Patient deleted successfully!");
                        System.out.println("Note: All related appointments and records have been removed.");
                    }
                } else {
                    System.out.println("Delete operation cancelled.");
                }
            } else {
                System.out.println("ERROR: No patient found with ID: " + patientId);
            }
            
        } catch (SQLException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}

import java.util.Scanner;

public class HospitalManagement {
    
    public static void main(String[] args) {
        if (!DatabaseConnection.testConnection()) {
            System.out.println("Please check your database configuration and try again.");
            return;
        }
        
        Scanner scanner = new Scanner(System.in);
        PatientOperations patientOps = new PatientOperations();
        DoctorOperations doctorOps = new DoctorOperations();
        ReportsInventory reportsInventory = new ReportsInventory();
        
        while (true) {
            displayMainMenu();
            System.out.print("Enter your choice (1-5): ");
            
            try {
                int choice = scanner.nextInt();
                
                switch (choice) {
                    case 1:
                        patientOps.handlePatientMenu(scanner);
                        break;
                    case 2:
                        doctorOps.handleDoctorMenu(scanner);
                        break;
                    case 3:
                        reportsInventory.handleReportsMenu(scanner);
                        break;
                    case 4:
                        showSystemInfo();
                        break;
                    case 5:
                        System.out.println("\nThank you for using Hospital Management System!");
                        System.out.println("Take care and stay healthy!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice! Please select 1-5.");
                }
                
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
                scanner.nextLine();
                
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }
    
    private static void displayMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("         HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("=".repeat(50));
        System.out.println("1. Patient & Appointment Management");
        System.out.println("2. Doctor & Billing Management");
        System.out.println("3. Reports & Inventory");
        System.out.println("4. System Information");
        System.out.println("5. Exit System");
        System.out.println("=".repeat(50));
    }
    
    private static void showSystemInfo() {
        System.out.println("\nSYSTEM INFORMATION");
        System.out.println("==================");
        System.out.println("Version: 1.0");
        System.out.println("Database: MySQL");
        System.out.println("Platform: Java SE");
        System.out.println("Doctors Available:");
        System.out.println("- R SREEHARI (Cardiology)");
        System.out.println("- Rebin Jamshir (Orthopedic)");
        System.out.println("- Favas (General Medicine)");
        System.out.println("- Nakshatra (Gynecologist)");
    }
}

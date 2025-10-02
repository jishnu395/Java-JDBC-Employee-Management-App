import java.util.Scanner;
import java.sql.*;

public class EmployeeDBApp {
    private static final String URL = "jdbc:mysql://localhost:3306/employee_db";
    private static final String USER = "root";
    private static final String PASSWORD = "12345@root";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS employees (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "department VARCHAR(50), " +
                "salary DOUBLE)";
        try (Connection c = getConnection();
            Statement stmt = c.createStatement()) {
            stmt.execute(sql);
            System.out.println("Table created successfully!");
        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    public static void addEmployee(String name, String email, String department, Double salary) {
        String sql = "INSERT INTO employees (name, email, department, salary) VALUES (?, ?, ?, ?)";

        try (Connection c = getConnection();
            PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, name);
            p.setString(2, email);
            p.setString(3, department);
            p.setDouble(4, salary);

            int rowsAffected = p.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Employee added successfully");
            }
        } catch (SQLException e) {
            System.out.println("Error adding employee: " + e.getMessage());
        }
    }

    public static void viewAllEmployees(){
        String sql = "SELECT * FROM employees";

        try(Connection c = getConnection();
        Statement stmt = c.createStatement();
        ResultSet r = stmt.executeQuery(sql)) {
            System.out.println("\n-------------------------------- EMPLOYEE LIST --------------------------------");
            System.out.printf("%-5s %-20s %-30s %-15s %-10s%n", "ID", "Name", "Email", "Department", "Salary");
            System.out.println("=".repeat(85));

            while (r.next()) {
                System.out.printf("%-5d %-20s %-30s %-15s %-10.2f%n", r.getInt("id"), r.getString("name"), r.getString("email"), r.getString("department"), r.getDouble("salary"));
            }
            System.out.println();
        } catch (SQLException e) {
            System.out.println("Error viewing employees: " + e.getMessage());
        }
    }

    public static void updateEmployee(int id, String name, String email, String department, double salary) {
        String sql = "UPDATE employees SET name = ?, email = ?, department = ?, salary = ? WHERE id = ?";

        try (Connection c = getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, name);
            p.setString(2, email);
            p.setString(3, department);
            p.setDouble(4, salary);
            p.setInt(5, id);

            int rowsAffected = p.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Employee updated successfully");
            } else {
                System.out.println("Employee not found with ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("Error updating employee: " + e.getMessage());
        }
    }

    public static void deleteEmployee(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Employee deleted successfully!");
            } else {
                System.out.println("Employee not found with ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("Error deleting employee: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);

        createTable();

        while(true) {
            System.out.print("\n---Employee Management System ---\n1. Add Employee\n2. Update Employee\n3. Delete Employee\n4. View All Employee\n5. Exit\nEnter your Choice: ");
            int choice = s.nextInt();
            s.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter name: ");
                    String name = s.nextLine();
                    System.out.print("Enter email: ");
                    String email = s.nextLine();
                    System.out.print("Enter department: ");
                    String department = s.nextLine();
                    System.out.print("Enter salary: ");
                    double salary = s.nextDouble();
                    addEmployee(name, email, department, salary);
                    break;

                case 2:
                    System.out.print("Enter employee ID to update: ");
                    int updateId = s.nextInt();
                    s.nextLine();
                    System.out.print("Enter new name: ");
                    String newName = s.nextLine();
                    System.out.print("Enter new email: ");
                    String newEmail = s.nextLine();
                    System.out.print("Enter new department: ");
                    String newDept = s.nextLine();
                    System.out.print("Enter new salary: ");
                    double newSalary = s.nextDouble();
                    updateEmployee(updateId, newName, newEmail, newDept, newSalary);
                    break;

                case 3:
                    System.out.print("Enter employee ID to delete: ");
                    int deleteId = s.nextInt();
                    deleteEmployee(deleteId);
                    break;


                case 4:
                    viewAllEmployees();
                    break;

                case 5:

                System.out.println("Exiting... Thank you!");
                s.close();
                System.exit(0);
                break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}

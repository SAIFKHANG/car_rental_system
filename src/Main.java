
import java.sql.*;
import java.util.Scanner;

public class Main {

    private static final String url = "jdbc:mysql://localhost:3306/car_rental_system";
    private static final String username = "root";
    private static final String password = "Your_password";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(url, username, password);
            Scanner scanner = new Scanner(System.in);

            while (true) {
                System.out.println("\n===== CAR RENTAL SYSTEM =====");
                System.out.println("1. Show Available Cars");
                System.out.println("2. Rent Car");
                System.out.println("3. View Rentals");
                System.out.println("4. Return Car");
                System.out.println("5. Delete Rental");
                System.out.println("0. Exit");
                System.out.print("Choose option: ");

                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        showAvailableCars(connection);
                        break;
                    case 2:
                        rentCar(connection, scanner);
                        break;
                    case 3:
                        viewRentals(connection);
                        break;
                    case 4:
                        returnCar(connection, scanner);
                        break;
                    case 5:
                        deleteRental(connection, scanner);
                        break;
                    case 0:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Show Available Cars
    private static void showAvailableCars(Connection connection) throws SQLException {
        String sql = "SELECT * FROM cars WHERE available = TRUE";
        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        System.out.println("\nAvailable Cars:");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("car_id") +
                    " | Name: " + rs.getString("car_name") +
                    " | Type: " + rs.getString("car_type") +
                    " | Price: " + rs.getInt("price_per_day"));
        }
    }

    // Rent Car
    private static void rentCar(Connection connection, Scanner scanner) {
        try {
            showAvailableCars(connection);

            System.out.print("Enter Car ID: ");
            int carId = scanner.nextInt();

            String checkSql = "SELECT price_per_day, available FROM cars WHERE car_id=?";
            PreparedStatement checkPs = connection.prepareStatement(checkSql);
            checkPs.setInt(1, carId);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next() && rs.getBoolean("available")) {

                int price = rs.getInt("price_per_day");

                System.out.print("Enter customer name: ");
                String name = scanner.next();

                System.out.print("Enter rental days: ");
                int days = scanner.nextInt();

                int total = days * price;

                System.out.print("Enter contact number: ");
                String contact = scanner.next();

                String insertSql = "INSERT INTO rentals (customer_name, car_id, rental_days, total_amount, contact_number) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement insertPs = connection.prepareStatement(insertSql);
                insertPs.setString(1, name);
                insertPs.setInt(2, carId);
                insertPs.setInt(3, days);
                insertPs.setInt(4, total);
                insertPs.setString(5, contact);
                insertPs.executeUpdate();

                String updateSql = "UPDATE cars SET available = FALSE WHERE car_id=?";
                PreparedStatement updatePs = connection.prepareStatement(updateSql);
                updatePs.setInt(1, carId);
                updatePs.executeUpdate();

                System.out.println("Car rented successfully! Total = " + total);

            } else {
                System.out.println("Car not available!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // View Rentals
    private static void viewRentals(Connection connection) throws SQLException {
        String sql = "SELECT r.rental_id, r.customer_name, c.car_name, r.rental_days, r.total_amount, r.contact_number " +
                "FROM rentals r JOIN cars c ON r.car_id = c.car_id";

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        System.out.println("\nRental Records:");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("rental_id"));
            System.out.println("Customer: " + rs.getString("customer_name"));
            System.out.println("Car: " + rs.getString("car_name"));
            System.out.println("Days: " + rs.getInt("rental_days"));
            System.out.println("Total: " + rs.getInt("total_amount"));
            System.out.println("Contact: " + rs.getString("contact_number"));
            System.out.println("----------------------");
        }
    }

    // Return Car
    private static void returnCar(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter Rental ID: ");
            int rentalId = scanner.nextInt();

            String getCarSql = "SELECT car_id FROM rentals WHERE rental_id=?";
            PreparedStatement ps = connection.prepareStatement(getCarSql);
            ps.setInt(1, rentalId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int carId = rs.getInt("car_id");

                String updateSql = "UPDATE cars SET available = TRUE WHERE car_id=?";
                PreparedStatement updatePs = connection.prepareStatement(updateSql);
                updatePs.setInt(1, carId);
                updatePs.executeUpdate();

                System.out.println("Car returned successfully!");
            } else {
                System.out.println("Invalid Rental ID!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Delete Rental
    private static void deleteRental(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter Rental ID: ");
            int rentalId = scanner.nextInt();

            String sql = "DELETE FROM rentals WHERE rental_id=?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, rentalId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Deleted successfully!");
            } else {
                System.out.println("Rental not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

import java.sql.*;
import java.util.Scanner;

public class ElectricityBillManagement {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/electricity_bill_db";
        String username = "root";
        String password = "root";

        Scanner sc = new Scanner(System.in);

        try {
            Connection con = DriverManager.getConnection(url, username, password);
            System.out.println("Database Connected!");

            while (true) {
                System.out.println("\n1. Insert Bill");
                System.out.println("2. Display All Bills");
                System.out.println("3. Search Bill by ID");
                System.out.println("4. Display Unpaid Bills");
                System.out.println("5. Display Customers Consuming More Than 200 Units");
                System.out.println("6. Update Payment Status");
                System.out.println("7. Total Amount of Unpaid Bills");
                System.out.println("8. Exit");

                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                if (choice == 1) {
                    System.out.print("Enter Bill ID: ");
                    int id = sc.nextInt();

                    sc.nextLine();
                    System.out.print("Enter Customer Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Units Consumed: ");
                    int units = sc.nextInt();

                    System.out.print("Enter Amount: ");
                    double amount = sc.nextDouble();

                    sc.nextLine();
                    System.out.print("Enter Payment Status (Paid/Unpaid): ");
                    String status = sc.nextLine();

                    if (units < 0 || amount < 0 ||
                        (!status.equalsIgnoreCase("Paid") &&
                         !status.equalsIgnoreCase("Unpaid"))) {
                        System.out.println("Invalid Bill Details!");
                        continue;
                    }

                    String q = "INSERT INTO electricity_bills VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement ps = con.prepareStatement(q);

                    ps.setInt(1, id);
                    ps.setString(2, name);
                    ps.setInt(3, units);
                    ps.setDouble(4, amount);
                    ps.setString(5, status);

                    ps.executeUpdate();
                    System.out.println("Bill Added Successfully!");
                }

                else if (choice == 2) {
                    String q = "SELECT * FROM electricity_bills";
                    PreparedStatement ps = con.prepareStatement(q);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("bill_id") + " " +
                            rs.getString("customer_name") + " " +
                            rs.getInt("units_consumed") + " " +
                            rs.getDouble("amount") + " " +
                            rs.getString("payment_status")
                        );
                    }
                }

                else if (choice == 3) {
                    System.out.print("Enter Bill ID: ");
                    int id = sc.nextInt();

                    String q = "SELECT * FROM electricity_bills WHERE bill_id = ?";
                    PreparedStatement ps = con.prepareStatement(q);
                    ps.setInt(1, id);

                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        System.out.println("Bill ID: " + rs.getInt("bill_id"));
                        System.out.println("Customer: " + rs.getString("customer_name"));
                        System.out.println("Units: " + rs.getInt("units_consumed"));
                        System.out.println("Amount: " + rs.getDouble("amount"));
                        System.out.println("Payment Status: " + rs.getString("payment_status"));
                    } else {
                        System.out.println("Bill Not Found!");
                    }
                }

                else if (choice == 4) {
                    String q = "SELECT * FROM electricity_bills WHERE payment_status = 'Unpaid'";
                    PreparedStatement ps = con.prepareStatement(q);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("bill_id") + " " +
                            rs.getString("customer_name") + " " +
                            rs.getDouble("amount")
                        );
                    }
                }

                else if (choice == 5) {
                    String q = "SELECT * FROM electricity_bills WHERE units_consumed > 200";
                    PreparedStatement ps = con.prepareStatement(q);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("bill_id") + " " +
                            rs.getString("customer_name") + " " +
                            rs.getInt("units_consumed")
                        );
                    }
                }

                else if (choice == 6) {
                    System.out.print("Enter Bill ID: ");
                    int id = sc.nextInt();

                    String q = "UPDATE electricity_bills SET payment_status = 'Paid' WHERE bill_id = ?";
                    PreparedStatement ps = con.prepareStatement(q);
                    ps.setInt(1, id);

                    int result = ps.executeUpdate();

                    if (result > 0) {
                        System.out.println("Payment Status Updated Successfully!");
                    } else {
                        System.out.println("Bill Not Found!");
                    }
                }

                else if (choice == 7) {
                    String q = "SELECT SUM(amount) AS total FROM electricity_bills WHERE payment_status = 'Unpaid'";
                    PreparedStatement ps = con.prepareStatement(q);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        System.out.println("Total Unpaid Amount: " + rs.getDouble("total"));
                    }
                }

                else if (choice == 8) {
                    System.out.println("Thank You!");
                    break;
                }

                else {
                    System.out.println("Invalid Choice!");
                }
            }

            con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

import java.sql.*;
import java.util.ArrayList;

public class InvoiceDatabase {
    private String URL = "jdbc:mysql://localhost:3306/javadb";
    private String USER = "root";
    private String PASSWORD = "";

    public boolean addInvoice(String invoiceNum, String customerName, int invoiceAmt) {
        String insertQuery = "INSERT INTO receivable (invno, customer, amount, payment) VALUES (?, ?, ?, 0)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = conn.prepareStatement(insertQuery)) {

            preparedStatement.setString(1, invoiceNum);
            preparedStatement.setString(2, customerName);
            preparedStatement.setInt(3, invoiceAmt);

            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Invoice> getInvoices(String customer) {
        ArrayList<Invoice> invoiceList = new ArrayList<>();
        String query = "SELECT * FROM receivable WHERE customer = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = conn.prepareStatement(query)) {

            preparedStatement.setString(1, customer);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Invoice invoice = new Invoice();

                    invoice.setInvNo(resultSet.getString(2));
                    invoice.setCustomer(resultSet.getString(3));
                    invoice.setInvAmt(resultSet.getInt(4));
                    invoice.setPayment(resultSet.getInt(5));

                    invoiceList.add(invoice);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return invoiceList;
    }

    public boolean invoiceExists(String invoiceNum) {
        String query = "SELECT * FROM receivable WHERE invno = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = conn.prepareStatement(query)) {

            preparedStatement.setString(1, invoiceNum);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean customerExists(String customer) {
        String query = "SELECT * FROM receivable WHERE customer = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = conn.prepareStatement(query)) {

            preparedStatement.setString(1, customer);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean payInvoice(String customer, int payment) {
        ArrayList<Invoice> invoices = getInvoices(customer);
        String updateQuery = "UPDATE receivable SET payment = payment + ? WHERE invno = ?";
        boolean updated = false;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = conn.prepareStatement(updateQuery)) {

            for (Invoice invoice : invoices) {
                int paid;

                if (payment >= invoice.calculateBalance()) {
                    paid = invoice.calculateBalance();
                } else {
                    paid = payment;
                }
                payment -= paid;

                preparedStatement.setInt(1, paid);
                preparedStatement.setString(2, invoice.getInvNum());
                int rowsUpdated = preparedStatement.executeUpdate();

                if (rowsUpdated > 0) {
                    updated = true;
                }
            }

            return updated;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int calculateBalance(String customer) {
        ArrayList<Invoice> invoices = getInvoices(customer);
        int total = 0;

        for (Invoice invoice : invoices) {
            total += invoice.calculateBalance();
        }

        return total;
    }
}

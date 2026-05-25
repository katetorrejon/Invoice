import java.util.ArrayList;
import java.util.Scanner;

public class InvoiceApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        InvoiceDatabase db = new InvoiceDatabase();
        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n--- Invoice Menu ---");
            System.out.println("1] Add Invoice");
            System.out.println("2] Pay Invoice");
            System.out.println("3] Exit");
            System.out.print("Choose an option: ");
            String choice = input.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter Invoice Number: ");
                    String invoiceNum = input.nextLine();
                    System.out.print("Enter Customer Name: ");
                    String customerName = input.nextLine().trim();
                    System.out.print("Enter Invoice Amount: ");
                    int invoiceAmt = input.nextInt();
                    input.nextLine();

                    if (db.addInvoice(invoiceNum, customerName, invoiceAmt)) {
                        System.out.println("Invoice added successfully.");
                    } else {
                        System.out.println("Failed to add invoice.");
                    }
                    break;

                case "2":

                    System.out.print("Enter Customer Name: ");
                    String customer = input.nextLine();

                    if (db.customerExists(customer)) {
                        ArrayList<Invoice> invoices = db.getInvoices(customer);
                        System.out.println("\n--- Invoices with Balance ---");
                        int pendingCounter = 0;
                        int totalBalance = db.calculateBalance(customer);

                        for (Invoice invoice : invoices) {
                            if (invoice.calculateBalance() > 0) {
                                System.out.println("Invoice: " + invoice.getInvNum() + " | Customer: " + invoice.getCustomer() + " | Amount: " + invoice.getInvAmt() + " | Paid: " + invoice.getPayment() + " | Balance: " + invoice.calculateBalance());
                                pendingCounter++;
                            }
                        }
                        if (pendingCounter == 0) {
                            System.out.println("All balances have been paid.");
                            break;
                        }

                        System.out.print("Enter total payment amount: ");
                        int payment = input.nextInt();
                        input.nextLine();

                        if (payment == 0) {
                            System.out.println("Cannot make a payment of 0.");
                        } else if (payment > totalBalance) {
                            System.out.println("Payment exceeds remaining balance.");
                        } else {
                            if (db.payInvoice(customer, payment)) {
                                System.out.println("Payment distributed successfully.");
                                System.out.println("Updated Total Balance for Juan: " + db.calculateBalance(customer));
                            } else {
                                System.out.println("Failed to distribute payment.");
                            }
                        }
                    } else {
                        System.out.println("Customer not found.");
                    }
                    break;
                    
                case "3":
                    System.out.println("Exiting...");
                    isRunning = false;
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1 to 5.");
            }
        }
        
        input.close();
    }
}

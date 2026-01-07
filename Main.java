import java.sql.*;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static Connection con;

    static int accNo;
    static double balance;
    static int cibilScore;

    static String[] transactions = new String[5];
    static int index = 0;

    public static void main(String[] args) {

        try {
            // Connect DB
            con = DBConnect.getConnection();

            // Auto insert default account
            autoInsertAccount();

            // Login
            System.out.print("Enter Account Number: ");
            int a = sc.nextInt();

            System.out.print("Enter PIN: ");
            int p = sc.nextInt();

            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM account WHERE acc_no=? AND pin=?"
            );
            ps.setInt(1, a);
            ps.setInt(2, p);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                accNo = rs.getInt("acc_no");
                balance = rs.getDouble("balance");
                cibilScore = rs.getInt("cibil");
                menu();
            } else {
                System.out.println("❌ Invalid Login");
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Auto insert data
    static void autoInsertAccount() {
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT acc_no FROM account WHERE acc_no=11111"
            );
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO account VALUES (11111,1234,10000,720)"
                );
                ins.executeUpdate();
                System.out.println("✔ Default account created");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static void menu() {
        int choice;
        do {
            System.out.println("\n===== ONLINE BANKING MENU =====");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Transfer Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Mini Statement");
            System.out.println("6. Loan Option");
            System.out.println("7. Check CIBIL Score");
            System.out.println("8. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: System.out.println("Balance: ₹" + balance); break;
                case 2: deposit(); break;
                case 3: transfer(); break;
                case 4: withdraw(); break;
                case 5: miniStatement(); break;
                case 6: loanOption(); break;
                case 7: checkCibil(); break;
                case 8: System.out.println("Thank You 😊"); break;
                default: System.out.println("Invalid Choice");
            }
        } while (choice != 8);
    }

    static void deposit() {
        System.out.print("Enter amount: ");
        double amt = sc.nextDouble();
        balance += amt;
        updateBalance();
        addTransaction("Deposited ₹" + amt);
    }

    static void withdraw() {
        System.out.print("Enter amount: ");
        double amt = sc.nextDouble();
        if (amt <= balance) {
            balance -= amt;
            updateBalance();
            addTransaction("Withdrawn ₹" + amt);
        } else {
            System.out.println("Insufficient Balance");
        }
    }

    static void transfer() {
        System.out.print("Enter receiver acc no: ");
        int rAcc = sc.nextInt();
        System.out.print("Enter amount: ");
        double amt = sc.nextDouble();

        if (amt <= balance) {
            balance -= amt;
            updateBalance();
            addTransaction("Transferred ₹" + amt + " to Acc " + rAcc);
        } else {
            System.out.println("Insufficient Balance");
        }
    }

    static void miniStatement() {
        for (String t : transactions) {
            if (t != null) System.out.println(t);
        }
    }

    static void loanOption() {
        if (cibilScore >= 700)
            System.out.println("Loan Eligible ✅");
        else
            System.out.println("Loan Not Eligible ❌");
    }

    static void checkCibil() {
        System.out.println("CIBIL Score: " + cibilScore);
    }

    static void addTransaction(String msg) {
        if (index < 5)
            transactions[index++] = msg;
        else {
            for (int i = 0; i < 4; i++)
                transactions[i] = transactions[i + 1];
            transactions[4] = msg;
        }
    }

    static void updateBalance() {
        try {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE account SET balance=? WHERE acc_no=?"
            );
            ps.setDouble(1, balance);
            ps.setInt(2, accNo);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

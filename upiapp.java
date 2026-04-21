import java.util.*;

// class - User
class User 
{
    protected String name;
    protected double balance;
    protected String upiPin;

    public User(String name, double balance, String upiPin) 
	{
        this.name = name;
        this.balance = balance;
        this.upiPin = upiPin;
    }

    public boolean authenticate(String enteredPin) 
	{
        return this.upiPin.equals(enteredPin);
    }

    public void displayBalance() 
	{
        System.out.println(name + "'s Balance: Rs." + balance);
    }

    public boolean sendMoney(double amount) 
	{
        if (amount <= 0) 
		{
            System.out.println("Invalid amount! Please enter a valid amount.");
            return false;
        }
        if (amount > balance) 
		{
            System.out.println("Insufficient balance!");
            return false;
        }
        balance -= amount;
        return true;
    }

    public void receiveMoney(double amount) 
	{
        balance += amount;
    }
}

//class - PremiumUser (Inheritance)
class PremiumUser extends User 
{
    private double cashbackRate;

    public PremiumUser(String name, double balance, String upiPin, double cashbackRate) 
	{
        super(name, balance, upiPin);  // Calling the Parent class constructor
        this.cashbackRate = cashbackRate;
    }

    @Override
    public boolean sendMoney(double amount) 
	{
        boolean success = super.sendMoney(amount);
        if (success)
		{
            double cashback = amount * cashbackRate;
            balance += cashback; // Adding cashback
            System.out.println("Cashback received: Rs." + cashback);
        }
        return success;
    }
}

// Transaction class
class Transaction {
    String sender;
    String receiver;
    double amount;

    public Transaction(String sender, String receiver, double amount) 
	{
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
    }
}

// Main class to handle UPI transactions
public class UPIApp 
{
    public static void main(String[] args) 
	{
        Scanner scanner = new Scanner(System.in);
        Map<String, User> users = new HashMap<>();
        List<Transaction> transactions = new ArrayList<>();

        // Adding sample users
        users.put("Priya", new User("Priya", 5000, "1234"));
        users.put("Preethi", new User("Preethi", 3000, "5678"));
        users.put("Chandrika", new PremiumUser("Chandrika", 7000, "9876", 0.02)); // 2% Cashback

        System.out.println("Welcome to Modern UPI Payment App");

        while (true) {
            try {
                System.out.println("\n1. Transfer Money\n2. View Balance\n3. View Transactions\n4. Create New User\n5. Exit");
                System.out.print("Choose an option: ");
                int choice = scanner.nextInt();

                if (choice == 1) {
                    System.out.print("Enter sender name: ");
                    String senderName = scanner.next();
                    System.out.print("Enter UPI PIN: ");
                    String enteredPin = scanner.next();

                    if (!users.containsKey(senderName) || !users.get(senderName).authenticate(enteredPin)) {
                        System.out.println("Invalid user or incorrect UPI PIN!");
                        continue;
                    }

                    System.out.print("Enter receiver name: ");
                    String receiverName = scanner.next();
                    if (!users.containsKey(receiverName)) {
                        System.out.println("Receiver not found!");
                        continue;
                    }

                    System.out.print("Enter amount to transfer: Rs.");
                    double amount = scanner.nextDouble();

                    User sender = users.get(senderName);
                    User receiver = users.get(receiverName);

                    if (sender.sendMoney(amount)) {
                        receiver.receiveMoney(amount);
                        transactions.add(new Transaction(senderName, receiverName, amount));
                        System.out.println("Transaction Successful!");
                    } else {
                        System.out.println("Transaction Failed!");
                    }
                } else if (choice == 2) {
                    System.out.print("Enter user name: ");
                    String userName = scanner.next();
                    if (users.containsKey(userName)) {
                        users.get(userName).displayBalance();
                    } else {
                        System.out.println("User not found!");
                    }
                } else if (choice == 3) {
                    System.out.println("Transaction History:");
                    if (transactions.isEmpty()) {
                        System.out.println("No transactions yet.");
                    } else {
                        for (Transaction t : transactions) {
                            System.out.println(t.sender + " sent Rs." + t.amount + " to " + t.receiver);
                        }
                    }
                } else if (choice == 4) {
                    System.out.print("Enter new user name: ");
                    String newUserName = scanner.next();
                    if (users.containsKey(newUserName)) {
                        System.out.println("User already exists!");
                        continue;
                    }
                    System.out.print("Set initial balance: Rs.");
                    double initialBalance = scanner.nextDouble();
                    System.out.print("Set UPI PIN: ");
                    String newUpiPin = scanner.next();
                    System.out.print("Is this a Premium User? (yes/no): ");
                    String isPremium = scanner.next();

                    if (isPremium.equalsIgnoreCase("yes")) {
                        users.put(newUserName, new PremiumUser(newUserName, initialBalance, newUpiPin, 0.02));
                        System.out.println("Premium User \"" + newUserName + "\" created successfully!");
                    } else {
                        users.put(newUserName, new User(newUserName, initialBalance, newUpiPin));
                        System.out.println("User \"" + newUserName + "\" created successfully!");
                    }
                } else if (choice == 5) {
                    System.out.println("Exiting UPI App. Thank you!");
                    break;
                } else {
                    System.out.println("Invalid choice! Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a valid choice.");
                scanner.next(); // Clear the invalid input
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
        scanner.close();
    }
}

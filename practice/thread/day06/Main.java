class BankAccount {

    private final int accountNumber;
    private int balance;

    public BankAccount(int accountNumber, int balance) {

        if (balance < 0) {
            throw new IllegalArgumentException(
                "Initial balance cannot be negative"
            );
        }

        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public synchronized int getBalance() {
        return balance;
    }

    public synchronized void deposit(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive"
            );
        }

        balance += amount;
    }

    public synchronized boolean withdraw(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive"
            );
        }

        if (balance >= amount) {
            balance -= amount;
            return true;
        }

        return false;
    }

    public static boolean transfer(
            BankAccount from,
            BankAccount to,
            int amount) {

        if (from == null || to == null) {
            throw new IllegalArgumentException(
                "Accounts cannot be null"
            );
        }

        if (from == to) {
            throw new IllegalArgumentException(
                "Cannot transfer to the same account"
            );
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive"
            );
        }

        if (from.accountNumber == to.accountNumber) {
            throw new IllegalArgumentException(
                "Account numbers must be unique"
            );
        }

        BankAccount first =
            from.accountNumber < to.accountNumber ? from : to;

        BankAccount second =
            from.accountNumber < to.accountNumber ? to : from;

        synchronized (first) {

            synchronized (second) {

                if (from.withdraw(amount)) {
                    to.deposit(amount);
                    return true;
                }

                return false;
            }
        }
    }
}

public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        BankAccount accountA =
            new BankAccount(101, 10000);

        BankAccount accountB =
            new BankAccount(102, 5000);

        int initialTotal =
            accountA.getBalance() + accountB.getBalance();

        Runnable task1 = () -> {

            for (int i = 0; i < 1000; i++) {
                BankAccount.transfer(
                    accountA, accountB, 10
                );
            }
        };

        Runnable task2 = () -> {

            for (int i = 0; i < 1000; i++) {
                BankAccount.transfer(
                    accountB, accountA, 10
                );
            }
        };

        Thread t1 = new Thread(task1, "Worker-1");
        Thread t2 = new Thread(task2, "Worker-2");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        int finalA = accountA.getBalance();
        int finalB = accountB.getBalance();

        int finalTotal = finalA + finalB;

        System.out.println("Account A: " + finalA);
        System.out.println("Account B: " + finalB);

        System.out.println("Initial Total: " + initialTotal);
        System.out.println("Final Total: " + finalTotal);

        if (initialTotal == finalTotal) {
            System.out.println("Money conserved!");
        } else {
            System.out.println("ERROR: Money mismatch!");
        }
    }
}